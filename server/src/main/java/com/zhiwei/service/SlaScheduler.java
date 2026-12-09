package com.zhiwei.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.zhiwei.entity.WorkOrder;
import com.zhiwei.entity.WorkOrderTrace;
import com.zhiwei.mapper.WorkOrderMapper;
import com.zhiwei.mapper.WorkOrderTraceMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * SLA 超时扫描任务：每分钟检查一次未关闭工单，超时后自动升级优先级。
 */
@Component
@Slf4j
public class SlaScheduler {

    /** 仍然占用 SLA 时限的工单状态 */
    private static final List<String> OPEN_STATUS = List.of("待分配", "待接单", "处理中", "待验收");

    /** 优先级升级规则：低 → 中 → 高 → 紧急 */
    private static final Map<String, String> NEXT_PRIORITY = Map.of(
            "低", "中",
            "中", "高",
            "高", "紧急",
            "紧急", "紧急"
    );

    private final WorkOrderMapper workOrderMapper;
    private final WorkOrderTraceMapper traceMapper;
    private final NotificationService notificationService;
    private final SseService sseService;

    public SlaScheduler(WorkOrderMapper workOrderMapper,
                        WorkOrderTraceMapper traceMapper,
                        NotificationService notificationService,
                        SseService sseService) {
        this.workOrderMapper = workOrderMapper;
        this.traceMapper = traceMapper;
        this.notificationService = notificationService;
        this.sseService = sseService;
    }

    /**
     * 扫描超时工单：
     * 1. 优先级自动升一级；
     * 2. 用 sla_escalated 做条件更新，保证同一张工单只升级一次；
     * 3. 写入流转轨迹（from = to，前端识别为系统升级）；
     * 4. 生成通知并通过 SSE 实时推送。
     */
    @Scheduled(fixedDelay = 60_000, initialDelay = 15_000)
    public void scanOverdueOrders() {
        LocalDateTime now = LocalDateTime.now();
        List<WorkOrder> overdue = workOrderMapper.selectList(new QueryWrapper<WorkOrder>()
                .isNotNull("sla_due_time")
                .lt("sla_due_time", now)
                .in("status", OPEN_STATUS)
                .eq("sla_escalated", 0));
        if (overdue.isEmpty()) {
            return;
        }
        log.info("SLA 扫描发现 {} 张超时工单", overdue.size());
        for (WorkOrder order : overdue) {
            escalate(order, now);
        }
    }

    private void escalate(WorkOrder order, LocalDateTime now) {
        String fromPriority = order.getPriority();
        String toPriority = NEXT_PRIORITY.getOrDefault(fromPriority, fromPriority);

        // 条件更新：只有 sla_escalated = 0 才生效，天然防止重复升级
        int rows = workOrderMapper.escalateSla(order.getId(), toPriority);
        if (rows == 0) {
            return;
        }

        WorkOrderTrace trace = new WorkOrderTrace();
        trace.setOrderId(order.getId());
        trace.setFromStatus(order.getStatus());
        trace.setToStatus(order.getStatus());
        trace.setOperator("系统");
        trace.setCreatedAt(now);
        traceMapper.insert(trace);

        long overdueMinutes = Duration.between(order.getSlaDueTime(), now).toMinutes();
        String content = String.format("工单 %s「%s」已超时 %d 分钟，优先级由「%s」升级为「%s」",
                order.getCode(), order.getTitle(), Math.max(overdueMinutes, 1), fromPriority, toPriority);
        notificationService.push(null, "SLA 超时升级", content, "SLA", order.getId());

        Map<String, Object> event = new LinkedHashMap<>();
        event.put("id", order.getId());
        event.put("code", order.getCode());
        event.put("fromStatus", order.getStatus());
        event.put("toStatus", order.getStatus());
        event.put("operator", "系统");
        event.put("escalated", true);
        sseService.broadcast("work-order-update", event);

        log.info("SLA 升级完成: code={}, priority {} -> {}", order.getCode(), fromPriority, toPriority);
    }
}
