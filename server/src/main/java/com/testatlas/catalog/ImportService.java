package com.testatlas.catalog;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.testatlas.catalog.dto.ImportItemRequest;
import com.testatlas.catalog.dto.ImportResult;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ImportService {

    private final TestItemMapper testItemMapper;
    private final CategoryMapper categoryMapper;
    private final ObjectMapper objectMapper;

    public ImportService(TestItemMapper testItemMapper, CategoryMapper categoryMapper, ObjectMapper objectMapper) {
        this.testItemMapper = testItemMapper;
        this.categoryMapper = categoryMapper;
        this.objectMapper = objectMapper;
    }

    public ImportResult importItems(List<ImportItemRequest> items) {
        int inserted = 0;
        int skipped = 0;
        List<String> errors = new ArrayList<>();

        for (ImportItemRequest request : items) {
            if (request.title() == null || request.title().isBlank()) {
                errors.add("标题为空，已跳过");
                continue;
            }
            Category category = categoryMapper.findByCode(request.categoryCode());
            if (category == null) {
                errors.add(request.title() + ": 分类 code 不存在 (" + request.categoryCode() + ")");
                continue;
            }
            TestItem item = new TestItem();
            item.setCategoryId(category.getId());
            item.setTitle(request.title().trim());
            item.setTestType(request.testType() == null ? "FUNCTION" : request.testType());
            item.setTarget(request.target() == null ? "BACKEND" : request.target());
            item.setDifficulty(request.difficulty() == null ? 2 : request.difficulty());
            item.setPriority(request.priority() == null ? "P1" : request.priority());
            item.setScenario(request.scenario() == null ? category.getName() : request.scenario());
            item.setTags(request.tags() == null ? "" : String.join(",", request.tags()));
            try {
                item.setSteps(objectMapper.writeValueAsString(
                        request.steps() == null ? List.of() : request.steps()));
            } catch (Exception e) {
                errors.add(request.title() + ": steps 序列化失败");
                continue;
            }
            item.setExpected(request.expected() == null ? "" : request.expected());
            item.setTools(request.tools() == null ? "" : request.tools());
            item.setPitfalls(request.pitfalls() == null ? "" : request.pitfalls());

            int rows = testItemMapper.insertIgnore(item);
            if (rows > 0) {
                inserted++;
            } else {
                skipped++;
            }
        }
        return new ImportResult(inserted, skipped, errors);
    }
}
