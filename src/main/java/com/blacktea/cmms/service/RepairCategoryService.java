package com.blacktea.cmms.service;

import com.blacktea.cmms.entity.RepairCategory;
import com.blacktea.cmms.repository.RepairCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class RepairCategoryService {

    private final RepairCategoryRepository repairCategoryRepository;

    public List<RepairCategory> getAllCategory() {
        return repairCategoryRepository.findAll();
    }
}
