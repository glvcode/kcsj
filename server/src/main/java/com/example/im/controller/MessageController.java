package com.example.im.controller;

import com.example.im.dto.ApiResponse;
import com.example.im.dto.WsMessage;
import com.example.im.service.MessageService;
import com.example.im.service.OnlineUserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService messageService;
    private final OnlineUserService onlineUserService;
    private final ObjectMapper objectMapper;

    @Autowired
    public MessageController(MessageService messageService,
                             OnlineUserService onlineUserService,
                             ObjectMapper objectMapper) {
        this.messageService = messageService;
        this.onlineUserService = onlineUserService;
        this.objectMapper = objectMapper;
    }

    @PostMapping("/mark-read")
    public ApiResponse<String> markRead(@RequestParam String currentUser, @RequestParam String friendUsername) {
        int updated = messageService.markPrivateRead(currentUser, friendUsername);
        if (updated > 0 && onlineUserService.isOnline(friendUsername)) {
            WsMessage notice = new WsMessage();
            notice.setType("READ_NOTICE");
            notice.setSender(currentUser);
            notice.setReceiver(friendUsername);
            notice.setContent(currentUser + " 已读了你的消息");
            try {
                onlineUserService.sendToUser(friendUsername, objectMapper.writeValueAsString(notice));
            } catch (Exception ignored) {
            }
        }
        return ApiResponse.success("已标记已读 " + updated + " 条消息", null);
    }
}
