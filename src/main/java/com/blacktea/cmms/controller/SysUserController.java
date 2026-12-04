package com.blacktea.cmms.controller;

import com.blacktea.cmms.common.Result;
import com.blacktea.cmms.dto.request.LoginRequest;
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

    @GetMapping("/all_repairmen")
    public Result<List<UserInfoResponse>> getAllRepairmen() {
        return Result.success(sysUserService.getAllRepairmen());
    }
}
