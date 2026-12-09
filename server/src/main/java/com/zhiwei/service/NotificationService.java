package com.zhiwei.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.zhiwei.common.BusinessException;
import com.zhiwei.entity.Notification;
import com.zhiwei.mapper.NotificationMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 通知中心服务：落库 + SSE 实时推送
 */
@Service
@Slf4j
public class NotificationService {

    /** 演示环境默认接收人（与 notification 表默认值保持一致） */
    public static final String DEFAULT_RECIPIENT = "admin";

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final NotificationMapper notificationMapper;
    private final SseService sseService;

    public NotificationService(NotificationMapper notificationMapper, SseService sseService) {
        this.notificationMapper = notificationMapper;
        this.sseService = sseService;
    }

    /**
     * 新增通知并实时推送给前端
     *
     * @param recipient 接收人用户名，为空时发给默认管理员
     * @param type      通知类型：WORK_ORDER / SLA / SYSTEM
     * @param orderId   关联工单 ID，可为空
     */
    public Notification push(String recipient, String title, String content, String type, Long orderId) {
        Notification notification = new Notification();
        notification.setRecipient(normalize(recipient));
        notification.setTitle(title);
        notification.setContent(content);
        notification.setType(type);
        notification.setReadFlag(0);
        notification.setCreatedAt(LocalDateTime.now());
        notificationMapper.insert(notification);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("id", notification.getId());
        payload.put("title", title);
        payload.put("content", content);
        payload.put("type", type);
        payload.put("orderId", orderId);
        payload.put("readFlag", 0);
        payload.put("createdAt", notification.getCreatedAt().format(TIME_FORMAT));
        sseService.broadcast("notification", payload);

        log.info("推送通知: recipient={}, type={}, title={}", notification.getRecipient(), type, title);
        return notification;
    }

    /** 查询最近通知 */
    public List<Notification> list(String recipient, int limit) {
        int size = Math.min(Math.max(limit, 1), 100);
        return notificationMapper.selectList(new QueryWrapper<Notification>()
                .eq("recipient", normalize(recipient))
                .orderByDesc("created_at")
                .last("LIMIT " + size));
    }

    /** 未读数量 */
    public long unreadCount(String recipient) {
        return notificationMapper.selectCount(new QueryWrapper<Notification>()
                .eq("recipient", normalize(recipient))
                .eq("read_flag", 0));
    }

    /** 单条标记已读 */
    public void markRead(Long id, String recipient) {
        Notification notification = notificationMapper.selectById(id);
        if (notification == null) {
            throw new BusinessException("通知不存在");
        }
        if (!normalize(recipient).equals(notification.getRecipient())) {
            throw new BusinessException("无权操作该通知");
        }
        if (notification.getReadFlag() != null && notification.getReadFlag() == 0) {
            notification.setReadFlag(1);
            notificationMapper.updateById(notification);
        }
    }

    /** 全部标记已读 */
    public void markAllRead(String recipient) {
        notificationMapper.update(null, new UpdateWrapper<Notification>()
                .eq("recipient", normalize(recipient))
                .eq("read_flag", 0)
                .set("read_flag", 1));
    }

    private String normalize(String recipient) {
        return StringUtils.hasText(recipient) ? recipient : DEFAULT_RECIPIENT;
    }
}
