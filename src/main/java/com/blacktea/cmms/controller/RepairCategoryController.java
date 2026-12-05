package com.blacktea.cmms.controller;

import com.blacktea.cmms.common.Result;
import com.blacktea.cmms.entity.RepairCategory;
import com.blacktea.cmms.service.RepairCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/categories")
public class RepairCategoryController {

    private final RepairCategoryService repairCategoryService;

    @GetMapping("/all")
    public Result<List<RepairCategory>> getAllCategories() {
        return Result.success(repairCategoryService.getAllCategory());
    }
}
