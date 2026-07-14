package com.example.epp.modules.auxiliary.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;

@Data
public class PublishDTO {
    private String title;

    @NotBlank(message = "请选择分类")
    private Long categoryId;

    private String reflection;
}

