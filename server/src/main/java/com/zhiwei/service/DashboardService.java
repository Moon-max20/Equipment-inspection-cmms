package com.zhiwei.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhiwei.entity.Equipment;
import com.zhiwei.entity.InspectionPlan;
import com.zhiwei.entity.SparePart;
import com.zhiwei.entity.WorkOrder;
import com.zhiwei.mapper.EquipmentMapper;
import com.zhiwei.mapper.InspectionPlanMapper;
import com.zhiwei.mapper.SparePartMapper;
import com.zhiwei.mapper.WorkOrderMapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class DashboardService {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("MM-dd");

    private final EquipmentMapper equipmentMapper;
    private final WorkOrderMapper workOrderMapper;
    private final InspectionPlanMapper planMapper;
    private final SparePartMapper partMapper;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private volatile boolean redisAvailable = true;

    public DashboardService(EquipmentMapper equipmentMapper, WorkOrderMapper workOrderMapper,
                            InspectionPlanMapper planMapper, SparePartMapper partMapper,
                            StringRedisTemplate redisTemplate, ObjectMapper objectMapper) {
        this.equipmentMapper = equipmentMapper;
        this.workOrderMapper = workOrderMapper;
        this.planMapper = planMapper;
        this.partMapper = partMapper;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public Map<String, Object> summary() {
        String cacheKey = "zhiwei:dashboard:summary";
        if (redisAvailable) {
            try {
                String cached = redisTemplate.opsForValue().get(cacheKey);
                if (cached != null && !cached.isBlank()) {
                    log.debug("看板缓存命中");
                    return objectMapper.readValue(cached, new TypeReference<>() {});
                }
            } catch (Exception e) {
                log.warn("Redis 不可用，看板降级为查库: {}", e.getMessage());
                redisAvailable = false;
            }
        }

        Map<String, Object> result = compute();
        if (redisAvailable) {
            try {
                redisTemplate.opsForValue().set(cacheKey, objectMapper.writeValueAsString(result),
                        30, TimeUnit.SECONDS);
            } catch (Exception e) {
                log.warn("看板缓存写入失败: {}", e.getMessage());
                redisAvailable = false;
            }
        }
        return result;
    }

    private Map<String, Object> compute() {
        List<Equipment> equipment = equipmentMapper.selectList(null);
        List<WorkOrder> orders = workOrderMapper.selectList(null);
        List<InspectionPlan> plans = planMapper.selectList(null);
        List<SparePart> parts = partMapper.selectList(null);

        long pending = orders.stream()
                .filter(o -> List.of("待分配", "待接单", "处理中", "待验收", "驳回").contains(o.getStatus()))
                .count();
        long overdue = orders.stream()
                .filter(o -> List.of("待分配", "待接单", "处理中", "待验收", "驳回").contains(o.getStatus()))
                .filter(o -> o.getSlaDueTime() != null && o.getSlaDueTime().isBefore(LocalDateTime.now()))
                .count();

        int totalTasks = plans.stream().mapToInt(p -> p.getTaskCount() == null ? 0 : p.getTaskCount()).sum();
        int doneTasks = plans.stream().mapToInt(p -> p.getDoneCount() == null ? 0 : p.getDoneCount()).sum();
        double inspectionRate = totalTasks == 0 ? 0 : Math.round(doneTasks * 1000.0 / totalTasks) / 10.0;

        List<Map<String, Object>> kpis = new ArrayList<>();
        kpis.add(kpi("devices", "设备总数", equipment.size(), "台", "运行中 " + equipment.stream()
                .filter(e -> "运行中".equals(e.getStatus())).count(), "本月", "blue", "boxes"));
        kpis.add(kpi("orders", "待处理工单", pending, "单", "-8", "较昨日", "amber", "wrench"));
        Map<String, Object> rate = kpi("inspection", "巡检完成率", inspectionRate, "%", "+1.8%", "本周", "green", "clipboard");
        rate.put("progress", inspectionRate);
        kpis.add(rate);
        kpis.add(kpi("sla", "SLA 超时", overdue, "单", "需关注", "即将超时", "red", "alarm"));

        Map<String, Object> trend = new LinkedHashMap<>();
        List<String> labels = new ArrayList<>();
        List<Integer> created = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate day = LocalDate.now().minusDays(i);
            labels.add(day.format(DAY));
            created.add((int) orders.stream()
                    .filter(o -> o.getCreatedAt() != null && o.getCreatedAt().toLocalDate().equals(day))
                    .count());
        }
        trend.put("labels", labels);
        trend.put("created", created);

        List<Map<String, Object>> distribution = new ArrayList<>();
        distribution.add(distribution("待处理", countStatus(orders, "待分配", "待接单", "待验收", "驳回"), "#C9A87F"));
        distribution.add(distribution("处理中", countStatus(orders, "处理中"), "#A67C52"));
        distribution.add(distribution("已完成", countStatus(orders, "已完成"), "#7A5738"));
        distribution.add(distribution("已取消", countStatus(orders, "已取消"), "#4F3A26"));

        List<Map<String, Object>> health = equipment.stream()
                .sorted(Comparator.comparingInt(e -> e.getHealthScore() == null ? 100 : e.getHealthScore()))
                .limit(5)
                .map(this::healthMap)
                .toList();

        List<Map<String, Object>> alerts = buildAlerts(equipment, parts, orders);
        List<Map<String, Object>> recent = orders.stream()
                .sorted(Comparator.comparing(WorkOrder::getCreatedAt).reversed())
                .limit(5)
                .map(this::orderMap)
                .toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("kpis", kpis);
        result.put("trend", trend);
        result.put("statusDistribution", distribution);
        result.put("healthDevices", health);
        result.put("alerts", alerts);
        result.put("recentOrders", recent);
        return result;
    }

    private Map<String, Object> kpi(String key, String label, Object value, String unit,
                                    String delta, String deltaText, String tone, String icon) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("key", key);
        map.put("label", label);
        map.put("value", value);
        map.put("unit", unit);
        map.put("delta", delta);
        map.put("deltaText", deltaText);
        map.put("tone", tone);
        map.put("icon", icon);
        return map;
    }

    private long countStatus(List<WorkOrder> orders, String... statuses) {
        List<String> list = List.of(statuses);
        return orders.stream().filter(o -> list.contains(o.getStatus())).count();
    }

    private Map<String, Object> distribution(String name, long value, String color) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("name", name);
        map.put("value", value);
        map.put("color", color);
        return map;
    }

    private Map<String, Object> healthMap(Equipment e) {
        int score = e.getHealthScore() == null ? 100 : e.getHealthScore();
        String tone = score >= 90 ? "green" : score >= 75 ? "green" : score >= 65 ? "amber" : "red";
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", e.getCode());
        map.put("name", e.getName());
        map.put("area", e.getArea());
        map.put("score", score);
        map.put("status", e.getStatus());
        map.put("tone", tone);
        return map;
    }

    private List<Map<String, Object>> buildAlerts(List<Equipment> equipment, List<SparePart> parts, List<WorkOrder> orders) {
        List<Map<String, Object>> alerts = new ArrayList<>();
        equipment.stream().filter(e -> "异常".equals(e.getStatus())).findFirst().ifPresent(e -> alerts.add(alert(
                "critical", e.getName() + " 运行异常", "8 分钟前", e.getCode() + " · " + e.getArea())));
        orders.stream()
                .filter(o -> List.of("待分配", "待接单", "处理中", "待验收", "驳回").contains(o.getStatus()))
                .filter(o -> o.getSlaDueTime() != null && o.getSlaDueTime().isAfter(LocalDateTime.now()) && o.getSlaDueTime().isBefore(LocalDateTime.now().plusHours(1)))
                .findFirst()
                .ifPresent(o -> alerts.add(alert("warning", o.getTitle() + " 即将超时", "1 小时内",
                        "工单中心 · " + o.getCode())));
        parts.stream().filter(p -> p.getStock() != null && p.getSafetyStock() != null && p.getStock() < p.getSafetyStock())
                .findFirst()
                .ifPresent(p -> alerts.add(alert("info", "备件「" + p.getName() + "」低于安全库存", "2 小时前",
                        "备件库存 · " + p.getCode())));
        orders.stream()
                .filter(o -> List.of("待分配", "待接单", "处理中", "待验收", "驳回").contains(o.getStatus()))
                .filter(o -> o.getSlaDueTime() != null && o.getSlaDueTime().isBefore(LocalDateTime.now()))
                .findFirst()
                .ifPresent(o -> alerts.add(alert("critical", "工单「" + o.getTitle() + "」已超时", "已超时",
                        "工单中心 · " + o.getCode())));
        return alerts.stream().limit(4).toList();
    }

    private Map<String, Object> alert(String level, String title, String time, String meta) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("level", level);
        map.put("title", title);
        map.put("time", time);
        map.put("meta", meta);
        return map;
    }

    private Map<String, Object> orderMap(WorkOrder order) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", order.getCode());
        map.put("title", order.getTitle());
        map.put("device", order.getDeviceCode());
        map.put("priority", order.getPriority());
        map.put("status", order.getStatus());
        map.put("owner", order.getOwner());
        map.put("time", order.getCreatedAt() == null ? "" : order.getCreatedAt().format(DateTimeFormatter.ofPattern("HH:mm")));
        map.put("sla", slaText(order));
        return map;
    }

    private String slaText(WorkOrder order) {
        if (order.getSlaDueTime() == null) return "—";
        LocalDateTime now = LocalDateTime.now();
        if (order.getSlaDueTime().isBefore(now)) return "已超时";
        Duration duration = Duration.between(now, order.getSlaDueTime());
        return "剩余 " + duration.toHours() + "h " + (duration.toMinutes() % 60) + "m";
    }
}
