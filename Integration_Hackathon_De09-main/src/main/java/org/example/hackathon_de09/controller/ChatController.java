package org.example.hackathon_de09.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hackathon_de09.dto.ChatRequest;
import org.example.hackathon_de09.dto.ChatResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
@Slf4j
public class ChatController {

        private final ChatClient chatClient;

        @PostMapping
        public ResponseEntity<ChatResponse> chat(@RequestBody ChatRequest request) {
                if (request == null) {
                        return ResponseEntity.badRequest()
                                        .body(new ChatResponse("", "Yêu cầu không hợp lệ:Request bị trống"));
                }

                String message = request.message();
                if (message == null || message.isBlank()) {
                        return ResponseEntity.badRequest()
                                        .body(new ChatResponse(request.sessionId(), "Nội dung không được để trống"));
                }

                String effectiveSessionId = (request.sessionId() != null && !request.sessionId().isBlank())
                                ? request.sessionId().trim()
                                : UUID.randomUUID().toString();

                log.info("Nhận tin nhắn chat từ sessionId='{}': '{}'", effectiveSessionId, message);

                try {
                        String aiResponse = this.chatClient.prompt()
                                        .user(message)
                                        .advisors(advisorSpec -> advisorSpec
                                                        .param("chat_memory_conversation_id", effectiveSessionId)
                                                        .param("chat_memory_retrieve_size", 20))
                                        .call()
                                        .content();

                        log.info("Phản hồi AI cho sessionId='{}' thành công.", effectiveSessionId);
                        return ResponseEntity.ok(new ChatResponse(effectiveSessionId, aiResponse));
                } catch (Exception e) {
                        log.error("Lỗi khi xử lý hội thoại AI cho sessionId='{}': {}", effectiveSessionId,
                                        e.getMessage(), e);
                        return ResponseEntity.internalServerError().body(
                                        new ChatResponse(effectiveSessionId,
                                                        "Đã có lỗi xảy ra trong quá trình xử lý yêu cầu: "
                                                                        + e.getMessage()));
                }
        }
}
