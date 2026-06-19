package com.example.im.controller;

import com.example.im.dto.ApiResponse;
import com.example.im.dto.FriendDTO;
import com.example.im.service.FriendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/friends")
public class FriendController {

    private final FriendService friendService;

    @Autowired
    public FriendController(FriendService friendService) {
        this.friendService = friendService;
    }

    @GetMapping
    public ApiResponse<List<FriendDTO>> list(@RequestParam String username) {
        return ApiResponse.success(friendService.listFriends(username));
    }

    @PostMapping("/add")
    public ApiResponse<String> add(@RequestParam String username, @RequestParam String friendUsername) {
        return ApiResponse.success(friendService.addFriend(username, friendUsername), null);
    }
}
