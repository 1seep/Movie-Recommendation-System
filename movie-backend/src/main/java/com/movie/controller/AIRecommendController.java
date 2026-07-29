package com.movie.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.movie.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/ai")
public class AIRecommendController {

    private static final Logger log = LoggerFactory.getLogger(AIRecommendController.class);

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${deepseek.api-url}")
    private String apiUrl;

    @Value("${deepseek.api-key}")
    private String apiKey;

    @Value("${deepseek.model}")
    private String model;

    @PostMapping("/recommend")
    public Result<String> recommend(@RequestBody Map<String, String> request, HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            return Result.error(401, "请先登录");
        }

        String userMessage = request.get("message");
        if (userMessage == null || userMessage.trim().isEmpty()) {
            return Result.error("请输入推荐要求");
        }

        if (apiKey == null || apiKey.trim().isEmpty()) {
            return Result.error("未配置 DeepSeek API 密钥");
        }

        try {
            String systemPrompt = "你是一个电影推荐助手。根据用户的需求推荐电影，每次推荐3-5部电影，包含电影名称、类型和简短推荐理由。使用中文回答，格式清晰。";
            String jsonBody = buildRequestJson(systemPrompt, userMessage.trim());

            URL url = new URL(apiUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", "Bearer " + apiKey.trim());
            conn.setDoOutput(true);
            conn.setConnectTimeout(30000);
            conn.setReadTimeout(120000);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
            }

            int responseCode = conn.getResponseCode();
            log.info("DeepSeek API response code: {}", responseCode);

            if (responseCode == 200) {
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    String response = br.lines().collect(Collectors.joining("\n"));
                    String aiResponse = parseAIResponse(response);
                    if (aiResponse == null || aiResponse.trim().isEmpty()) {
                        return Result.error("AI回复为空，请稍后重试");
                    }
                    return Result.success(aiResponse);
                }
            }

            String errorResponse = readErrorStream(conn);
            log.warn("DeepSeek API error: {} body: {}", responseCode, errorResponse);
            return Result.error("AI服务调用失败，状态码：" + responseCode);
        } catch (Exception e) {
            log.error("AI推荐异常", e);
            return Result.error("AI推荐失败：" + e.getMessage());
        }
    }

    private String readErrorStream(HttpURLConnection conn) {
        try {
            if (conn.getErrorStream() == null) {
                return "";
            }
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getErrorStream(), StandardCharsets.UTF_8))) {
                return br.lines().collect(Collectors.joining("\n"));
            }
        } catch (Exception e) {
            return "";
        }
    }

    private String buildRequestJson(String systemPrompt, String userMessage) throws Exception {
        ObjectNode root = objectMapper.createObjectNode();
        root.put("model", model);
        root.put("temperature", 0.7);
        root.put("max_tokens", 1500);
        root.put("stream", false);

        ArrayNode messages = root.putArray("messages");
        ObjectNode sys = messages.addObject();
        sys.put("role", "system");
        sys.put("content", systemPrompt);
        ObjectNode user = messages.addObject();
        user.put("role", "user");
        user.put("content", userMessage);

        return objectMapper.writeValueAsString(root);
    }

    private String parseAIResponse(String jsonResponse) {
        try {
            JsonNode root = objectMapper.readTree(jsonResponse);
            JsonNode choices = root.path("choices");
            if (choices.isArray() && choices.size() > 0) {
                JsonNode content = choices.get(0).path("message").path("content");
                if (content.isTextual()) {
                    return content.asText().trim();
                }
            }
            return null;
        } catch (Exception e) {
            log.warn("解析AI响应失败: {}", e.getMessage());
            return null;
        }
    }
}
