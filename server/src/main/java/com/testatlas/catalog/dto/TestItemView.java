package com.testatlas.catalog.dto;

import java.util.List;

public record TestItemView(
        long id,
        String categoryName,
        String title,
        String testType,
        String target,
        int difficulty,
        String priority,
        String scenario,
        List<String> tags,
        List<String> steps,
        String expected,
        String tools,
        String pitfalls) {
}
