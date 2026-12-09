package com.zhiwei.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.zhiwei.common.BusinessException;
import com.zhiwei.common.Result;
import com.zhiwei.entity.Equipment;
import com.zhiwei.mapper.EquipmentMapper;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/equipment")
public class EquipmentController {

    private final EquipmentMapper equipmentMapper;

    public EquipmentController(EquipmentMapper equipmentMapper) {
        this.equipmentMapper = equipmentMapper;
    }

    @GetMapping
    public Result<List<Equipment>> list(@RequestParam(required = false) String keyword,
                                        @RequestParam(required = false) String category,
                                        @RequestParam(required = false) String status) {
        QueryWrapper<Equipment> query = new QueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            query.and(w -> w.like("name", keyword).or().like("code", keyword));
        }
        if (StringUtils.hasText(category)) query.eq("category", category);
        if (StringUtils.hasText(status)) query.eq("status", status);
        query.orderByAsc("code");
        return Result.ok(equipmentMapper.selectList(query));
    }

    @GetMapping("/{id}")
    public Result<Equipment> detail(@PathVariable Long id) {
        Equipment equipment = equipmentMapper.selectById(id);
        if (equipment == null) throw new BusinessException("设备不存在");
        return Result.ok(equipment);
    }

    @PostMapping
    public Result<Equipment> create(@RequestBody Equipment equipment) {
        if (!StringUtils.hasText(equipment.getCode()) || !StringUtils.hasText(equipment.getName())) {
            throw new BusinessException("设备编号和名称不能为空");
        }
        if (equipment.getHealthScore() == null) equipment.setHealthScore(100);
        if (!StringUtils.hasText(equipment.getStatus())) equipment.setStatus("运行中");
        if (equipment.getLastInspectionTime() == null) equipment.setLastInspectionTime(LocalDateTime.now());
        equipmentMapper.insert(equipment);
        return Result.ok(equipment);
    }

    @PutMapping("/{id}")
    public Result<Equipment> update(@PathVariable Long id, @RequestBody Equipment body) {
        Equipment existing = equipmentMapper.selectById(id);
        if (existing == null) throw new BusinessException("设备不存在");
        body.setId(id);
        equipmentMapper.updateById(body);
        return Result.ok(equipmentMapper.selectById(id));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        equipmentMapper.deleteById(id);
        return Result.ok();
    }
}
