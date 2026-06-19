package com.example.im.controller;

import com.example.im.dto.ApiResponse;
import com.example.im.dto.LoginRequest;
import com.example.im.dto.LoginResponse;
import com.example.im.entity.User;
import com.example.im.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    @Autowired
    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@RequestBody LoginRequest request) {
        User user = userService.login(request.getUsername(), request.getPassword());
        if (user == null) {
            return ApiResponse.fail("用户名或密码错误");
        }
        return ApiResponse.success(new LoginResponse(user.getUsername(), user.getNickname()));
    }
}
