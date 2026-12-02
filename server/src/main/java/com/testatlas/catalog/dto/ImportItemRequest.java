package com.testatlas.catalog.dto;

import java.util.List;

public record ImportItemRequest(
        String categoryCode,
        String title,
        String testType,
        String target,
        Integer difficulty,
        String priority,
        String scenario,
        List<String> tags,
        List<String> steps,
        String expected,
        String tools,
        String pitfalls) {
}
