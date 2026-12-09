package com.blacktea.cmms.repository;

import com.blacktea.cmms.dto.response.UserInfoResponse;
import com.blacktea.cmms.entity.SysUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SysUserRepository extends JpaRepository<SysUser, Integer> {

    // 通过用户名找用户, 可能返回空
    Optional<SysUser> findByUserName(String userName);

    // 找某个角色的所有人 (例如派发订单的时候需要查所有维修人员)
    List<UserInfoResponse> findByRole(String role);

    boolean existsByUserName(String userName);

    List<UserInfoResponse> findAllBy();
}
