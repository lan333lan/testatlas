package com.testatlas.project.dto;

import com.testatlas.project.ProjectRecord;

public record RecordView(
        long id,
        Long testItemId,
        String testItemTitle,
        String result,
        String howTested,
        String specialTest,
        String createdAt) {

    public static RecordView from(ProjectRecord record) {
        return new RecordView(
                record.getId(),
                record.getTestItemId(),
                record.getTestItemTitle(),
                record.getResult(),
                record.getHowTested(),
                record.getSpecialTest(),
                record.getCreatedAt() == null ? "" : record.getCreatedAt().toString());
    }
}
