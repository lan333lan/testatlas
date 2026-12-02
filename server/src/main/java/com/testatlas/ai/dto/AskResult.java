package com.testatlas.ai.dto;

import java.util.List;

public record AskResult(
        String question,
        List<LocalHint> localHints,
        String aiAnswer,
        boolean degraded,
        String reason) {
}
