package com.blacktea.cmms.repository;

import com.blacktea.cmms.entity.RepairCategory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepairCategoryRepository extends JpaRepository<RepairCategory, Integer> {

    // 管理员插入类别时先查重
    boolean existsByCategoryName(String categoryName);
}
