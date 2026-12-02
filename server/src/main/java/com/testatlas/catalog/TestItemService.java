package com.testatlas.catalog;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.testatlas.catalog.dto.TestItemView;
import com.testatlas.catalog.dto.WizardResult;
import com.testatlas.common.ApiException;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class TestItemService {

    private final TestItemMapper testItemMapper;
    private final ObjectMapper objectMapper;

    public TestItemService(TestItemMapper testItemMapper, ObjectMapper objectMapper) {
        this.testItemMapper = testItemMapper;
        this.objectMapper = objectMapper;
    }

    public List<TestItemView> search(String type, String target, Integer maxDifficulty, Long categoryId, String keyword) {
        return testItemMapper.search(type, target, maxDifficulty, categoryId, keyword)
                .stream()
                .map(this::toView)
                .toList();
    }

    public TestItemView get(long id) {
        TestItem item = testItemMapper.findById(id);
        if (item == null) {
            throw new ApiException(404, "测试项不存在");
        }
        return toView(item);
    }

    public WizardResult wizard(String type, String target, Integer maxDifficulty, Long categoryId, String keyword) {
        List<TestItemView> items = search(type, target, maxDifficulty, categoryId, keyword);
        Map<String, Long> distribution = new LinkedHashMap<>();
        for (int level = 1; level <= 5; level++) {
            final int current = level;
            long count = items.stream().filter(item -> item.difficulty() == current).count();
            distribution.put("★".repeat(level), count);
        }
        return new WizardResult(items.size(), distribution, items);
    }

    private TestItemView toView(TestItem item) {
        return new TestItemView(
                item.getId(),
                item.getCategoryName(),
                item.getTitle(),
                item.getTestType(),
                item.getTarget(),
                item.getDifficulty() == null ? 1 : item.getDifficulty(),
                item.getPriority(),
                item.getScenario(),
                splitTags(item.getTags()),
                parseSteps(item.getSteps()),
                item.getExpected(),
                item.getTools(),
                item.getPitfalls());
    }

    private List<String> splitTags(String tags) {
        if (tags == null || tags.isBlank()) {
            return List.of();
        }
        return Arrays.stream(tags.split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .toList();
    }

    private List<String> parseSteps(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {
            });
        } catch (Exception e) {
            return List.of(json);
        }
    }
}
