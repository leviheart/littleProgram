package com.securitytag.mall.controller;

import com.securitytag.mall.common.Result;
import com.securitytag.mall.service.ProductService;
import com.securitytag.mall.vo.CategoryVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * ========================================
 * 分类控制器
 * ========================================
 * 
 * 功能概述：
 * 处理分类相关的HTTP请求。
 * 
 * 接口列表：
 * GET  /api/category/list      - 分类列表
 * GET  /api/category/tree      - 分类树
 * GET  /api/category/{id}      - 分类详情
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/category")
@Api(tags = "分类模块")
public class CategoryController {

    /**
     * 商品服务
     */
    @Autowired
    private ProductService productService;

    /**
     * 获取分类列表
     * 
     * 只返回一级分类。
     * 
     * @return 分类列表
     */
    @GetMapping("/list")
    @ApiOperation("分类列表")
    public Result<List<CategoryVO>> getCategoryList() {
        log.info("获取分类列表");
        List<CategoryVO> categories = productService.getCategoryList();
        return Result.success(categories);
    }

    /**
     * 获取分类树
     * 
     * 返回所有层级的分类，以树形结构组织。
     * 
     * @return 分类树
     */
    @GetMapping("/tree")
    @ApiOperation("分类树")
    public Result<List<CategoryVO>> getCategoryTree() {
        log.info("获取分类树");
        List<CategoryVO> tree = productService.getCategoryTree();
        return Result.success(tree);
    }

    /**
     * 获取分类详情
     * 
     * @param id 分类ID
     * @return 分类信息
     */
    @GetMapping("/{id}")
    @ApiOperation("分类详情")
    public Result<CategoryVO> getCategoryById(@PathVariable Long id) {
        log.info("获取分类详情，id={}", id);
        CategoryVO category = productService.getCategoryById(id);
        return Result.success(category);
    }
}
