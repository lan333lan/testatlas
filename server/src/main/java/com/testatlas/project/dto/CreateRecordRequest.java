package com.testatlas.project.dto;

import jakarta.validation.constraints.Size;

public record CreateRecordRequest(
        Long testItemId,
        @Size(max = 16) String result,
        @Size(max = 2000) String howTested,
        @Size(max = 2000) String specialTest) {
}
