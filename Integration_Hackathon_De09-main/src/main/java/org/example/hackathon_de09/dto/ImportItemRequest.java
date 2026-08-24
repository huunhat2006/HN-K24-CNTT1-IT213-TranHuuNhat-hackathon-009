package org.example.hackathon_de09.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

public record ImportItemRequest(
                @JsonProperty(required = true) @JsonPropertyDescription("Tên chính xác của vật tư cần nhập kho (ví dụ: 'Thép tấm', 'Điện trở 10k', 'Tụ điện 100uF')") String materialName,

                @JsonProperty(required = true) @JsonPropertyDescription("Số lượng vật tư cần nhập thêm vào kho (phải là số nguyên dương > 0)") Integer quantity) {
}
