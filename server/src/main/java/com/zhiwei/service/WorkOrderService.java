package com.zhiwei.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.zhiwei.common.BusinessException;
import com.zhiwei.dto.CreateWorkOrderRequest;
import com.zhiwei.dto.StatusChangeRequest;
import com.zhiwei.entity.WorkOrder;
import com.zhiwei.entity.WorkOrderTrace;
import com.zhiwei.mapper.WorkOrderMapper;
import com.zhiwei.mapper.WorkOrderTraceMapper;
import com.zhiwei.security.UserContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@Slf4j
public class WorkOrderService {

    private static final Map<String, String> STATUS_KEY = Map.of(
            "待分配", "pending",
            "待接单", "accepted",
            "处理中", "processing",
            "待验收", "review",
            "驳回", "rejected",
            "已完成", "done",
            "已取消", "cancelled"
    );

    private static final Map<String, String> STATUS_COLOR = Map.of(
            "待分配", "#C9A87F",
            "待接单", "#B08A5E",
            "处理中", "#8A6A4F",
            "待验收", "#7A5738",
            "驳回", "#A34B45",
            "已完成", "#4F3A26",
            "已取消", "#A9A294"
    );

    private static final Map<String, Set<String>> ALLOWED = Map.of(
            "待分配", Set.of("待接单", "已取消"),
            "待接单", Set.of("处理中", "已取消"),
            "处理中", Set.of("待验收", "已取消"),
            "待验收", Set.of("已完成", "驳回", "已取消"),
            "驳回", Set.of("处理中", "已取消")
    );

    private final WorkOrderMapper workOrderMapper;
    private final WorkOrderTraceMapper traceMapper;
    private final SseService sseService;
    private final NotificationService notificationService;

    public WorkOrderService(WorkOrderMapper workOrderMapper,
                            WorkOrderTraceMapper traceMapper,
                            SseService sseService,
                            NotificationService notificationService) {
        this.workOrderMapper = workOrderMapper;
        this.traceMapper = traceMapper;
        this.sseService = sseService;
        this.notificationService = notificationService;
    }

    public List<WorkOrder> list(String keyword, String priority, String status) {
        QueryWrapper<WorkOrder> query = new QueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            query.and(w -> w.like("title", keyword).or().like("code", keyword));
        }
        if (StringUtils.hasText(priority)) {
            query.eq("priority", priority);
        }
        if (StringUtils.hasText(status)) {
            query.eq("status", status);
        }
        query.orderByDesc("created_at");
        return workOrderMapper.selectList(query);
    }

    public List<Map<String, Object>> board() {
        List<WorkOrder> all = workOrderMapper.selectList(new QueryWrapper<WorkOrder>().orderByDesc("created_at"));
        List<Map<String, Object>> columns = new ArrayList<>();
        for (Map.Entry<String, String> entry : STATUS_KEY.entrySet()) {
            String status = entry.getKey();
            List<WorkOrder> orders = all.stream().filter(o -> status.equals(o.getStatus())).toList();
            Map<String, Object> column = new LinkedHashMap<>();
            column.put("key", entry.getValue());
            column.put("name", status);
            column.put("color", STATUS_COLOR.get(status));
            column.put("count", orders.size());
            column.put("orders", orders);
            columns.add(column);
        }
        // 保持前端看板顺序
        List<String> order = List.of("待分配", "待接单", "处理中", "待验收", "驳回", "已完成", "已取消");
        columns.sort((a, b) -> Integer.compare(order.indexOf(a.get("name")), order.indexOf(b.get("name"))));
        return columns;
    }

    @Transactional
    public WorkOrder create(CreateWorkOrderRequest request) {
        long count = workOrderMapper.selectCount(null);
        WorkOrder order = new WorkOrder();
        order.setCode("WO-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-" + String.format("%03d", count + 1));
        order.setTitle(request.title());
        order.setDeviceCode(request.deviceCode());
        order.setPriority(StringUtils.hasText(request.priority()) ? request.priority() : "中");
        order.setStatus("待分配");
        order.setOwner("待分配");
        order.setSlaMinutes(request.slaMinutes() == null ? 240 : request.slaMinutes());
        order.setSlaDueTime(LocalDateTime.now().plusMinutes(order.getSlaMinutes()));
        order.setCreatedAt(LocalDateTime.now());
        order.setVersion(0);
        order.setSlaEscalated(0);
        workOrderMapper.insert(order);
        log.info("创建工单: code={}, title={}, priority={}", order.getCode(), order.getTitle(), order.getPriority());
        notificationService.push(null, "新建工单",
                String.format("工单 %s「%s」已创建，等待分配", order.getCode(), order.getTitle()),
                "WORK_ORDER", order.getId());
        return order;
    }

    @Transactional
    public WorkOrder changeStatus(Long id, StatusChangeRequest request) {
        WorkOrder order = workOrderMapper.selectById(id);
        if (order == null) throw new BusinessException("工单不存在");

        String from = order.getStatus();
        String to = request.toStatus();
        Set<String> allowed = ALLOWED.getOrDefault(from, Set.of());
        if (!allowed.contains(to)) {
            log.warn("非法工单流转: id={}, {} -> {}", id, from, to);
            throw new BusinessException("不允许从「" + from + "」流转到「" + to + "」");
        }

        String owner = StringUtils.hasText(request.owner()) ? request.owner() : order.getOwner();
        if (("处理中".equals(to) || "待接单".equals(to)) && (!StringUtils.hasText(owner) || "待分配".equals(owner))) {
            owner = UserContext.name();
        }

        int rows = workOrderMapper.casStatus(id, from, to, owner);
        if (rows == 0) {
            log.warn("工单状态已被并发修改: id={}, from={}, to={}", id, from, to);
            throw new BusinessException("工单状态已被其他人修改，请刷新后重试");
        }

        WorkOrderTrace trace = new WorkOrderTrace();
        trace.setOrderId(id);
        trace.setFromStatus(from);
        trace.setToStatus(to);
        trace.setOperator(UserContext.name());
        trace.setCreatedAt(LocalDateTime.now());
        traceMapper.insert(trace);

        WorkOrder updated = workOrderMapper.selectById(id);
        log.info("工单状态流转: code={}, {} -> {}, operator={}", updated.getCode(), from, to, UserContext.name());
        Map<String, Object> event = new LinkedHashMap<>();
        event.put("id", id);
        event.put("code", updated.getCode());
        event.put("fromStatus", from);
        event.put("toStatus", to);
        event.put("operator", UserContext.name());
        sseService.broadcast("work-order-update", event);

        notificationService.push(null, "工单状态变更",
                String.format("工单 %s「%s」由「%s」流转为「%s」，操作人：%s",
                        updated.getCode(), updated.getTitle(), from, to, UserContext.name()),
                "WORK_ORDER", id);
        return updated;
    }

    public List<WorkOrderTrace> traces(Long orderId) {
        return traceMapper.selectList(new QueryWrapper<WorkOrderTrace>()
                .eq("order_id", orderId).orderByAsc("created_at"));
    }
}
