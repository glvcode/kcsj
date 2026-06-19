package com.example.im.controller;

import com.example.im.dto.ApiResponse;
import com.example.im.entity.Message;
import com.example.im.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/history")
public class HistoryController {

    private final MessageService messageService;

    @Autowired
    public HistoryController(MessageService messageService) {
        this.messageService = messageService;
    }

    @GetMapping("/private")
    public ApiResponse<List<Message>> privateHistory(@RequestParam String user1, @RequestParam String user2) {
        return ApiResponse.success(messageService.getPrivateHistory(user1, user2));
    }

    @GetMapping("/group")
    public ApiResponse<List<Message>> groupHistory() {
        return ApiResponse.success(messageService.getGroupHistory());
    }
}
