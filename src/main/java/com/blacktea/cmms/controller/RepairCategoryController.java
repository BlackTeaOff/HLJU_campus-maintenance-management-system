package com.blacktea.cmms.controller;

import com.blacktea.cmms.common.Result;
import com.blacktea.cmms.dto.request.CategoryRequest;
import com.blacktea.cmms.entity.RepairCategory;
import com.blacktea.cmms.service.RepairCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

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

    @PostMapping("/add")
    public Result<Void> addCategory(@RequestBody CategoryRequest category) {
        repairCategoryService.addCategory(category);
        return Result.success();
    }

    @PostMapping("/{categoryId}/update")
    public Result<Void> updateCategory(@PathVariable Integer categoryId, @RequestBody CategoryRequest category) {
        repairCategoryService.updateCategory(categoryId, category);
        return Result.success();
    }

    @DeleteMapping("/{categoryId}/delete")
    public Result<Void> deleteCategory(@PathVariable Integer categoryId) {
        repairCategoryService.deleteCategory(categoryId);
        return Result.success();
    }
}
