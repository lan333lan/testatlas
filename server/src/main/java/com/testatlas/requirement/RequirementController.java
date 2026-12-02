package com.testatlas.requirement;

import com.testatlas.common.ApiResponse;
import com.testatlas.common.UserContext;
import com.testatlas.requirement.dto.AnalysisResult;
import com.testatlas.requirement.dto.AnalyzeRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/requirements")
public class RequirementController {

    private final RequirementService requirementService;

    public RequirementController(RequirementService requirementService) {
        this.requirementService = requirementService;
    }

    @PostMapping("/analyze")
    public ApiResponse<AnalysisResult> analyze(@Valid @RequestBody AnalyzeRequest request) {
        return ApiResponse.ok(requirementService.analyze(UserContext.current().id(), request.text()));
    }

    @GetMapping("/recent")
    public ApiResponse<List<RequirementAnalysis>> recent() {
        return ApiResponse.ok(requirementService.recent(UserContext.current().id()));
    }
}
