package com.testatlas.project.dto;

import java.util.List;

public record ProjectDetailView(ProjectView project, List<RecordView> records) {
}
