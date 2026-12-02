package com.testatlas.project.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateProjectRequest(
        @NotBlank(message = "标题不能为空") @Size(max = 120, message = "标题最多 120 字") String title,
        @Size(max = 64) String productType,
        @Size(max = 1000) String description,
        @Size(max = 255) String tags) {
}
