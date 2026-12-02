package com.testatlas.requirement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AnalyzeRequest(
        @NotBlank(message = "需求描述不能为空") @Size(max = 5000, message = "最多 5000 字") String text) {
}
