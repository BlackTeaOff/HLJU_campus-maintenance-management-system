package com.blacktea.cmms.service;

import com.blacktea.cmms.common.BusinessException;
import com.blacktea.cmms.common.UserContext;
import com.blacktea.cmms.dto.request.AreaRequest;
import com.blacktea.cmms.entity.RepairArea;
import com.blacktea.cmms.entity.SysUser;
import com.blacktea.cmms.repository.RepairAreaRepository;
import com.blacktea.cmms.repository.SysUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class RepairAreaService {

    private final RepairAreaRepository repairAreaRepository;
    private final SysUserRepository sysUserRepository;

    public List<RepairArea> getAllArea() {
        return repairAreaRepository.findAll();
    }

    @Transactional
    public void addArea(AreaRequest area) {
        Optional<SysUser> optUser = sysUserRepository.findById(UserContext.getUserId());
        if (optUser.isEmpty()) throw new BusinessException("未登录或登录已过期");
        SysUser user = optUser.get();

        if (!user.getRole().equals("系统管理员")) throw new BusinessException("拒绝访问");

        if (area.areaName() == null || area.areaName().isBlank()) throw new BusinessException("区域名不能为空");

        if (repairAreaRepository.existsByAreaName(area.areaName())) throw new BusinessException("区域名已存在");

        RepairArea ar = new RepairArea();
        ar.setAreaName(area.areaName());
        repairAreaRepository.save(ar);
    }

    @Transactional
    public void updateArea(Integer areaId, AreaRequest area) {
        Optional<SysUser> optUser = sysUserRepository.findById(UserContext.getUserId());
        if (optUser.isEmpty()) throw new BusinessException("未登录或登录已过期");
        SysUser user = optUser.get();

        if (!user.getRole().equals("系统管理员")) throw new BusinessException("拒绝访问");

        if (area.areaName() == null || area.areaName().isBlank()) throw new BusinessException("区域名不能为空");

        if (repairAreaRepository.existsByAreaName(area.areaName())) throw new BusinessException("区域名已存在");

        Optional<RepairArea> optArea = repairAreaRepository.findById(areaId);
        if (optArea.isEmpty()) throw new BusinessException("区域不存在");
        RepairArea ar = optArea.get();

        ar.setAreaName(area.areaName());
    }

    @Transactional
    public void deleteArea(Integer areaId) {
        Optional<SysUser> optUser = sysUserRepository.findById(UserContext.getUserId());
        if (optUser.isEmpty()) throw new BusinessException("未登录或登录已过期");
        SysUser user = optUser.get();

        if (!user.getRole().equals("系统管理员")) throw new BusinessException("拒绝访问");

        if (!repairAreaRepository.existsById(areaId)) throw new BusinessException("区域不存在");

        repairAreaRepository.deleteById(areaId);
    }
}
