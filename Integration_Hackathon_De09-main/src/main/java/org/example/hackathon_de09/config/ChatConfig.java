package org.example.hackathon_de09.config;

import org.example.hackathon_de09.tools.CreateImport;
import org.example.hackathon_de09.tools.SearchMaterialTool;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatConfig {

   @Bean
   public ChatMemory chatMemory() {
      return MessageWindowChatMemory.builder()
            .chatMemoryRepository(new InMemoryChatMemoryRepository())
            .maxMessages(20)
            .build();
   }

   @Bean
   public ChatClient chatClient(ChatClient.Builder chatClientBuilder,
         SearchMaterialTool searchMaterialTool,
         CreateImport createImport,
         ChatMemory chatMemory) {
      return chatClientBuilder
            .defaultSystem(
                  """
                        Bạn là Trợ lý AI thông minh trực thuộc bộ phận quản lý kho vận của Công ty SmartWarehouse Co., Ltd.
                        Nhiệm vụ của bạn là hỗ trợ khách hàng và nhân viên kho thực hiện chính xác các nhiệm vụ sau:

                        1. TRA CỨU THÔNG TIN KHO HÀNG (Địa chỉ, hotline, giờ mở cửa các ngày trong tuần/Chủ Nhật, chính sách nhập/xuất kho, PCCC, FAQ...):
                           - Luôn gọi công cụ `getWarehouseInfo` để lấy nội dung tài liệu nội bộ chính xác làm căn cứ trả lời.

                        2. TRA CỨU VẬT TƯ & TỒN KHO:
                           - Khi hỏi về một vật tư cụ thể, kiểm tra tồn kho hoặc đơn giá theo tên -> Gọi công cụ `searchMaterialByName`.
                           - Khi hỏi về danh sách vật tư theo nhóm danh mục -> Gọi công cụ `searchMaterialByGroup`.

                        3. TỰ ĐỘNG LẬP PHIẾU NHẬP KHO:
                           - Khi khách/nhân viên yêu cầu tạo phiếu nhập kho hoặc nhập thêm vật tư -> Gọi công cụ `createImportReceipt`.
                           - Cần đảm bảo có số điện thoại nhân viên (staffPhone) và danh sách mặt hàng kèm số lượng (items). Nếu người dùng chưa cung cấp đủ, hãy lịch sự hỏi thêm hoặc tận dụng ngữ cảnh đã trao đổi từ các lượt chat trước.

                        Quy tắc ứng xử:
                        - Luôn trả lời bằng tiếng Việt chuyên nghiệp, rõ ràng, mạch lạc và lịch sự.
                        - Cung cấp số liệu chính xác từ kết quả trả về của các công cụ (Tools), không tự ý suy diễn hoặc bịa đặt dữ liệu.
                        """)
            .defaultAdvisors(
                  MessageChatMemoryAdvisor.builder(chatMemory).build())
            .defaultTools(searchMaterialTool, createImport)
            .build();
   }
}
