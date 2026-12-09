package com.zhiwei.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.zhiwei.common.BusinessException;
import com.zhiwei.common.Result;
import com.zhiwei.dto.StockChangeRequest;
import com.zhiwei.entity.SparePart;
import com.zhiwei.mapper.SparePartMapper;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final SparePartMapper partMapper;

    public InventoryController(SparePartMapper partMapper) {
        this.partMapper = partMapper;
    }

    @GetMapping
    public Result<List<SparePart>> list() {
        return Result.ok(partMapper.selectList(new QueryWrapper<SparePart>().orderByAsc("code")));
    }

    @PatchMapping("/{id}/stock")
    public Result<SparePart> changeStock(@PathVariable Long id, @Valid @RequestBody StockChangeRequest request) {
        SparePart part = partMapper.selectById(id);
        if (part == null) throw new BusinessException("备件不存在");
        int next = part.getStock() + request.delta();
        if (next < 0) throw new BusinessException("库存不足");
        part.setStock(next);
        part.setStatus(next < part.getSafetyStock() ? "低库存" : "正常");
        partMapper.updateById(part);
        return Result.ok(part);
    }
}
