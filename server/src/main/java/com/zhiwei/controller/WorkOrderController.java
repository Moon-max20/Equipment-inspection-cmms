package com.zhiwei.controller;

import com.zhiwei.common.Result;
import com.zhiwei.dto.CreateWorkOrderRequest;
import com.zhiwei.dto.StatusChangeRequest;
import com.zhiwei.entity.WorkOrder;
import com.zhiwei.entity.WorkOrderTrace;
import com.zhiwei.service.WorkOrderService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/work-orders")
public class WorkOrderController {

    private final WorkOrderService workOrderService;

    public WorkOrderController(WorkOrderService workOrderService) {
        this.workOrderService = workOrderService;
    }

    @GetMapping
    public Result<List<WorkOrder>> list(@RequestParam(required = false) String keyword,
                                        @RequestParam(required = false) String priority,
                                        @RequestParam(required = false) String status) {
        return Result.ok(workOrderService.list(keyword, priority, status));
    }

    @GetMapping("/board")
    public Result<List<Map<String, Object>>> board() {
        return Result.ok(workOrderService.board());
    }

    @PostMapping
    public Result<WorkOrder> create(@Valid @RequestBody CreateWorkOrderRequest request) {
        return Result.ok(workOrderService.create(request));
    }

    @PatchMapping("/{id}/status")
    public Result<WorkOrder> changeStatus(@PathVariable Long id,
                                          @Valid @RequestBody StatusChangeRequest request) {
        return Result.ok(workOrderService.changeStatus(id, request));
    }

    @GetMapping("/{id}/traces")
    public Result<List<WorkOrderTrace>> traces(@PathVariable Long id) {
        return Result.ok(workOrderService.traces(id));
    }
}
