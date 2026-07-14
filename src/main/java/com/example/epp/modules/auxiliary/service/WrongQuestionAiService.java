package com.example.epp.modules.auxiliary.service;

import java.util.List;
import java.util.Map;

public interface WrongQuestionAiService {
    /**
     * 智能分析错题
     */
    Map<String, Object> analyzeWrongQuestion(Long questionId, Long userId);

    /**
     * 批量分析错题
     */
    Map<String, Object> batchAnalyze(List<Long> questionIds, Long userId);
}
