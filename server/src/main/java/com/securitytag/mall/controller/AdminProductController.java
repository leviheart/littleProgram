package com.securitytag.mall.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.securitytag.mall.common.PageResult;
import com.securitytag.mall.common.Result;
import com.securitytag.mall.entity.Category;
import com.securitytag.mall.entity.Product;
import com.securitytag.mall.mapper.CategoryMapper;
import com.securitytag.mall.mapper.ProductMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/admin/product")
@Api(tags = "管理后台-商品管理")
public class AdminProductController {

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @GetMapping("/list")
    @ApiOperation("商品列表")
    public Result<Map<String, Object>> getProductList(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        log.info("管理后台查询商品列表，keyword={}, pageNum={}, pageSize={}", keyword, pageNum, pageSize);
        
        Page<Product> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            queryWrapper.like("name", keyword).or().like("subtitle", keyword);
        }
        queryWrapper.eq("deleted", 0).orderByDesc("create_time");
        
        Page<Product> result = productMapper.selectPage(page, queryWrapper);
        
        Map<String, Object> data = new HashMap<>();
        data.put("list", result.getRecords());
        data.put("total", result.getTotal());
        data.put("pageNum", pageNum);
        data.put("pageSize", pageSize);
        
        return Result.success(data);
    }

    @GetMapping("/{id}")
    @ApiOperation("商品详情")
    public Result<Product> getProductDetail(@PathVariable Long id) {
        log.info("管理后台查询商品详情，id={}", id);
        Product product = productMapper.selectById(id);
        return Result.success(product);
    }

    @PostMapping
    @ApiOperation("创建商品")
    public Result<Void> createProduct(@RequestBody Product product) {
        log.info("管理后台创建商品，name={}", product.getName());
        productMapper.insert(product);
        return Result.success();
    }

    @PutMapping
    @ApiOperation("更新商品")
    public Result<Void> updateProduct(@RequestBody Product product) {
        log.info("管理后台更新商品，id={}", product.getId());
        productMapper.updateById(product);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @ApiOperation("删除商品")
    public Result<Void> deleteProduct(@PathVariable Long id) {
        log.info("管理后台删除商品，id={}", id);
        Product product = new Product();
        product.setId(id);
        productMapper.deleteById(id);
        return Result.success();
    }
}
