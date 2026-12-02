package com.testatlas.project;

import com.testatlas.common.ApiResponse;
import com.testatlas.common.UserContext;
import com.testatlas.project.dto.CreateProjectRequest;
import com.testatlas.project.dto.CreateRecordRequest;
import com.testatlas.project.dto.ProjectDetailView;
import com.testatlas.project.dto.ProjectView;
import com.testatlas.project.dto.RecordView;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @PostMapping
    public ApiResponse<ProjectView> create(@Valid @RequestBody CreateProjectRequest request) {
        return ApiResponse.ok(projectService.create(UserContext.current().id(), request));
    }

    @GetMapping
    public ApiResponse<List<ProjectView>> list(@RequestParam(required = false) String keyword) {
        return ApiResponse.ok(projectService.list(UserContext.current().id(), keyword));
    }

    @GetMapping("/{id}")
    public ApiResponse<ProjectDetailView> detail(@PathVariable long id) {
        return ApiResponse.ok(projectService.detail(id, UserContext.current().id()));
    }

    @PostMapping("/{id}/records")
    public ApiResponse<RecordView> addRecord(@PathVariable long id,
                                             @Valid @RequestBody CreateRecordRequest request) {
        return ApiResponse.ok(projectService.addRecord(id, UserContext.current().id(), request));
    }

    @GetMapping("/similar")
    public ApiResponse<List<ProjectView>> similar(@RequestParam(required = false) String tags,
                                                  @RequestParam(required = false) Long excludeId) {
        return ApiResponse.ok(projectService.similar(UserContext.current().id(), tags, excludeId));
    }
}
