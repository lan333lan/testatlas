package com.testatlas.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SaveAiConfigRequest(
        @NotBlank(message = "provider 不能为空") @Size(max = 24) String provider,
        @NotBlank(message = "baseUrl 不能为空") @Size(max = 255) String baseUrl,
        @NotBlank(message = "apiKey 不能为空") @Size(max = 300) String apiKey,
        @NotBlank(message = "model 不能为空") @Size(max = 64) String model) {
}
