package com.zhiwei.controller;

import com.zhiwei.common.Result;
import com.zhiwei.entity.Notification;
import com.zhiwei.security.LoginUser;
import com.zhiwei.security.UserContext;
import com.zhiwei.service.NotificationService;
import com.zhiwei.service.SseService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

/**
 * 通知中心：列表、未读数、已读操作，以及 SSE 实时订阅
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final SseService sseService;
    private final NotificationService notificationService;

    public NotificationController(SseService sseService, NotificationService notificationService) {
        this.sseService = sseService;
        this.notificationService = notificationService;
    }

    /** SSE 长连接：前端用 EventSource 订阅，token 通过查询参数传递 */
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream() {
        return sseService.subscribe();
    }

    /** 最近通知列表 */
    @GetMapping
    public Result<List<Notification>> list(@RequestParam(defaultValue = "20") int limit) {
        return Result.ok(notificationService.list(currentUsername(), limit));
    }

    /** 未读数量 */
    @GetMapping("/unread-count")
    public Result<Long> unreadCount() {
        return Result.ok(notificationService.unreadCount(currentUsername()));
    }

    /** 单条标记已读 */
    @PatchMapping("/{id}/read")
    public Result<Void> markRead(@PathVariable Long id) {
        notificationService.markRead(id, currentUsername());
        return Result.ok();
    }

    /** 全部标记已读 */
    @PatchMapping("/read-all")
    public Result<Void> markAllRead() {
        notificationService.markAllRead(currentUsername());
        return Result.ok();
    }

    private String currentUsername() {
        LoginUser user = UserContext.get();
        return user == null ? NotificationService.DEFAULT_RECIPIENT : user.username();
    }
}
