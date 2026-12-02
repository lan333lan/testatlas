package com.testatlas.catalog.dto;

import java.util.List;

public record ImportResult(int inserted, int skipped, List<String> errors) {
}
