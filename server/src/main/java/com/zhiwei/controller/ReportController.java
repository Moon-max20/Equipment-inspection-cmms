package com.zhiwei.controller;

import com.zhiwei.common.Result;
import com.zhiwei.service.ReportService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/summary")
    public Result<Map<String, Object>> summary() {
        return Result.ok(reportService.summary());
    }

    @GetMapping("/bars")
    public Result<List<Map<String, Object>>> bars() {
        return Result.ok(reportService.bars());
    }

    @GetMapping("/sla-trend")
    public Result<Map<String, Object>> slaTrend() {
        return Result.ok(reportService.slaTrend());
    }
}
