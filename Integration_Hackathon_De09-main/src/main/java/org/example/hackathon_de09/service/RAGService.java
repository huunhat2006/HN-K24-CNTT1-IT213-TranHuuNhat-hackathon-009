package org.example.hackathon_de09.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RAGService {

    private final VectorStore vectorStore;
    private final JdbcTemplate jdbcTemplate;

    private static final int DEFAULT_CHUNK_SIZE = 350;
    private static final int DEFAULT_MIN_CHUNK_CHARS = 100;
    private static final int DEFAULT_MIN_CHUNK_LENGTH_TO_EMBED = 5;
    private static final int DEFAULT_MAX_NUM_CHUNKS = 10000;
    private static final boolean DEFAULT_KEEP_SEPARATOR = true;

    public String ingestDefaultWarehousePdf() {
        Resource pdfResource = new ClassPathResource("De09_SmartWarehouse_ThongTin.pdf");
        return ingestPdfResource(pdfResource, false);
    }

    public String ingestPdfResource(Resource resource, boolean force) {
        String filename = resource.getFilename() != null ? resource.getFilename() : "De09_SmartWarehouse_ThongTin.pdf";
        try {
            log.info("=== Bắt đầu quy trình nạp tài liệu kho hàng: {} ===", filename);

            if (!force && isVectorStorePopulated()) {
                log.info("Bảng vector_store đã có dữ liệu. Bỏ qua nạp trùng lặp tài liệu '{}'.", filename);
                return "Dữ liệu thông tin kho hàng đã tồn tại trong vector_store. Bỏ qua nạp trùng lặp.";
            }

            if (!resource.exists()) {
                log.error("Không tìm thấy file tài liệu: {}", filename);
                return "Lỗi: Không tìm thấy file tài liệu " + filename;
            }

            log.info("B1: Đọc nội dung PDF bằng TikaDocumentReader...");
            TikaDocumentReader tikaReader = new TikaDocumentReader(resource);
            List<Document> rawDocuments = tikaReader.get();
            log.info("Đọc thành công {} Document gốc từ file {}", rawDocuments.size(), filename);

            log.info("B2: Phân tách văn bản (TokenTextSplitter: chunkSize={}, minChunkChars={})...",
                    DEFAULT_CHUNK_SIZE, DEFAULT_MIN_CHUNK_CHARS);
            TokenTextSplitter splitter = TokenTextSplitter.builder()
                    .withChunkSize(DEFAULT_CHUNK_SIZE)
                    .withMinChunkSizeChars(DEFAULT_MIN_CHUNK_CHARS)
                    .withMinChunkLengthToEmbed(DEFAULT_MIN_CHUNK_LENGTH_TO_EMBED)
                    .withMaxNumChunks(DEFAULT_MAX_NUM_CHUNKS)
                    .withKeepSeparator(DEFAULT_KEEP_SEPARATOR)
                    .build();
            List<Document> chunks = splitter.apply(rawDocuments);

            for (int i = 0; i < chunks.size(); i++) {
                Document doc = chunks.get(i);
                doc.getMetadata().put("source", filename);
                doc.getMetadata().put("chunk_index", i + 1);
                doc.getMetadata().put("total_chunks", chunks.size());
            }
            log.info("Đã chia thành {} chunks tài liệu.", chunks.size());

            log.info("B3: Vector hoá và lưu {} chunks vào Supabase PgVectorStore (bảng vector_store)...",
                    chunks.size());
            vectorStore.add(chunks);
            log.info("Nạp dữ liệu vector store thành công!");

            return String.format("Nạp thành công tài liệu '%s' với %d chunks vào Supabase vector_store.",
                    filename, chunks.size());

        } catch (Exception e) {
            log.error("Lỗi trong quá trình nạp tài liệu PDF: {}", e.getMessage(), e);
            return "Lỗi nạp tài liệu PDF: " + e.getMessage();
        }
    }

    public boolean isVectorStorePopulated() {
        try {
            Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM vector_store", Integer.class);
            return count != null && count > 0;
        } catch (Exception e) {
            log.warn("Không thể kiểm tra số lượng bản ghi trong vector_store (bảng có thể chưa tạo): {}",
                    e.getMessage());
            return false;
        }
    }

    public String searchWarehouseInfo(String question) {
        if (question == null || question.isBlank()) {
            return "Không có nội dung câu hỏi để tra cứu thông tin kho.";
        }

        try {
            log.info("Thực hiện similarity search thông tin kho hàng cho câu hỏi: '{}'", question);
            SearchRequest request = SearchRequest.builder()
                    .query(question)
                    .topK(4)
                    .similarityThreshold(0.50)
                    .build();

            List<Document> similarDocuments = vectorStore.similaritySearch(request);

            if (similarDocuments == null || similarDocuments.isEmpty()) {
                similarDocuments = vectorStore
                        .similaritySearch(SearchRequest.builder().query(question).topK(3).build());
            }

            if (similarDocuments == null || similarDocuments.isEmpty()) {
                log.warn("Không tìm thấy thông tin phù hợp trong vector_store cho câu hỏi: {}", question);
                return "Không tìm thấy thông tin kho hàng phù hợp trong tài liệu nội bộ.";
            }

            String context = similarDocuments.stream()
                    .map(Document::getText)
                    .collect(Collectors.joining("\n\n---\n\n"));

            log.info("Tìm thấy {} đoạn thông tin liên quan từ vector_store.", similarDocuments.size());
            return context;
        } catch (Exception e) {
            log.error("Lỗi khi tìm kiếm vector store: {}", e.getMessage(), e);
            return "Lỗi khi tra cứu thông tin kho hàng từ vector_store: " + e.getMessage();
        }
    }
}
