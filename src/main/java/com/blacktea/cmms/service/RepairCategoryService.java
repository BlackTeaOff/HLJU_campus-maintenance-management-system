package com.blacktea.cmms.service;

import com.blacktea.cmms.common.BusinessException;
import com.blacktea.cmms.common.UserContext;
import com.blacktea.cmms.dto.request.CategoryRequest;
import com.blacktea.cmms.entity.RepairCategory;
import com.blacktea.cmms.entity.SysUser;
import com.blacktea.cmms.repository.RepairCategoryRepository;
import com.blacktea.cmms.repository.SysUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class RepairCategoryService {

    private final RepairCategoryRepository repairCategoryRepository;
    private final SysUserRepository sysUserRepository;

    public List<RepairCategory> getAllCategory() {
        return repairCategoryRepository.findAll();
    }

    @Transactional
    public void addCategory(CategoryRequest category) {
        Optional<SysUser> optUser = sysUserRepository.findById(UserContext.getUserId());
        if (optUser.isEmpty()) throw new BusinessException("未登录或登录已过期");
        SysUser user = optUser.get();

        if (!user.getRole().equals("系统管理员")) throw new BusinessException("拒绝访问");

        if (category.categoryName() == null || category.categoryName().isBlank())
            throw new BusinessException("分类名不能为空");

        if (repairCategoryRepository.existsByCategoryName(category.categoryName()))
            throw new BusinessException("分类名已存在");

        RepairCategory cate = new RepairCategory();
        cate.setCategoryName(category.categoryName());
        repairCategoryRepository.save(cate);
    }

    @Transactional
    public void updateCategory(Integer categoryId, CategoryRequest category) {
        Optional<SysUser> optUser = sysUserRepository.findById(UserContext.getUserId());
        if (optUser.isEmpty()) throw new BusinessException("未登录或登录已过期");
        SysUser user = optUser.get();

        if (!user.getRole().equals("系统管理员")) throw new BusinessException("拒绝访问");

        if (category.categoryName()== null || category.categoryName().isBlank())
            throw new BusinessException("分类名不能为空");

        if (repairCategoryRepository.existsByCategoryName(category.categoryName()))
            throw new BusinessException("分类名已存在");

        Optional<RepairCategory> optCategory = repairCategoryRepository.findById(categoryId);
        if (optCategory.isEmpty()) throw new BusinessException("分类不存在");
        RepairCategory cate = optCategory.get();

        cate.setCategoryName(category.categoryName());
    }

    @Transactional
    public void deleteCategory(Integer categoryId) {
        Optional<SysUser> optUser = sysUserRepository.findById(UserContext.getUserId());
        if (optUser.isEmpty()) throw new BusinessException("未登录或登录已过期");
        SysUser user = optUser.get();

        if (!user.getRole().equals("系统管理员")) throw new BusinessException("拒绝访问");

        if (!repairCategoryRepository.existsById(categoryId)) throw new BusinessException("分类不存在");

        repairCategoryRepository.deleteById(categoryId);
    }
}
