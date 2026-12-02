package com.testatlas.project;

import com.testatlas.common.ApiException;
import com.testatlas.project.dto.CreateProjectRequest;
import com.testatlas.project.dto.CreateRecordRequest;
import com.testatlas.project.dto.ProjectDetailView;
import com.testatlas.project.dto.ProjectView;
import com.testatlas.project.dto.RecordView;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ProjectService {

    private final ProjectMapper projectMapper;

    public ProjectService(ProjectMapper projectMapper) {
        this.projectMapper = projectMapper;
    }

    @Transactional
    public ProjectView create(long userId, CreateProjectRequest request) {
        Project project = new Project();
        project.setUserId(userId);
        project.setTitle(request.title().trim());
        project.setProductType(request.productType() == null ? "" : request.productType().trim());
        project.setDescription(request.description() == null ? "" : request.description().trim());
        project.setTags(request.tags() == null ? "" : request.tags().trim());
        project.setVisibility("PRIVATE");
        projectMapper.insert(project);
        project.setRecordCount(0);
        return ProjectView.from(project);
    }

    public List<ProjectView> list(long userId, String keyword) {
        return projectMapper.list(userId, keyword).stream().map(ProjectView::from).toList();
    }

    public ProjectDetailView detail(long id, long userId) {
        Project project = projectMapper.findById(id, userId);
        if (project == null) {
            throw new ApiException(404, "项目不存在");
        }
        List<RecordView> records = projectMapper.listRecords(id).stream().map(RecordView::from).toList();
        return new ProjectDetailView(ProjectView.from(project), records);
    }

    @Transactional
    public RecordView addRecord(long projectId, long userId, CreateRecordRequest request) {
        Project project = projectMapper.findById(projectId, userId);
        if (project == null) {
            throw new ApiException(404, "项目不存在");
        }
        ProjectRecord record = new ProjectRecord();
        record.setProjectId(projectId);
        record.setTestItemId(request.testItemId());
        record.setResult(request.result() == null || request.result().isBlank() ? "PASS" : request.result());
        record.setHowTested(request.howTested() == null ? "" : request.howTested());
        record.setSpecialTest(request.specialTest() == null ? "" : request.specialTest());
        projectMapper.insertRecord(record);
        return RecordView.from(record);
    }

    /**
     * 相似项目：标签 Jaccard 相似度，数据量小，直接内存算。
     */
    public List<ProjectView> similar(long userId, String tags, Long excludeId) {
        Set<String> target = new HashSet<>(splitTags(tags));
        if (target.isEmpty()) {
            return List.of();
        }
        return projectMapper.list(userId, null).stream()
                .filter(project -> excludeId == null || !project.getId().equals(excludeId))
                .map(project -> {
                    Set<String> other = new HashSet<>(splitTags(project.getTags()));
                    double score = jaccard(target, other);
                    return new ScoredProject(project, score);
                })
                .filter(scored -> scored.score > 0)
                .sorted((a, b) -> Double.compare(b.score, a.score))
                .limit(5)
                .map(scored -> ProjectView.from(scored.project))
                .toList();
    }

    private double jaccard(Set<String> a, Set<String> b) {
        if (a.isEmpty() || b.isEmpty()) {
            return 0;
        }
        Set<String> intersection = new HashSet<>(a);
        intersection.retainAll(b);
        Set<String> union = new HashSet<>(a);
        union.addAll(b);
        return (double) intersection.size() / union.size();
    }

    private List<String> splitTags(String tags) {
        if (tags == null || tags.isBlank()) {
            return List.of();
        }
        return Arrays.stream(tags.split(",")).map(String::trim).filter(v -> !v.isEmpty()).toList();
    }

    private record ScoredProject(Project project, double score) {
    }
}
