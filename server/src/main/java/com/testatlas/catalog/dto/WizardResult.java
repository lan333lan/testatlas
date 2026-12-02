package com.testatlas.catalog.dto;

import java.util.List;
import java.util.Map;

public record WizardResult(
        int total,
        Map<String, Long> distribution,
        List<TestItemView> items) {
}
