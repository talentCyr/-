package com.example.epp.modules.auxiliary.service.impl;

import com.example.epp.modules.auxiliary.entity.BizWrongQuestion;
import com.example.epp.modules.auxiliary.mapper.WrongQuestionMapper;
import com.example.epp.modules.auxiliary.service.WrongQuestionAiService;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
public class WrongQuestionAiServiceImpl implements WrongQuestionAiService {

    @Autowired
    private WrongQuestionMapper wrongQuestionMapper;

    @Autowired
    private ObjectMapper objectMapper;

    private final OkHttpClient httpClient = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build();

    @Value("${ai.api.url:https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation}")
    private String aiApiUrl;

    @Value("${ai.api.key:your-api-key}")
    private String aiApiKey;

    @Value("${ai.model.name:qwen-turbo}")
    private String aiModelName;

    @Override
    public Map<String, Object> analyzeWrongQuestion(Long questionId, Long userId) {
        System.out.println("========================================");
        System.out.println("🤖 开始 AI 分析错题");
        System.out.println("🤖 questionId: " + questionId);
        System.out.println("🤖 userId: " + userId);

        try {
            // 1. 获取错题
            BizWrongQuestion question = wrongQuestionMapper.selectById(questionId);
            System.out.println("📋 查询错题：" + (question != null ? "找到" : "未找到"));

            if (question == null) {
                System.out.println("❌ 错题不存在");
                throw new RuntimeException("错题不存在");
            }

            // ✅ 检查题目内容是否为空
            if (question.getQuestionContent() == null || question.getQuestionContent().trim().isEmpty()) {
                System.out.println("❌ 题目内容为空");
                throw new RuntimeException("题目内容不能为空");
            }

            System.out.println("📝 题目内容长度：" + question.getQuestionContent().length());

            // 2. 构建提示词
            String prompt = buildAnalyzePrompt(question);
            System.out.println("📝 提示词长度：" + prompt.length());
            System.out.println("📝 提示词前 100 字符：" + prompt.substring(0, Math.min(100, prompt.length())));

            // 3. 调用 AI API
            System.out.println("🌐 调用 AI API...");
            String aiResponse = callAiApi(prompt);
            System.out.println("🤖 AI 响应长度：" + aiResponse.length());

            // 4. 解析 AI 响应
            Map<String, Object> analysis = parseAiResponse(aiResponse);
            System.out.println("✅ AI 解析成功");

            // 5. 更新错题记录
            question.setAiAnalysis((String) analysis.get("analysis"));
            question.setAiSuggestions((String) analysis.get("suggestions"));
            question.setKnowledgePoints((String) analysis.get("knowledgePoints"));
            wrongQuestionMapper.updateById(question);
            System.out.println("✅ 错题记录已更新");

            Map<String, Object> result = new HashMap<>();
            result.put("questionId", questionId);
            result.put("analysis", analysis);
            result.put("success", true);

            System.out.println("========================================");
            return result;

        } catch (Exception e) {
            System.out.println("❌ AI 分析失败：" + e.getMessage());
            e.printStackTrace();
            System.out.println("========================================");

            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("questionId", questionId);
            errorResult.put("success", false);
            errorResult.put("error", e.getMessage());
            return errorResult;
        }
    }


    @Override
    public Map<String, Object> batchAnalyze(List<Long> questionIds, Long userId) {
        List<Map<String, Object>> results = new ArrayList<>();
        int successCount = 0;
        int failCount = 0;

        for (Long questionId : questionIds) {
            try {
                Map<String, Object> result = analyzeWrongQuestion(questionId, userId);
                results.add(result);
                successCount++;
            } catch (Exception e) {
                Map<String, Object> result = new HashMap<>();
                result.put("questionId", questionId);
                result.put("success", false);
                result.put("error", e.getMessage());
                results.add(result);
                failCount++;
            }
        }

        Map<String, Object> summary = new HashMap<>();
        summary.put("total", questionIds.size());
        summary.put("success", successCount);
        summary.put("failed", failCount);
        summary.put("results", results);

        return summary;
    }

    private String buildAnalyzePrompt(BizWrongQuestion question) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一位专业的学科辅导老师。请分析以下错题：\n\n");
        prompt.append("【题目】\n").append(question.getQuestionContent()).append("\n\n");
        prompt.append("【学生答案】\n").append(question.getUserAnswer()).append("\n\n");
        prompt.append("【正确答案】\n").append(question.getCorrectAnswer()).append("\n\n");
        if (question.getAnalysis() != null && !question.getAnalysis().isEmpty()) {
            prompt.append("【题目解析】\n").append(question.getAnalysis()).append("\n\n");
        }
        if (question.getErrorReason() != null && !question.getErrorReason().isEmpty()) {
            prompt.append("【错误原因】\n").append(question.getErrorReason()).append("\n\n");
        }

        prompt.append("【输出要求】\n");
        prompt.append("请返回 JSON 格式，包含以下字段：\n");
        prompt.append("{\n");
        prompt.append("  \"knowledgePoints\": \"涉及的知识点\",\n");
        prompt.append("  \"analysis\": \"详细分析，包括错误原因分析\",\n");
        prompt.append("  \"suggestions\": \"学习建议，包括如何避免类似错误\"\n");
        prompt.append("}\n\n");
        prompt.append("请确保 JSON 格式正确，只返回 JSON，不要有其他文字。");

        return prompt.toString();
    }

    private String callAiApi(String prompt) {
        try {
            System.out.println("🔑 API Key: " + (aiApiKey != null && aiApiKey.length() > 10 ? aiApiKey.substring(0, 10) + "..." : "null"));
            System.out.println("📝 Prompt 长度：" + prompt.length());

            // ✅ 1. 检查 API Key 是否配置
            if (aiApiKey == null || aiApiKey.equals("your-api-key") || aiApiKey.isEmpty()) {
                throw new RuntimeException("AI API Key 未配置，请在 application.yml 中配置 ai.api.key");
            }

            // ✅ 2. 检查 prompt 是否为空
            if (prompt == null || prompt.trim().isEmpty()) {
                throw new RuntimeException("提示词不能为空");
            }

            // ✅ 3. 构建请求体（阿里云 DashScope 最新格式）
            Map<String, Object> requestBody = new LinkedHashMap<>();
            requestBody.put("model", aiModelName);

            // ✅ 关键修复：messages 放在 input 对象里
            Map<String, Object> input = new LinkedHashMap<>();
            List<Map<String, String>> messages = new ArrayList<>();
            Map<String, String> requestMessage = new LinkedHashMap<>();  // ✅ 重命名为 requestMessage
            requestMessage.put("role", "user");
            requestMessage.put("content", prompt);
            messages.add(requestMessage);
            input.put("messages", messages);

            requestBody.put("input", input);

            // ✅ 添加参数配置（可选）
            Map<String, Object> parameters = new LinkedHashMap<>();
            parameters.put("result_format", "message");
            requestBody.put("parameters", parameters);

            System.out.println("📤 请求体结构：model + input.messages + parameters");
            System.out.println("📤 messages 数量：" + messages.size());

            String requestBodyJson = objectMapper.writeValueAsString(requestBody);
            System.out.println("📤 完整请求 JSON: " + requestBodyJson);

            RequestBody body = RequestBody.create(
                    requestBodyJson,
                    MediaType.parse("application/json; charset=utf-8")
            );

            Request request = new Request.Builder()
                    .url(aiApiUrl)
                    .post(body)
                    .addHeader("Authorization", "Bearer " + aiApiKey)
                    .addHeader("Content-Type", "application/json")
                    .build();

            try (Response response = httpClient.newCall(request).execute()) {
                String responseBody = response.body() != null ? response.body().string() : "";
                System.out.println("📥 AI API 响应状态码：" + response.code());
                System.out.println("📥 AI API 响应内容：" + responseBody);

                if (!response.isSuccessful()) {
                    throw new IOException("AI API 调用失败：" + response.code() + " - " + responseBody);
                }

                // ✅ 解析响应（新格式）
                Map<String, Object> responseMap = objectMapper.readValue(responseBody, Map.class);
                Map<String, Object> output = (Map<String, Object>) responseMap.get("output");

                if (output != null) {
                    // 新格式：output.choices[0].message.content
                    List<Map<String, Object>> choices = (List<Map<String, Object>>) output.get("choices");
                    if (choices != null && !choices.isEmpty()) {
                        Map<String, Object> choice = choices.get(0);
                        Map<String, Object> responseMessage = (Map<String, Object>) choice.get("message");  // ✅ 重命名为 responseMessage
                        if (responseMessage != null) {
                            String text = (String) responseMessage.get("content");  // ✅ 使用 responseMessage
                            if (text != null && !text.isEmpty()) {
                                System.out.println("✅ AI 响应获取成功，长度：" + text.length());
                                return text;
                            }
                        }
                    }

                    // 旧格式兼容：output.text
                    String text = (String) output.get("text");
                    if (text != null && !text.isEmpty()) {
                        System.out.println("✅ AI 响应获取成功（旧格式），长度：" + text.length());
                        return text;
                    }
                }

                throw new IOException("AI 响应格式错误：" + responseBody);
            }
        } catch (IOException e) {
            System.out.println("❌ AI API 调用异常：" + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("AI API 调用异常：" + e.getMessage());
        }
    }




    private Map<String, Object> parseAiResponse(String aiResponse) {
        try {
            String jsonStr = aiResponse;

            if (aiResponse.contains("```json")) {
                jsonStr = aiResponse.substring(aiResponse.indexOf("```json") + 7);
                jsonStr = jsonStr.substring(0, jsonStr.indexOf("```"));
            } else if (aiResponse.contains("```")) {
                jsonStr = aiResponse.substring(aiResponse.indexOf("```") + 3);
                jsonStr = jsonStr.substring(0, jsonStr.indexOf("```"));
            }

            jsonStr = jsonStr.trim();

            return objectMapper.readValue(jsonStr, Map.class);
        } catch (Exception e) {
            Map<String, Object> fallback = new HashMap<>();
            fallback.put("knowledgePoints", "无法解析");
            fallback.put("analysis", aiResponse);
            fallback.put("suggestions", "请重新尝试分析");
            return fallback;
        }
    }


}

