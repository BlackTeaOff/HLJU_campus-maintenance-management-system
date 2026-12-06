package com.blacktea.cmms.service;

import com.blacktea.cmms.common.BusinessException;
import com.blacktea.cmms.common.TokenStore;
import com.blacktea.cmms.common.UserContext;
import com.blacktea.cmms.dto.request.LoginRequest;
import com.blacktea.cmms.dto.response.UserInfoResponse;
import com.blacktea.cmms.dto.response.LoginResponse;
import com.blacktea.cmms.entity.SysUser;
import com.blacktea.cmms.repository.SysUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SysUserService {

    private final SysUserRepository sysUserRepository;

    public LoginResponse login(LoginRequest request) {
        if (request.username() == null || request.username().isBlank()) {
            throw new BusinessException("用户名为空");
        }
        if (request.password() == null || request.password().isBlank()) {
            throw new BusinessException("密码为空");
        }

        Optional<SysUser> optUser = sysUserRepository.findByUsername(request.username());
        if (optUser.isEmpty()) {
            throw new BusinessException("用户名或密码错误");
        }
        SysUser user = optUser.get();

        if (!user.getPassword().equals(request.password())) {
            throw new BusinessException("用户名或密码错误");
        }

        String token = TokenStore.createToken(user.getUserId());

        return new LoginResponse(token, user.getUserId(), user.getName(), user.getUsername(),
                user.getRole(), user.getPhone());
    }

    public List<UserInfoResponse> getAllRepairmen() {
        Optional<SysUser> optUser = sysUserRepository.findById(UserContext.getUserId());
        if (optUser.isEmpty()) {
            throw new BusinessException("未登录或登录已过期");
        }
        if (!optUser.get().getRole().equals("系统管理员")) {
            throw new BusinessException("拒绝访问");
        }
        return sysUserRepository.findByRole("维修人员");
    }
}
