package com.example.epp.modules.plan.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.epp.modules.plan.entity.BizDailyTask;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Insert;

import java.util.List;

@Mapper
public interface DailyTaskMapper extends BaseMapper<BizDailyTask> {

    @Insert("<script>" +
            "INSERT INTO biz_daily_task (plan_id, user_id, task_date, task_name, task_description, task_type, estimated_minutes, status, created_at) VALUES " +
            "<foreach collection='list' item='task' separator=','>" +
            "(#{task.planId}, #{task.userId}, #{task.taskDate}, #{task.taskName}, #{task.taskDescription}, #{task.taskType}, #{task.estimatedMinutes}, #{task.status}, NOW())" +
            "</foreach>" +
            "</script>")
    int insertBatch(List<BizDailyTask> tasks);
}

