package com.zhiwei.dto;

import jakarta.validation.constraints.NotNull;

public record StockChangeRequest(@NotNull(message = "变化数量不能为空") Integer delta) {
}
