package com.example.epp.config;

import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.TimeZone;

@Configuration
public class JacksonConfig {

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer customizer() {
        return builder -> {
            // 1. 设置全局日期格式 (针对 java.util.Date)
            builder.simpleDateFormat("yyyy-MM-dd HH:mm:ss");

            // 2. 设置时区
            builder.timeZone(TimeZone.getTimeZone("Asia/Shanghai"));

            // 3. 配置特性
            builder.featuresToDisable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
            // 注意：生产环境建议关闭 INDENT_OUTPUT，否则 JSON 会带换行和空格，增加传输体积
            // builder.featuresToDisable(SerializationFeature.INDENT_OUTPUT);

            // 4. 注册 Java 8 时间模块
            builder.modules(new JavaTimeModule());

            // 5. 【重要】针对 Java 8 时间类型 (LocalDateTime 等) 单独设置格式
            // 如果希望 LocalDateTime 也变成 "yyyy-MM-dd HH:mm:ss"
            builder.simpleDateFormat("yyyy-MM-dd HH:mm:ss");
        };
    }
}