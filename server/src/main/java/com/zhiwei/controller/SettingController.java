package com.zhiwei.controller;

import com.zhiwei.common.Result;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/settings")
public class SettingController {

    private Map<String, Object> org = new LinkedHashMap<>(Map.of(
            "name", "智维云 · 设备运维中心",
            "code", "ZW-OM-001",
            "manager", "李星宇",
            "region", "甘肃 · 兰州"
    ));

    @GetMapping("/org")
    public Result<Map<String, Object>> org() {
        return Result.ok(org);
    }

    @PutMapping("/org")
    public Result<Map<String, Object>> updateOrg(@RequestBody Map<String, Object> body) {
        org.putAll(body);
        return Result.ok(org);
    }

    @GetMapping("/roles")
    public Result<List<Map<String, Object>>> roles() {
        return Result.ok(List.of(
                Map.of("name", "系统管理员", "code", "ADMIN", "members", 2, "desc", "全部权限"),
                Map.of("name", "运维主管", "code", "MANAGER", "members", 5, "desc", "工单、巡检、报表"),
                Map.of("name", "维修工程师", "code", "ENGINEER", "members", 18, "desc", "工单处理、巡检执行"),
                Map.of("name", "巡检员", "code", "INSPECTOR", "members", 24, "desc", "巡检任务、异常上报")
        ));
    }
}
