package com.example.epp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/**
 * RestTemplate 配置类
 */
@Configuration
public class RestTemplateConfig {

    @Bean
    public RestTemplate restTemplate() {
        // 创建请求工厂
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();

        // 设置连接超时时间（毫秒）
        factory.setConnectTimeout(30000);

        // 设置读取超时时间（毫秒）
        factory.setReadTimeout(60000);

        // 创建 RestTemplate
        return new RestTemplate(factory);
    }
}

