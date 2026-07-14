package com.example.epp.modules.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.epp.modules.ai.service.AiPlanService;
import com.example.epp.modules.ai.vo.AiPlanRequest;
import com.example.epp.modules.ai.vo.AiPlanResponse;
import com.example.epp.modules.ai.entity.BizAiPlanRecord;
import com.example.epp.modules.ai.mapper.AiPlanRecordMapper;
import com.example.epp.modules.plan.entity.BizStudyPlan;
import com.example.epp.modules.plan.entity.BizDailyTask;
import com.example.epp.modules.plan.mapper.PlanMapper;
import com.example.epp.modules.plan.mapper.DailyTaskMapper;
import com.example.epp.modules.experience.entity.BizExperience;
import com.example.epp.modules.experience.mapper.ExperienceMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
public class AiPlanServiceImpl implements AiPlanService {

    @Autowired
    private AiPlanRecordMapper aiPlanRecordMapper;

    @Autowired
    private PlanMapper planMapper;

    @Autowired
    private DailyTaskMapper dailyTaskMapper;

    @Autowired
    private ExperienceMapper experienceMapper;

    @Autowired
    private ObjectMapper objectMapper;

    private final OkHttpClient httpClient = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build();

    @Value("${ai.api.url:https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation}")
    private String aiApiUrl;

    @Value("${ai.api.key:sk-ec03203c540d448e8f53ae47d9b3396a}")
    private String aiApiKey;

    @Value("${ai.model.name:qwen-turbo}")
    private String aiModelName;

    @Override
    public AiPlanResponse generatePlan(AiPlanRequest request) {
        AiPlanResponse response = new AiPlanResponse();

        try {
            System.out.println("========================================");
            System.out.println("🔍 开始生成 AI 计划...");
            System.out.println("   API Key: " + (aiApiKey != null && aiApiKey.length() > 10 ? aiApiKey.substring(0, 10) + "..." : "null"));
            System.out.println("   API URL: " + aiApiUrl);
            System.out.println("   Model: " + aiModelName);
            System.out.println("========================================");

            String prompt = buildPrompt(request);
            String aiResponse = callAiApi(prompt);
            Map<String, Object> planData = parseAiResponse(aiResponse);
            saveAiRecord(request.getUserId(), request.getPrompt(), aiResponse, planData);

            response.setSuccess(true);
            response.setPlanData(planData);
            response.setRawResponse(aiResponse);

        } catch (Exception e) {
            System.err.println("❌ AI 生成失败：" + e.getMessage());
            e.printStackTrace();
            response.setSuccess(false);
            response.setErrorMsg(e.getMessage());
            saveAiRecord(request.getUserId(), request.getPrompt(), null, null, e.getMessage());
        }

        return response;
    }


    private String callAiApi(String prompt) throws IOException {
        System.out.println("\n📡 调用 AI API...");

        // 1. 构建符合要求的请求体
        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("model", aiModelName);

        // input 对象包含 messages
        Map<String, Object> input = new LinkedHashMap<>();
        List<Map<String, String>> messages = new ArrayList<>();
        Map<String, String> message = new LinkedHashMap<>();
        message.put("role", "user");
        message.put("content", prompt);
        messages.add(message);
        input.put("messages", messages);
        requestBody.put("input", input);

        // parameters
        Map<String, Object> parameters = new LinkedHashMap<>();
        parameters.put("temperature", 0.8);
        parameters.put("max_tokens", 4096);
        requestBody.put("parameters", parameters);

        // 2. 序列化为 JSON
        String requestBodyJson = objectMapper.writeValueAsString(requestBody);
        System.out.println("   请求体 JSON:");
        System.out.println("   " + requestBodyJson);

        // 3. 验证是否包含 input
        if (!requestBodyJson.contains("\"input\"")) {
            throw new IOException("请求体 JSON 不包含 input 字段！");
        }

        // 4. 发送请求（使用 OkHttp）
        MediaType JSON_TYPE = MediaType.parse("application/json; charset=utf-8");
        RequestBody body = RequestBody.create(requestBodyJson, JSON_TYPE);
        Request request = new Request.Builder()
                .url(aiApiUrl)
                .post(body)
                .addHeader("Authorization", "Bearer " + aiApiKey)
                .addHeader("Content-Type", "application/json")
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "";
            System.out.println("   响应状态码：" + response.code());
            System.out.println("   响应体:");
            System.out.println("   " + responseBody);

            if (!response.isSuccessful()) {
                throw new IOException("AI API 调用失败：" + response.code() + " - " + responseBody);
            }

            // 解析响应
            Map<String, Object> responseMap = objectMapper.readValue(responseBody, Map.class);
            Map<String, Object> output = (Map<String, Object>) responseMap.get("output");
            if (output != null) {
                String text = (String) output.get("text");
                if (text != null && !text.isEmpty()) {
                    System.out.println("   ✅ AI 响应获取成功");
                    return text;
                }
            }
            throw new IOException("AI 响应格式错误：" + responseBody);
        }
    }


    private String buildPrompt(AiPlanRequest request) {
        // ✅ 1. 计算开始和结束日期
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(request.getDays());
        String startDateStr = startDate.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String endDateStr = endDate.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        // ✅ 2. 根据备考时长合理分配学习阶段
        int totalDays = request.getDays();
        int stage1End = (int) (totalDays * 0.3);  // 前 30% 为基础阶段
        int stage2End = (int) (totalDays * 0.7);  // 前 70% 为强化阶段
        int stage3End = totalDays;                 // 最后为冲刺阶段

        // ✅ 3. 根据基础水平生成个性化描述
        String baseLevelDesc = getBaseLevelDescription(request.getBaseLevel());

        StringBuilder prompt = new StringBuilder();
        prompt.append("你是一位专业的学习计划制定专家。请根据以下信息为用户生成一个详细的学习计划：\n\n");

        prompt.append("【用户信息】\n");
        prompt.append("- 考试类别：").append(request.getCategoryName()).append("\n");
        prompt.append("- 目标分数/学校：").append(request.getTargetScore()).append("\n");
        prompt.append("- 当前基础：").append(request.getBaseLevel()).append("（").append(baseLevelDesc).append("）\n");
        prompt.append("- 备考时长：").append(totalDays).append("天\n");
        prompt.append("- 每日可用时间：").append(request.getDailyHours()).append("小时\n");
        prompt.append("- 计划开始日期：").append(startDateStr).append("\n");
        prompt.append("- 计划结束日期：").append(endDateStr).append("\n");
        if (request.getPrompt() != null && !request.getPrompt().isEmpty()) {
            prompt.append("- 特殊需求：").append(request.getPrompt()).append("\n");
        }
        prompt.append("\n");

        prompt.append("【输出要求】\n");
        prompt.append("请返回 JSON 格式，包含以下两个字段：\n");
        prompt.append("{\n");
        prompt.append("  \"plan\": {\n");
        prompt.append("    \"planName\": \"").append(request.getCategoryName()).append(request.getDays()).append("天备考计划\",\n");
        prompt.append("    \"categoryId\": 1,\n");
        prompt.append("    \"targetScore\": \"").append(request.getTargetScore()).append("\",\n");
        prompt.append("    \"startDate\": \"").append(startDateStr).append("\",\n");
        prompt.append("    \"endDate\": \"").append(endDateStr).append("\",\n");
        prompt.append("    \"dailyHours\": ").append(request.getDailyHours()).append(",\n");
        prompt.append("    \"baseLevel\": \"").append(request.getBaseLevel()).append("\",\n");
        prompt.append("    \"structure\": {\n");
        prompt.append("      \"stages\": [\n");

        // ✅ 阶段 1：基础阶段
        prompt.append("        {\n");
        prompt.append("          \"stageName\": \"基础阶段\",\n");
        prompt.append("          \"startDay\": 1,\n");
        prompt.append("          \"endDay\": ").append(stage1End).append(",\n");
        prompt.append("          \"description\": \"系统学习基础知识，建立知识框架\",\n");
        prompt.append("          \"tasks\": [\n");
        prompt.append("            {\"name\": \"学习基础概念\", \"description\": \"掌握核心知识点\", \"type\": \"study\", \"duration\": ").append(request.getDailyHours() * 60).append("}\n");
        prompt.append("          ]\n");
        prompt.append("        },\n");

        // ✅ 阶段 2：强化阶段
        prompt.append("        {\n");
        prompt.append("          \"stageName\": \"强化阶段\",\n");
        prompt.append("          \"startDay\": ").append(stage1End + 1).append(",\n");
        prompt.append("          \"endDay\": ").append(stage2End).append(",\n");
        prompt.append("          \"description\": \"强化练习，提升解题能力\",\n");
        prompt.append("          \"tasks\": [\n");
        prompt.append("            {\"name\": \"专项练习\", \"description\": \"针对薄弱知识点强化训练\", \"type\": \"practice\", \"duration\": ").append(request.getDailyHours() * 60).append("}\n");
        prompt.append("          ]\n");
        prompt.append("        },\n");

        // ✅ 阶段 3：冲刺阶段
        prompt.append("        {\n");
        prompt.append("          \"stageName\": \"冲刺阶段\",\n");
        prompt.append("          \"startDay\": ").append(stage2End + 1).append(",\n");
        prompt.append("          \"endDay\": ").append(stage3End).append(",\n");
        prompt.append("          \"description\": \"模拟考试，查漏补缺\",\n");
        prompt.append("          \"tasks\": [\n");
        prompt.append("            {\"name\": \"模拟测试\", \"description\": \"全真模拟考试环境\", \"type\": \"exam\", \"duration\": ").append(request.getDailyHours() * 60).append("}\n");
        prompt.append("          ]\n");
        prompt.append("        }\n");

        prompt.append("      ]\n");
        prompt.append("    }\n");
        prompt.append("  },\n");
        prompt.append("  \"analysis\": {\n");
        prompt.append("    \"summary\": \"根据用户").append(request.getBaseLevel()).append("基础，").append(totalDays).append("天备考时间的整体分析\",\n");
        prompt.append("    \"strengths\": [\"有明确的备考目标\", \"每日有充足的学习时间\"],\n");
        prompt.append("    \"weaknesses\": [\"").append(baseLevelDesc).append("\", \"备考时间相对紧张\"],\n");
        prompt.append("    \"suggestions\": [\"建议每天保持").append(request.getDailyHours()).append("小时学习\", \"定期复习巩固\", \"多做模拟测试\"],\n");
        prompt.append("    \"tips\": \"保持良好心态，合理安排休息时间\"\n");
        prompt.append("  }\n");
        prompt.append("}\n\n");
        prompt.append("请确保 JSON 格式正确，只返回 JSON，不要有其他文字。");

        return prompt.toString();
    }

    private String getBaseLevelDescription(String baseLevel) {
        if (baseLevel == null) return "未知";
        switch (baseLevel.toLowerCase()) {
            case "beginner":
                return "零基础，需要从基础概念开始学习";
            case "intermediate":
                return "有一定基础，需要系统复习和强化";
            case "advanced":
                return "基础较好，需要冲刺提高";
            default:
                return baseLevel;
        }
    }

    private Map<String, Object> parseAiResponse(String aiResponse) throws JsonProcessingException {
        String jsonStr = aiResponse;

        // 提取 JSON 部分
        if (aiResponse.contains("```json")) {
            jsonStr = aiResponse.substring(aiResponse.indexOf("```json") + 7);
            jsonStr = jsonStr.substring(0, jsonStr.indexOf("```"));
        } else if (aiResponse.contains("```")) {
            jsonStr = aiResponse.substring(aiResponse.indexOf("```") + 3);
            jsonStr = jsonStr.substring(0, jsonStr.indexOf("```"));
        }

        jsonStr = jsonStr.trim();

        Map<String, Object> fullResponse = objectMapper.readValue(jsonStr, Map.class);

        // 分离计划和分析
        Map<String, Object> result = new HashMap<>();
        result.put("plan", fullResponse.get("plan"));
        result.put("analysis", fullResponse.get("analysis"));

        return result;
    }

    private void saveAiRecord(Long userId, String prompt, String response, Map<String, Object> planData) {
        saveAiRecord(userId, prompt, response, planData, null);
    }

    private void saveAiRecord(Long userId, String prompt, String response, Map<String, Object> planData, String errorMsg) {
        BizAiPlanRecord record = new BizAiPlanRecord();
        record.setUserId(userId);
        record.setPromptText(prompt);
        record.setAiResponse(response);

        if (planData != null) {
            try {
                record.setPlanStructure(objectMapper.writeValueAsString(planData));
            } catch (JsonProcessingException e) {
                record.setPlanStructure("{}");
            }
        }

        record.setModelName(aiModelName);
        record.setStatus(errorMsg != null ? "failed" : "success");
        record.setErrorMessage(errorMsg);
        aiPlanRecordMapper.insert(record);
    }

    @Override
    @Transactional
    public BizStudyPlan saveGeneratedPlan(Long userId, AiPlanResponse aiResponse) {
        Map<String, Object> responseData = aiResponse.getPlanData();
        Map<String, Object> planData = (Map<String, Object>) responseData.get("plan");
        Map<String, Object> analysisData = (Map<String, Object>) responseData.get("analysis");

        BizStudyPlan plan = new BizStudyPlan();
        plan.setUserId(userId);
        plan.setPlanName(getStringValue(planData, "planName", "AI 生成计划"));
        plan.setCategoryId(getIntValue(planData, "categoryId", 1));
        plan.setTargetScore(getStringValue(planData, "targetScore"));

        String startDateStr = getStringValue(planData, "startDate");
        String endDateStr = getStringValue(planData, "endDate");

        plan.setStartDate(startDateStr != null && !startDateStr.isEmpty() ? LocalDate.parse(startDateStr) : LocalDate.now());
        plan.setEndDate(endDateStr != null && !endDateStr.isEmpty() ? LocalDate.parse(endDateStr) : LocalDate.now().plusDays(90));

        plan.setDailyHours(getDoubleValue(planData, "dailyHours", 3.0));
        plan.setBaseLevel(getStringValue(planData, "baseLevel"));
        plan.setPlanStatus("ongoing");

        try {
            plan.setPlanStructure(objectMapper.writeValueAsString(planData.get("structure")));
        } catch (JsonProcessingException e) {
            plan.setPlanStructure("{}");
        }

        planMapper.insert(plan);

        //  保存分析到 AI 记录
        if (aiResponse.getRecordId() != null) {
            BizAiPlanRecord record = aiPlanRecordMapper.selectById(aiResponse.getRecordId());
            if (record != null && analysisData != null) {
                try {
                    record.setAiAnalysis(objectMapper.writeValueAsString(analysisData));
                    aiPlanRecordMapper.updateById(record);
                } catch (JsonProcessingException e) {
                    e.printStackTrace();
                }
            }
        }

        return plan;
    }

    @Override
    @Transactional
    public void generateDailyTasks(BizStudyPlan plan) {
        LocalDate startDate = plan.getStartDate();
        LocalDate endDate = plan.getEndDate();
        long totalDays = ChronoUnit.DAYS.between(startDate, endDate) + 1;

        Map<String, Object> structure;
        try {
            structure = objectMapper.readValue(plan.getPlanStructure(), Map.class);
        } catch (JsonProcessingException e) {
            return;
        }

        List<Map<String, Object>> stages = getStructureList(structure, "stages");
        if (stages == null) return;

        List<BizDailyTask> tasks = new ArrayList<>();

        for (Map<String, Object> stage : stages) {
            int startDay = getIntValue(stage, "startDay", 1);
            int endDay = getIntValue(stage, "endDay", 1);
            List<Map<String, Object>> tasksInStage = getStructureList(stage, "tasks");

            if (tasksInStage == null) continue;

            for (int day = startDay; day <= endDay && day <= totalDays; day++) {
                LocalDate taskDate = startDate.plusDays(day - 1);

                for (Map<String, Object> taskInfo : tasksInStage) {
                    BizDailyTask task = new BizDailyTask();
                    task.setPlanId(plan.getPlanId());
                    task.setUserId(plan.getUserId());
                    task.setTaskDate(taskDate);
                    task.setTaskName(getStringValue(taskInfo, "name", "学习任务"));
                    task.setTaskDescription(getStringValue(taskInfo, "description"));
                    task.setTaskType(getStringValue(taskInfo, "type", "study"));
                    task.setEstimatedMinutes(getIntValue(taskInfo, "duration", 60));
                    task.setStatus("pending");
                    tasks.add(task);
                }
            }
        }

        if (!tasks.isEmpty()) {
            for (BizDailyTask task : tasks) {
                dailyTaskMapper.insert(task);
            }
        }
    }

    private List<BizExperience> getRelatedExperiences(Integer categoryId) {
        LambdaQueryWrapper<BizExperience> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BizExperience::getCategoryId, categoryId)
                .eq(BizExperience::getReviewStatus, "approved")
                .orderByDesc(BizExperience::getLikeCount)
                .last("LIMIT 5");
        return experienceMapper.selectList(wrapper);
    }

    private String getStringValue(Map<String, Object> map, String key) {
        return getStringValue(map, key, "");
    }

    private String getStringValue(Map<String, Object> map, String key, String defaultValue) {
        if (map == null || !map.containsKey(key)) {
            return defaultValue;
        }
        Object value = map.get(key);
        return value != null ? value.toString() : defaultValue;
    }

    private int getIntValue(Map<String, Object> map, String key) {
        return getIntValue(map, key, 0);
    }

    private int getIntValue(Map<String, Object> map, String key, int defaultValue) {
        if (map == null || !map.containsKey(key)) {
            return defaultValue;
        }
        Object value = map.get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private double getDoubleValue(Map<String, Object> map, String key) {
        return getDoubleValue(map, key, 0.0);
    }

    private double getDoubleValue(Map<String, Object> map, String key, double defaultValue) {
        if (map == null || !map.containsKey(key)) {
            return defaultValue;
        }
        Object value = map.get(key);
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        try {
            return Double.parseDouble(value.toString());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> getStructureList(Map<String, Object> map, String key) {
        if (map == null || !map.containsKey(key)) {
            return new ArrayList<>();
        }
        Object value = map.get(key);
        if (value instanceof List) {
            return (List<Map<String, Object>>) value;
        }
        return new ArrayList<>();
    }
}
