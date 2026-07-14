package com.example.epp.modules.user.service;

import com.example.epp.modules.user.vo.UserHomeVO;
import java.util.Map;

public interface UserHomeService {
    UserHomeVO getUserHomeStats(Long userId);
    Map<String, Object> getRecentActivity(Long userId);
}

