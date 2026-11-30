package com.blacktea.cmms.repository;

import com.blacktea.cmms.entity.RepairArea;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepairAreaRepository extends JpaRepository<RepairArea, Integer> {

    // 自带 findAll, 能查全表内容

    // 管理员插入区域时先查重
    boolean existsByAreaName(String areaName);
}
