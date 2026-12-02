package com.testatlas.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.testatlas.ai.dto.AiConfigView;
import com.testatlas.ai.dto.AskResult;
import com.testatlas.ai.dto.LocalHint;
import com.testatlas.ai.dto.SaveAiConfigRequest;
import com.testatlas.catalog.TestItem;
import com.testatlas.catalog.TestItemMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AiService {

    private static final Logger log = LoggerFactory.getLogger(AiService.class);

    private static final List<String> KEYWORDS = List.of(
            "登录", "支付", "退款", "库存", "订单", "对账", "消息", "上传",
            "搜索", "并发", "权限", "审批", "安全", "性能", "文件", "回调");

    private final AiConfigMapper configMapper;
    private final CryptoService cryptoService;
    private final TestItemMapper testItemMapper;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .build();
    private final Map<String, CachedAnswer> cache = new ConcurrentHashMap<>();

    public AiService(AiConfigMapper configMapper,
                     CryptoService cryptoService,
                     TestItemMapper testItemMapper,
                     ObjectMapper objectMapper) {
        this.configMapper = configMapper;
        this.cryptoService = cryptoService;
        this.testItemMapper = testItemMapper;
        this.objectMapper = objectMapper;
    }

    public AiConfigView getConfig(long userId) {
        AiConfig config = configMapper.findLatest(userId);
        if (config == null) {
            return new AiConfigView(false, "", "https://api.deepseek.com", "deepseek-chat", false, "");
        }
        String masked;
        try {
            masked = cryptoService.mask(cryptoService.decrypt(config.getApiKeyEncrypted()));
        } catch (Exception e) {
            masked = "****";
        }
        return new AiConfigView(true, config.getProvider(), config.getBaseUrl(), config.getModel(),
                config.getEnabled() != null && config.getEnabled() == 1, masked);
    }

    public void save(long userId, SaveAiConfigRequest request) {
        AiConfig config = new AiConfig();
        config.setUserId(userId);
        config.setProvider(request.provider().trim());
        config.setBaseUrl(request.baseUrl().trim());
        config.setModel(request.model().trim());
        config.setApiKeyEncrypted(cryptoService.encrypt(request.apiKey().trim()));
        config.setEnabled(1);
        configMapper.deleteByUser(userId);
        configMapper.insert(config);
    }

    public void delete(long userId) {
        configMapper.deleteByUser(userId);
    }

    public AskResult ask(long userId, String question) {
        List<LocalHint> hints = localHints(question);
        AiConfig config = configMapper.findLatest(userId);
        if (config == null || config.getEnabled() == null || config.getEnabled() != 1) {
            return new AskResult(question, hints, null, true, "未配置 AI，以下是本地知识库结果");
        }

        String cacheKey = userId + "::" + question;
        CachedAnswer cached = cache.get(cacheKey);
        if (cached != null && !cached.expired()) {
            return new AskResult(question, hints, cached.answer, false, "来自 10 分钟内的缓存");
        }

        try {
            String answer = callAi(config, question, hints);
            cache.put(cacheKey, new CachedAnswer(answer, System.currentTimeMillis()));
            if (cache.size() > 200) {
                cache.clear();
            }
            return new AskResult(question, hints, answer, false, "");
        } catch (Exception e) {
            log.warn("AI 调用失败，降级为本地结果：{}", e.getMessage());
            return new AskResult(question, hints, null, true, "AI 调用失败，已降级为本地结果");
        }
    }

    private List<LocalHint> localHints(String question) {
        Map<Long, LocalHint> merged = new LinkedHashMap<>();
        for (String keyword : KEYWORDS) {
            if (!question.contains(keyword)) {
                continue;
            }
            List<TestItem> items = testItemMapper.search(null, null, null, null, keyword);
            for (TestItem item : items) {
                merged.putIfAbsent(item.getId(), new LocalHint(item.getId(), item.getTitle(), item.getExpected()));
                if (merged.size() >= 5) {
                    return new ArrayList<>(merged.values());
                }
            }
        }
        return new ArrayList<>(merged.values());
    }

    private String callAi(AiConfig config, String question, List<LocalHint> hints) throws Exception {
        String apiKey = cryptoService.decrypt(config.getApiKeyEncrypted());
        String system = "你是资深测试工程师。请给出：测试点、测试步骤、预期结果、风险点。"
                + "要求具体、可执行，不要泛泛而谈。";

        StringBuilder user = new StringBuilder(question);
        if (!hints.isEmpty()) {
            user.append("\n\n本地知识库中的相关测试项（可参考）：");
            hints.forEach(hint -> user.append("\n- ").append(hint.title()));
        }

        Map<String, Object> body = Map.of(
                "model", config.getModel(),
                "temperature", 0.3,
                "messages", List.of(
                        Map.of("role", "system", "content", system),
                        Map.of("role", "user", "content", user.toString())));

        String url = config.getBaseUrl().replaceAll("/+$", "") + "/chat/completions";
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(20))
                .POST(HttpRequest.BodyPublishers.ofString(
                        objectMapper.writeValueAsString(body), StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() / 100 != 2) {
            throw new IllegalStateException("AI 接口返回 " + response.statusCode());
        }
        JsonNode node = objectMapper.readTree(response.body());
        String content = node.path("choices").path(0).path("message").path("content").asText();
        if (content == null || content.isBlank()) {
            throw new IllegalStateException("AI 返回为空");
        }
        return content;
    }

    private record CachedAnswer(String answer, long createdAt) {
        boolean expired() {
            return System.currentTimeMillis() - createdAt > 10 * 60 * 1000L;
        }
    }
}
