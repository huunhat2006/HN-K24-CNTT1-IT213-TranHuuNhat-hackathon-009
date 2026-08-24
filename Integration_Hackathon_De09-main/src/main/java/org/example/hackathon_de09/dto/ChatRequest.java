package org.example.hackathon_de09.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ChatRequest(
                @JsonProperty(required = true) String sessionId,

                @JsonProperty(required = true) String message) {
}
