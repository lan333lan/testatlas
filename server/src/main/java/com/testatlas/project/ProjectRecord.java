package com.testatlas.project;

import java.time.LocalDateTime;

public class ProjectRecord {

    private Long id;
    private Long projectId;
    private Long testItemId;
    private String testItemTitle;
    private String result;
    private String howTested;
    private String specialTest;
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public Long getTestItemId() {
        return testItemId;
    }

    public void setTestItemId(Long testItemId) {
        this.testItemId = testItemId;
    }

    public String getTestItemTitle() {
        return testItemTitle;
    }

    public void setTestItemTitle(String testItemTitle) {
        this.testItemTitle = testItemTitle;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public String getHowTested() {
        return howTested;
    }

    public void setHowTested(String howTested) {
        this.howTested = howTested;
    }

    public String getSpecialTest() {
        return specialTest;
    }

    public void setSpecialTest(String specialTest) {
        this.specialTest = specialTest;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
