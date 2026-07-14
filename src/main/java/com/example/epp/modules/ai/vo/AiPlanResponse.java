package com.example.epp.modules.ai.vo;

import lombok.Data;
import java.util.Map;

@Data
public class AiPlanResponse {
    private Boolean success;
    private Map<String, Object> planData;
    private String rawResponse;
    private String errorMsg;
    private Long recordId;
}
