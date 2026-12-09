package com.zhiwei.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateWorkOrderRequest(
        @NotBlank(message = "工单标题不能为空") String title,
        String deviceCode,
        String priority,
        Integer slaMinutes
) {
}
