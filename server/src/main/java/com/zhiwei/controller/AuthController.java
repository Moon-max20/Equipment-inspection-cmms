package com.zhiwei.controller;

import com.zhiwei.common.Result;
import com.zhiwei.dto.LoginRequest;
import com.zhiwei.dto.LoginResponse;
import com.zhiwei.dto.UserInfo;
import com.zhiwei.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.ok(authService.login(request));
    }

    @GetMapping("/me")
    public Result<UserInfo> me() {
        return Result.ok(authService.current());
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.ok();
    }
}
