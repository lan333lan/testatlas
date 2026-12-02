package com.testatlas.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AskRequest(
        @NotBlank(message = "问题不能为空") @Size(max = 2000, message = "最多 2000 字") String question) {
}
