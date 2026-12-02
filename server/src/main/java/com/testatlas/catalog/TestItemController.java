package com.testatlas.catalog;

import com.testatlas.catalog.dto.TestItemView;
import com.testatlas.catalog.dto.WizardResult;
import com.testatlas.common.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/catalog")
public class TestItemController {

    private final TestItemService testItemService;
    private final CategoryMapper categoryMapper;

    public TestItemController(TestItemService testItemService, CategoryMapper categoryMapper) {
        this.testItemService = testItemService;
        this.categoryMapper = categoryMapper;
    }

    @GetMapping("/categories")
    public ApiResponse<List<Category>> categories() {
        return ApiResponse.ok(categoryMapper.findAll());
    }

    @GetMapping("/items")
    public ApiResponse<List<TestItemView>> items(@RequestParam(required = false) String type,
                                                 @RequestParam(required = false) String target,
                                                 @RequestParam(required = false) Integer maxDifficulty,
                                                 @RequestParam(required = false) Long categoryId,
                                                 @RequestParam(required = false) String keyword) {
        return ApiResponse.ok(testItemService.search(type, target, maxDifficulty, categoryId, keyword));
    }

    @GetMapping("/items/{id}")
    public ApiResponse<TestItemView> item(@PathVariable long id) {
        return ApiResponse.ok(testItemService.get(id));
    }

    @GetMapping("/wizard")
    public ApiResponse<WizardResult> wizard(@RequestParam(required = false) String type,
                                            @RequestParam(required = false) String target,
                                            @RequestParam(required = false) Integer maxDifficulty,
                                            @RequestParam(required = false) Long categoryId,
                                            @RequestParam(required = false) String keyword) {
        return ApiResponse.ok(testItemService.wizard(type, target, maxDifficulty, categoryId, keyword));
    }
}
