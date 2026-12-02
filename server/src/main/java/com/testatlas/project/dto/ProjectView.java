package com.testatlas.project.dto;

import com.testatlas.project.Project;

import java.util.Arrays;
import java.util.List;

public record ProjectView(
        long id,
        String title,
        String productType,
        String description,
        List<String> tags,
        int recordCount,
        String createdAt) {

    public static ProjectView from(Project project) {
        List<String> tagList = project.getTags() == null || project.getTags().isBlank()
                ? List.of()
                : Arrays.stream(project.getTags().split(",")).map(String::trim).filter(v -> !v.isEmpty()).toList();
        return new ProjectView(
                project.getId(),
                project.getTitle(),
                project.getProductType(),
                project.getDescription(),
                tagList,
                project.getRecordCount() == null ? 0 : project.getRecordCount(),
                project.getCreatedAt() == null ? "" : project.getCreatedAt().toString());
    }
}
