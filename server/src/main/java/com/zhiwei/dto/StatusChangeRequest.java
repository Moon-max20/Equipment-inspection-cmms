package com.zhiwei.dto;

import jakarta.validation.constraints.NotBlank;

public record StatusChangeRequest(
        @NotBlank(message = "目标状态不能为空") String toStatus,
        String owner
) {
}
