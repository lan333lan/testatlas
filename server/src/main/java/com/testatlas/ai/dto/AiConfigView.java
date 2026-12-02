package com.testatlas.ai.dto;

public record AiConfigView(
        boolean configured,
        String provider,
        String baseUrl,
        String model,
        boolean enabled,
        String keyMasked) {
}
