package com.securitytag.mall.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.securitytag.mall.common.Result;
import com.securitytag.mall.entity.Category;
import com.securitytag.mall.mapper.CategoryMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/admin/category")
@Api(tags = "管理后台-分类管理")
public class AdminCategoryController {

    @Autowired
    private CategoryMapper categoryMapper;

    @GetMapping("/list")
    @ApiOperation("分类列表")
    public Result<List<Category>> getCategoryList() {
        log.info("管理后台查询分类列表");
        QueryWrapper<Category> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("deleted", 0).orderByAsc("sort");
        List<Category> categories = categoryMapper.selectList(queryWrapper);
        return Result.success(categories);
    }

    @PostMapping
    @ApiOperation("创建分类")
    public Result<Void> createCategory(@RequestBody Category category) {
        log.info("管理后台创建分类，name={}", category.getName());
        categoryMapper.insert(category);
        return Result.success();
    }

    @PutMapping
    @ApiOperation("更新分类")
    public Result<Void> updateCategory(@RequestBody Category category) {
        log.info("管理后台更新分类，id={}", category.getId());
        categoryMapper.updateById(category);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @ApiOperation("删除分类")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        log.info("管理后台删除分类，id={}", id);
        categoryMapper.deleteById(id);
        return Result.success();
    }
}
