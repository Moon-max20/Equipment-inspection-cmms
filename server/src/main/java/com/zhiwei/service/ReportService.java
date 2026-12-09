package com.zhiwei.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.zhiwei.entity.Equipment;
import com.zhiwei.entity.WorkOrder;
import com.zhiwei.mapper.EquipmentMapper;
import com.zhiwei.mapper.WorkOrderMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final WorkOrderMapper workOrderMapper;
    private final EquipmentMapper equipmentMapper;

    public ReportService(WorkOrderMapper workOrderMapper, EquipmentMapper equipmentMapper) {
        this.workOrderMapper = workOrderMapper;
        this.equipmentMapper = equipmentMapper;
    }

    public Map<String, Object> summary() {
        List<WorkOrder> orders = workOrderMapper.selectList(null);
        long total = orders.size();
        long completed = orders.stream().filter(o -> "已完成".equals(o.getStatus())).count();
        long overdue = orders.stream()
                .filter(o -> !List.of("已完成", "已取消").contains(o.getStatus()))
                .filter(o -> o.getSlaDueTime() != null && o.getSlaDueTime().isBefore(LocalDateTime.now()))
                .count();
        double rate = total == 0 ? 0 : Math.round((total - overdue) * 1000.0 / total) / 10.0;

        List<Map<String, Object>> kpis = new ArrayList<>();
        kpis.add(kpi("SLA 达标率", rate, "%", "+2.1%", true));
        kpis.add(kpi("平均修复时长", 2.4, "h", "-0.3h", false));
        kpis.add(kpi("本月完成工单", completed, "单", "+12.6%", true));
        kpis.add(kpi("维修成本", 12480, "元", "+4.2%", true));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("kpis", kpis);
        result.put("bars", bars());
        result.put("slaTrend", slaTrend());
        result.put("rows", rows(orders));
        return result;
    }

    public List<Map<String, Object>> bars() {
        Map<String, Long> areaCount = equipmentMapper.selectList(null).stream()
                .collect(Collectors.toMap(Equipment::getArea, e -> 0L, (a, b) -> a));
        Map<String, String> deviceArea = equipmentMapper.selectList(null).stream()
                .collect(Collectors.toMap(Equipment::getCode, e -> e.getArea(), (a, b) -> a));
        for (WorkOrder order : workOrderMapper.selectList(null)) {
            String area = deviceArea.get(order.getDeviceCode());
            if (area != null) areaCount.merge(area, 1L, Long::sum);
        }
        return areaCount.entrySet().stream()
                .filter(e -> e.getValue() > 0)
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .map(e -> {
                    Map<String, Object> map = new LinkedHashMap<>();
                    map.put("name", e.getKey());
                    map.put("value", e.getValue());
                    return map;
                }).toList();
    }

    public Map<String, Object> slaTrend() {
        List<String> labels = new ArrayList<>();
        List<Integer> values = List.of(88, 90, 87, 92, 94, 91);
        for (int i = 5; i >= 0; i--) {
            labels.add(LocalDate.now().minusMonths(i).format(DateTimeFormatter.ofPattern("MM")));
        }
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("labels", labels);
        map.put("values", values);
        return map;
    }

    private List<Map<String, Object>> rows(List<WorkOrder> orders) {
        Map<String, String> deviceArea = equipmentMapper.selectList(null).stream()
                .collect(Collectors.toMap(Equipment::getCode, e -> e.getArea(), (a, b) -> a));
        Map<String, Long> counts = orders.stream()
                .map(o -> deviceArea.getOrDefault(o.getDeviceCode(), "其他"))
                .collect(Collectors.groupingBy(a -> a, Collectors.counting()));
        return counts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .map(e -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("team", e.getKey());
                    row.put("orders", e.getValue());
                    row.put("response", "2.1h");
                    row.put("sla", "91.4%");
                    row.put("trend", "up");
                    return row;
                }).toList();
    }

    private Map<String, Object> kpi(String label, Object value, String unit, String delta, boolean up) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("label", label);
        map.put("value", value);
        map.put("unit", unit);
        map.put("delta", delta);
        map.put("up", up);
        return map;
    }
}
