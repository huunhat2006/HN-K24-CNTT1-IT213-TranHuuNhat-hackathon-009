package org.example.hackathon_de09.tools;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hackathon_de09.model.entity.Material;
import org.example.hackathon_de09.repository.MaterialRepository;
import org.example.hackathon_de09.service.RAGService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class SearchMaterialTool {

    private final MaterialRepository materialRepository;
    private final RAGService ragService;

    @Tool(description = "Tìm kiếm thông tin chi tiết của vật tư theo tên hoặc từ khoá tên vật tư (ví dụ: 'thép tấm', 'tụ điện', 'điện trở', 'thép cuộn'). "
            +
            "Trả về danh sách các vật tư khớp kết quả kèm theo tên, đơn giá (VNĐ), số lượng tồn kho hiện tại và tên nhóm vật tư. "
            +
            "Sử dụng công cụ này khi khách hàng/nhân viên hỏi về tình trạng còn hàng, tồn kho, giá cả hoặc thông tin của một vật tư cụ thể.")
    public String searchMaterialByName(
            @ToolParam(description = "Tên hoặc từ khoá tên vật tư cần tìm kiếm (không phân biệt hoa thường, ví dụ: 'thép', 'thép tấm')") String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return "Vui lòng cung cấp từ khoá tên vật tư để thực hiện tìm kiếm.";
        }

        log.info("Tool calling searchMaterialByName với keyword='{}'", keyword);
        List<Material> materials = materialRepository.findByNameContainingIgnoreCase(keyword.trim());

        if (materials.isEmpty()) {
            return String.format("Không tìm thấy vật tư nào có tên hoặc từ khoá khớp với '%s' trong cơ sở dữ liệu kho.",
                    keyword);
        }

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Tìm thấy %d vật tư khớp với từ khoá '%s':\n", materials.size(), keyword));
        for (Material m : materials) {
            String groupName = m.getMaterialGroup() != null ? m.getMaterialGroup().getName() : "Chưa phân nhóm";
            sb.append(
                    String.format("- Tên vật tư: %s | Đơn giá: %,.0f VNĐ | Tồn kho: %d | Nhóm vật tư: %s | Mô tả: %s\n",
                            m.getName(),
                            m.getPrice(),
                            m.getStock(),
                            groupName,
                            m.getDescription() != null ? m.getDescription() : "Không có"));
        }
        return sb.toString();
    }

    @Tool(description = "Tra cứu toàn bộ danh sách các vật tư thuộc về một nhóm vật tư / danh mục cụ thể (ví dụ: 'Kim khí xây dựng', 'Linh kiện điện tử', 'Type A', 'Type B'). "
            +
            "Trả về danh sách đầy đủ các vật tư trong nhóm kèm theo tên, đơn giá, số lượng tồn kho và mô tả. " +
            "Sử dụng công cụ này khi người dùng hỏi các câu hỏi chung chung theo nhóm danh mục như: 'Có những vật tư nào thuộc nhóm linh kiện điện tử?', 'Nhóm kim khí gồm những gì?'.")
    public String searchMaterialByGroup(
            @ToolParam(description = "Tên của nhóm vật tư cần tra cứu (ví dụ: 'Linh kiện điện tử', 'Kim khí xây dựng')") String materialGroupName) {

        if (materialGroupName == null || materialGroupName.isBlank()) {
            return "Vui lòng cung cấp tên nhóm vật tư để tra cứu danh sách.";
        }

        log.info("Tool calling searchMaterialByGroup với groupName='{}'", materialGroupName);
        List<Material> materials = materialRepository
                .findByMaterialGroupNameContainingIgnoreCase(materialGroupName.trim());

        if (materials.isEmpty()) {
            return String.format("Không tìm thấy vật tư nào thuộc nhóm vật tư '%s' trong cơ sở dữ liệu kho.",
                    materialGroupName);
        }

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Danh sách %d vật tư thuộc nhóm '%s':\n", materials.size(), materialGroupName));
        for (Material m : materials) {
            sb.append(String.format("- Tên vật tư: %s | Đơn giá: %,.0f VNĐ | Tồn kho: %d | Mô tả: %s\n",
                    m.getName(),
                    m.getPrice(),
                    m.getStock(),
                    m.getDescription() != null ? m.getDescription() : "Không có"));
        }
        return sb.toString();
    }

    @Tool(description = "Tra cứu các thông tin chung về công ty kho hàng SmartWarehouse bao gồm: " +
            "Địa chỉ các kho (kho trung tâm Tân Bình, kho chi nhánh Quang Minh Mê Linh Hà Nội), " +
            "Giờ làm việc và hoạt động của kho (Thứ Hai - Thứ Bảy, Chủ Nhật làm việc thế nào), " +
            "Hotline điều phối (1900 1414), Email, Website, các số máy lẻ nội bộ, " +
            "Chính sách nhập kho (đăng ký trước 4 giờ, kiểm đếm, hạn sử dụng, batch code...), " +
            "Chính sách lưu kho, an toàn PCCC, xử lý hàng tồn kho quá 6 tháng, " +
            "và các câu hỏi thường gặp (FAQ). " +
            "Sử dụng công cụ này khi khách hỏi về quy định, thời gian làm việc, địa điểm, liên hệ hoặc chính sách kho hàng.")
    public String getWarehouseInfo(
            @ToolParam(description = "Câu hỏi hoặc nội dung cần tra cứu về thông tin/chính sách kho hàng") String question) {

        log.info("Tool calling getWarehouseInfo với question='{}'", question);
        return ragService.searchWarehouseInfo(question);
    }
}
