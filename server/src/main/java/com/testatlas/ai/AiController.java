package com.testatlas.ai;

import com.testatlas.ai.dto.AiConfigView;
import com.testatlas.ai.dto.AskRequest;
import com.testatlas.ai.dto.AskResult;
import com.testatlas.ai.dto.SaveAiConfigRequest;
import com.testatlas.common.ApiResponse;
import com.testatlas.common.UserContext;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @GetMapping("/config")
    public ApiResponse<AiConfigView> config() {
        return ApiResponse.ok(aiService.getConfig(UserContext.current().id()));
    }

    @PutMapping("/config")
    public ApiResponse<Void> save(@Valid @RequestBody SaveAiConfigRequest request) {
        aiService.save(UserContext.current().id(), request);
        return ApiResponse.ok(null);
    }

    @DeleteMapping("/config")
    public ApiResponse<Void> delete() {
        aiService.delete(UserContext.current().id());
        return ApiResponse.ok(null);
    }

    @PostMapping("/ask")
    public ApiResponse<AskResult> ask(@Valid @RequestBody AskRequest request) {
        return ApiResponse.ok(aiService.ask(UserContext.current().id(), request.question()));
    }
}
