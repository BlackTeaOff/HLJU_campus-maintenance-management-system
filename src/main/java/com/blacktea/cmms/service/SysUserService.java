package com.blacktea.cmms.service;

import com.blacktea.cmms.common.BusinessException;
import com.blacktea.cmms.common.TokenStore;
import com.blacktea.cmms.common.UserContext;
import com.blacktea.cmms.dto.request.LoginRequest;
import com.blacktea.cmms.dto.request.UserInfoRequest;
import com.blacktea.cmms.dto.response.UserInfoResponse;
import com.blacktea.cmms.dto.response.LoginResponse;
import com.blacktea.cmms.entity.SysUser;
import com.blacktea.cmms.repository.SysUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SysUserService {

    private final SysUserRepository sysUserRepository;

    public LoginResponse login(LoginRequest request) {
        if (request.userName() == null || request.userName().isBlank()) {
            throw new BusinessException("用户名为空");
        }
        if (request.password() == null || request.password().isBlank()) {
            throw new BusinessException("密码为空");
        }

        Optional<SysUser> optUser = sysUserRepository.findByUserName(request.userName());
        if (optUser.isEmpty()) {
            throw new BusinessException("用户名或密码错误");
        }
        SysUser user = optUser.get();

        if (!user.getPassword().equals(request.password())) {
            throw new BusinessException("用户名或密码错误");
        }

        String token = TokenStore.createToken(user.getUserId());

        return new LoginResponse(token, user.getUserId(), user.getName(), user.getUserName(),
                user.getRole(), user.getPhone());
    }

    public void logout(String token) {
        TokenStore.removeToken(token);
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

    public List<UserInfoResponse> getAllUsers() {
        Optional<SysUser> optUser = sysUserRepository.findById(UserContext.getUserId());
        if (optUser.isEmpty()) {
            throw new BusinessException("未登录或登录已过期");
        }
        if (!optUser.get().getRole().equals("系统管理员")) {
            throw new BusinessException("拒绝访问");
        }
        return sysUserRepository.findAllBy();
    }

    @Transactional
    public void addUser(UserInfoRequest userInfo) {
        Optional<SysUser> optUser = sysUserRepository.findById(UserContext.getUserId());
        if (optUser.isEmpty()) {
            throw new BusinessException("未登录或登录已过期");
        }

        if (!optUser.get().getRole().equals("系统管理员")) throw new BusinessException("拒绝访问");

        if (userInfo.name() == null || userInfo.name().isBlank()) throw new BusinessException("名字不能为空");

        if (userInfo.userName() == null || userInfo.userName().isBlank()) throw new BusinessException("用户名不能为空");

        if (userInfo.password() == null || userInfo.password().isBlank()) throw new BusinessException("密码不能为空");

        if (userInfo.role() == null || userInfo.role().isBlank()) throw new BusinessException("角色不能为空");

        if (!userInfo.role().equals("报修人") && !userInfo.role().equals("维修人员"))
            throw new BusinessException("用户类型不支持");

        if (userInfo.phone() == null || userInfo.phone().isBlank()) throw new BusinessException("电话不能为空");
        if (userInfo.phone().length() != 11) throw new BusinessException("手机号必须为 11 位");
        for (int i = 0; i < userInfo.phone().length(); i++) {
            if (userInfo.phone().charAt(i) < '0' || userInfo.phone().charAt(i) > '9') {
                throw new BusinessException("联系方式必须为纯数字");
            }
        }

        if (sysUserRepository.existsByUserName(userInfo.userName())) throw new BusinessException("用户名已存在");

        SysUser user = new SysUser();
        user.setName(userInfo.name());
        user.setUserName(userInfo.userName());
        user.setPassword(userInfo.password());
        if (userInfo.gender() != null && !userInfo.gender().isBlank()) {
            user.setGender(userInfo.gender());
        }
        user.setRole(userInfo.role());
        user.setPhone(userInfo.phone());

        sysUserRepository.save(user);
    }

    @Transactional
    public void updateUser(Integer userId, UserInfoRequest userInfo) {
        Optional<SysUser> optUser = sysUserRepository.findById(UserContext.getUserId());
        if (optUser.isEmpty()) {
            throw new BusinessException("未登录或登录已过期");
        }

        if (!optUser.get().getRole().equals("系统管理员")) throw new BusinessException("拒绝访问");

        Optional<SysUser> optTargetUser = sysUserRepository.findById(userId);
        if (optTargetUser.isEmpty()) throw new BusinessException("用户不存在");
        SysUser targetUser = optTargetUser.get();

        if (userInfo.name() != null && !userInfo.name().isBlank()) targetUser.setName(userInfo.name());
        if (userInfo.gender() != null && !userInfo.gender().isBlank()) targetUser.setGender(userInfo.gender());
        if (userInfo.userName() != null && !userInfo.userName().isBlank()) {
            if (!userInfo.userName().equals(targetUser.getUserName())) {
                if (sysUserRepository.existsByUserName(userInfo.userName())) throw new BusinessException("用户名已存在");
            }
            targetUser.setUserName(userInfo.userName());
        }
        if (userInfo.password() != null && !userInfo.password().isBlank()) targetUser.setPassword(userInfo.password());
        if (userInfo.role() != null && !userInfo.role().isBlank()) {
            if (!userInfo.role().equals("报修人") && !userInfo.role().equals("维修人员"))
                throw new BusinessException("用户类型不支持");
            targetUser.setRole(userInfo.role());
        }
        if (userInfo.phone() != null && !userInfo.phone().isBlank()) {
            if (userInfo.phone().length() != 11) throw new BusinessException("手机号必须为 11 位");
            for (int i = 0; i < userInfo.phone().length(); i++) {
                if (userInfo.phone().charAt(i) < '0' || userInfo.phone().charAt(i) > '9') {
                    throw new BusinessException("联系方式必须为纯数字");
                }
            }
            targetUser.setPhone(userInfo.phone());
        }
    }

    @Transactional
    public void deleteUser(Integer userId) {
        Optional<SysUser> optUser = sysUserRepository.findById(UserContext.getUserId());
        if (optUser.isEmpty()) {
            throw new BusinessException("未登录或登录已过期");
        }

        if (!optUser.get().getRole().equals("系统管理员")) throw new BusinessException("拒绝访问");

        if (userId.equals(UserContext.getUserId())) throw new BusinessException("不能删除自己");

        if (!sysUserRepository.existsById(userId)) throw new BusinessException("用户不存在");

        sysUserRepository.deleteById(userId);
    }
}
