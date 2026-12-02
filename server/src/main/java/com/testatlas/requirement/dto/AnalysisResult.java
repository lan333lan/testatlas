package com.testatlas.requirement.dto;

import java.util.List;

public record AnalysisResult(
        List<String> scenes,
        List<String> scope,
        List<FlowStep> flow,
        List<String> elements,
        List<String> risks,
        List<String> relatedItemTitles) {
}
