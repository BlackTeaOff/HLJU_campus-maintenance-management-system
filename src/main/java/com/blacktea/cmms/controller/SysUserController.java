package com.blacktea.cmms.controller;

import com.blacktea.cmms.common.Result;
import com.blacktea.cmms.dto.request.LoginRequest;
import com.blacktea.cmms.dto.request.UserInfoRequest;
import com.blacktea.cmms.dto.response.LoginResponse;
import com.blacktea.cmms.dto.response.UserInfoResponse;
import com.blacktea.cmms.service.SysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/users")
public class SysUserController {

    private final SysUserService sysUserService;

    // 把响应体放到 LoginRequest
    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest loginRequest) {
        return Result.success(sysUserService.login(loginRequest));
    }

    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader(value = "Authorization") String token) {
        sysUserService.logout(token);
        return Result.success();
    }

    @GetMapping("/all_repairmen")
    public Result<List<UserInfoResponse>> getAllRepairmen() {
        return Result.success(sysUserService.getAllRepairmen());
    }

    @GetMapping("/all_users")
    public Result<List<UserInfoResponse>> getAllUsers() {
        return Result.success(sysUserService.getAllUsers());
    }

    @PostMapping("/add")
    public Result<Void> addUser(@RequestBody UserInfoRequest userInfo) {
        sysUserService.addUser(userInfo);
        return Result.success();
    }

    @PostMapping("/{userId}/update")
    public Result<Void> updateUser(@PathVariable Integer userId, @RequestBody UserInfoRequest userInfo) {
        sysUserService.updateUser(userId, userInfo);
        return Result.success();
    }

    @DeleteMapping("/{userId}/delete")
    public Result<Void> deleteUser(@PathVariable Integer userId) {
        sysUserService.deleteUser(userId);
        return Result.success();
    }
}
