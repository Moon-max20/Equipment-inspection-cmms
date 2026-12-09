package com.zhiwei.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.zhiwei.common.BusinessException;
import com.zhiwei.common.Result;
import com.zhiwei.entity.InspectionPlan;
import com.zhiwei.entity.InspectionTask;
import com.zhiwei.mapper.InspectionPlanMapper;
import com.zhiwei.mapper.InspectionTaskMapper;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inspections")
public class InspectionController {

    private final InspectionPlanMapper planMapper;
    private final InspectionTaskMapper taskMapper;

    public InspectionController(InspectionPlanMapper planMapper, InspectionTaskMapper taskMapper) {
        this.planMapper = planMapper;
        this.taskMapper = taskMapper;
    }

    @GetMapping("/plans")
    public Result<List<InspectionPlan>> plans() {
        return Result.ok(planMapper.selectList(new QueryWrapper<InspectionPlan>().orderByAsc("id")));
    }

    @GetMapping("/tasks")
    public Result<List<InspectionTask>> tasks() {
        return Result.ok(taskMapper.selectList(new QueryWrapper<InspectionTask>().orderByAsc("id")));
    }

    @PatchMapping("/tasks/{id}/status")
    public Result<InspectionTask> changeTaskStatus(@PathVariable Long id,
                                                   @RequestParam String status) {
        InspectionTask task = taskMapper.selectById(id);
        if (task == null) throw new BusinessException("巡检任务不存在");
        task.setStatus(status);
        taskMapper.updateById(task);
        return Result.ok(task);
    }
}
