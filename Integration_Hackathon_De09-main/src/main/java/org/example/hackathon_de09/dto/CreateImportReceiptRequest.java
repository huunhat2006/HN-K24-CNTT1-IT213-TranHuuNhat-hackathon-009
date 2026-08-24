package org.example.hackathon_de09.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import java.util.List;

public record CreateImportReceiptRequest(
                @JsonProperty(required = true) @JsonPropertyDescription("Số điện thoại của nhân viên tạo phiếu nhập kho (ví dụ: '0901234567', '0912345678')") String staffPhone,

                @JsonPropertyDescription("Họ và tên của nhân viên tạo phiếu (nếu có)") String staffName,

                @JsonProperty(required = true) @JsonPropertyDescription("Danh sách các vật tư cần nhập kèm số lượng") List<ImportItemRequest> items) {
}
