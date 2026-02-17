package com.securitytag.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.securitytag.mall.common.PageResult;
import com.securitytag.mall.dto.ProductQueryDTO;
import com.securitytag.mall.entity.Category;
import com.securitytag.mall.entity.Product;
import com.securitytag.mall.exception.BusinessException;
import com.securitytag.mall.mapper.CategoryMapper;
import com.securitytag.mall.mapper.ProductMapper;
import com.securitytag.mall.service.ProductService;
import com.securitytag.mall.vo.CategoryVO;
import com.securitytag.mall.vo.ProductDetailVO;
import com.securitytag.mall.vo.ProductListVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * ========================================
 * 商品服务实现类
 * ========================================
 * 
 * 功能概述：
 * 实现商品相关的业务逻辑，包括商品查询、分类查询等。
 * 
 * 技术要点：
 * 1. 使用MyBatis-Plus进行数据库查询
 * 2. 支持多条件组合查询
 * 3. 支持分页查询
 * 4. 分类树递归构建
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Slf4j
@Service
public class ProductServiceImpl implements ProductService {

    /**
     * 商品数据访问
     */
    @Autowired
    private ProductMapper productMapper;

    /**
     * 分类数据访问
     */
    @Autowired
    private CategoryMapper categoryMapper;

    /**
     * 查询商品列表（分页）
     * 
     * 实现流程：
     * 1. 构建查询条件
     * 2. 设置排序规则
     * 3. 执行分页查询
     * 4. 转换为VO返回
     * 
     * @param dto 查询条件
     * @return 分页结果
     */
    @Override
    public PageResult<ProductListVO> getProductList(ProductQueryDTO dto) {
        log.info("查询商品列表，条件：{}", dto);

        // 1. 构建查询条件
        LambdaQueryWrapper<Product> queryWrapper = new LambdaQueryWrapper<>();
        
        // 只查询上架商品
        queryWrapper.eq(Product::getStatus, 1);
        
        // 按分类查询
        if (dto.getCategoryId() != null) {
            queryWrapper.eq(Product::getCategoryId, dto.getCategoryId());
        }
        
        // 按关键词模糊查询
        if (StringUtils.hasText(dto.getKeyword())) {
            queryWrapper.like(Product::getName, dto.getKeyword());
        }
        
        // 只查询热销商品
        if (dto.getIsHot() != null && dto.getIsHot() == 1) {
            queryWrapper.eq(Product::getIsHot, 1);
        }
        
        // 只查询新品
        if (dto.getIsNew() != null && dto.getIsNew() == 1) {
            queryWrapper.eq(Product::getIsNew, 1);
        }
        
        // 只查询推荐商品
        if (dto.getIsRecommend() != null && dto.getIsRecommend() == 1) {
            queryWrapper.eq(Product::getIsRecommend, 1);
        }
        
        // 2. 设置排序规则
        // 默认按创建时间降序
        String sortField = StringUtils.hasText(dto.getSortField()) ? dto.getSortField() : "createTime";
        String sortOrder = StringUtils.hasText(dto.getSortOrder()) ? dto.getSortOrder() : "desc";
        
        // 根据排序字段设置排序
        if ("price".equals(sortField)) {
            if ("asc".equals(sortOrder)) {
                queryWrapper.orderByAsc(Product::getPrice);
            } else {
                queryWrapper.orderByDesc(Product::getPrice);
            }
        } else if ("sales".equals(sortField)) {
            if ("asc".equals(sortOrder)) {
                queryWrapper.orderByAsc(Product::getSales);
            } else {
                queryWrapper.orderByDesc(Product::getSales);
            }
        } else {
            // 默认按创建时间排序
            if ("asc".equals(sortOrder)) {
                queryWrapper.orderByAsc(Product::getCreateTime);
            } else {
                queryWrapper.orderByDesc(Product::getCreateTime);
            }
        }
        
        // 3. 执行分页查询
        Page<Product> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        Page<Product> result = productMapper.selectPage(page, queryWrapper);
        
        // 4. 转换为VO
        List<ProductListVO> voList = result.getRecords().stream()
                .map(this::convertToListVO)
                .collect(Collectors.toList());
        
        return PageResult.of(voList, result.getTotal(), result.getSize(), result.getCurrent());
    }

    /**
     * 获取商品详情
     * 
     * @param productId 商品ID
     * @return 商品详情
     */
    @Override
    public ProductDetailVO getProductDetail(Long productId) {
        log.info("查询商品详情，productId={}", productId);
        
        // 查询商品
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        
        // 转换为VO
        ProductDetailVO vo = new ProductDetailVO();
        BeanUtils.copyProperties(product, vo);
        
        // 查询分类名称
        if (product.getCategoryId() != null) {
            Category category = categoryMapper.selectById(product.getCategoryId());
            if (category != null) {
                vo.setCategoryName(category.getName());
            }
        }
        
        // 处理副图列表
        if (StringUtils.hasText(product.getSubImages())) {
            vo.setSubImages(Arrays.asList(product.getSubImages().split(",")));
        } else {
            vo.setSubImages(new ArrayList<>());
        }
        
        return vo;
    }

    /**
     * 搜索商品
     * 
     * @param keyword  关键词
     * @param pageNum  页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    @Override
    public PageResult<ProductListVO> searchProducts(String keyword, Integer pageNum, Integer pageSize) {
        log.info("搜索商品，keyword={}", keyword);
        
        // 构建查询条件
        LambdaQueryWrapper<Product> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Product::getStatus, 1);
        if (StringUtils.hasText(keyword)) {
            queryWrapper.like(Product::getName, keyword)
                    .or()
                    .like(Product::getSubtitle, keyword);
        }
        queryWrapper.orderByDesc(Product::getCreateTime);
        
        // 执行分页查询
        Page<Product> page = new Page<>(pageNum, pageSize);
        Page<Product> result = productMapper.selectPage(page, queryWrapper);
        
        // 转换为VO
        List<ProductListVO> voList = result.getRecords().stream()
                .map(this::convertToListVO)
                .collect(Collectors.toList());
        
        return PageResult.of(voList, result.getTotal(), result.getSize(), result.getCurrent());
    }

    /**
     * 获取推荐商品列表
     * 
     * @param limit 数量限制
     * @return 商品列表
     */
    @Override
    public List<ProductListVO> getRecommendProducts(Integer limit) {
        log.info("获取推荐商品，limit={}", limit);
        
        LambdaQueryWrapper<Product> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Product::getStatus, 1)
                .eq(Product::getIsRecommend, 1)
                .orderByDesc(Product::getCreateTime)
                .last("LIMIT " + limit);
        
        List<Product> products = productMapper.selectList(queryWrapper);
        return products.stream()
                .map(this::convertToListVO)
                .collect(Collectors.toList());
    }

    /**
     * 获取热销商品列表
     * 
     * @param limit 数量限制
     * @return 商品列表
     */
    @Override
    public List<ProductListVO> getHotProducts(Integer limit) {
        log.info("获取热销商品，limit={}", limit);
        
        LambdaQueryWrapper<Product> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Product::getStatus, 1)
                .eq(Product::getIsHot, 1)
                .orderByDesc(Product::getSales)
                .last("LIMIT " + limit);
        
        List<Product> products = productMapper.selectList(queryWrapper);
        return products.stream()
                .map(this::convertToListVO)
                .collect(Collectors.toList());
    }

    /**
     * 获取新品商品列表
     * 
     * @param limit 数量限制
     * @return 商品列表
     */
    @Override
    public List<ProductListVO> getNewProducts(Integer limit) {
        log.info("获取新品商品，limit={}", limit);
        
        LambdaQueryWrapper<Product> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Product::getStatus, 1)
                .eq(Product::getIsNew, 1)
                .orderByDesc(Product::getCreateTime)
                .last("LIMIT " + limit);
        
        List<Product> products = productMapper.selectList(queryWrapper);
        return products.stream()
                .map(this::convertToListVO)
                .collect(Collectors.toList());
    }

    /**
     * 获取分类列表
     * 
     * 只返回一级分类（parentId=0）。
     * 
     * @return 分类列表
     */
    @Override
    public List<CategoryVO> getCategoryList() {
        log.info("获取分类列表");
        
        LambdaQueryWrapper<Category> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Category::getStatus, 1)
                .eq(Category::getParentId, 0)
                .orderByAsc(Category::getSort);
        
        List<Category> categories = categoryMapper.selectList(queryWrapper);
        return categories.stream()
                .map(this::convertToCategoryVO)
                .collect(Collectors.toList());
    }

    /**
     * 获取分类树
     * 
     * 返回所有层级的分类，以树形结构组织。
     * 
     * @return 分类树
     */
    @Override
    public List<CategoryVO> getCategoryTree() {
        log.info("获取分类树");
        
        // 查询所有启用的分类
        LambdaQueryWrapper<Category> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Category::getStatus, 1)
                .orderByAsc(Category::getSort);
        
        List<Category> allCategories = categoryMapper.selectList(queryWrapper);
        
        // 转换为VO列表
        List<CategoryVO> voList = allCategories.stream()
                .map(this::convertToCategoryVO)
                .collect(Collectors.toList());
        
        // 构建树形结构
        return buildCategoryTree(voList, 0L);
    }

    /**
     * 根据ID获取分类
     * 
     * @param categoryId 分类ID
     * @return 分类信息
     */
    @Override
    public CategoryVO getCategoryById(Long categoryId) {
        Category category = categoryMapper.selectById(categoryId);
        if (category == null) {
            return null;
        }
        return convertToCategoryVO(category);
    }

    /**
     * 将商品实体转换为列表VO
     * 
     * @param product 商品实体
     * @return 列表VO
     */
    private ProductListVO convertToListVO(Product product) {
        ProductListVO vo = new ProductListVO();
        BeanUtils.copyProperties(product, vo);
        return vo;
    }

    /**
     * 将分类实体转换为VO
     * 
     * @param category 分类实体
     * @return 分类VO
     */
    private CategoryVO convertToCategoryVO(Category category) {
        CategoryVO vo = new CategoryVO();
        BeanUtils.copyProperties(category, vo);
        return vo;
    }

    /**
     * 递归构建分类树
     * 
     * @param allCategories 所有分类
     * @param parentId      父分类ID
     * @return 子分类列表
     */
    private List<CategoryVO> buildCategoryTree(List<CategoryVO> allCategories, Long parentId) {
        List<CategoryVO> children = new ArrayList<>();
        
        for (CategoryVO category : allCategories) {
            if (parentId.equals(category.getParentId())) {
                // 递归查找子分类
                category.setChildren(buildCategoryTree(allCategories, category.getId()));
                children.add(category);
            }
        }
        
        return children.isEmpty() ? null : children;
    }
}
