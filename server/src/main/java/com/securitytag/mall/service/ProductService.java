package com.securitytag.mall.service;

import com.securitytag.mall.common.PageResult;
import com.securitytag.mall.dto.ProductQueryDTO;
import com.securitytag.mall.vo.CategoryVO;
import com.securitytag.mall.vo.ProductDetailVO;
import com.securitytag.mall.vo.ProductListVO;

import java.util.List;

/**
 * ========================================
 * 商品服务接口
 * ========================================
 * 
 * 功能概述：
 * 定义商品相关的业务方法，包括：
 * - 商品列表查询
 * - 商品详情查询
 * - 商品搜索
 * - 分类列表查询
 * - 分类树查询
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
public interface ProductService {

    /**
     * 查询商品列表（分页）
     * 
     * 支持按分类、关键词、排序等条件查询。
     * 只返回上架状态的商品。
     * 
     * @param dto 查询条件
     * @return 分页结果
     */
    PageResult<ProductListVO> getProductList(ProductQueryDTO dto);

    /**
     * 获取商品详情
     * 
     * @param productId 商品ID
     * @return 商品详情
     */
    ProductDetailVO getProductDetail(Long productId);

    /**
     * 搜索商品
     * 
     * 根据关键词模糊匹配商品名称。
     * 
     * @param keyword  关键词
     * @param pageNum  页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    PageResult<ProductListVO> searchProducts(String keyword, Integer pageNum, Integer pageSize);

    /**
     * 获取推荐商品列表
     * 
     * @param limit 数量限制
     * @return 商品列表
     */
    List<ProductListVO> getRecommendProducts(Integer limit);

    /**
     * 获取热销商品列表
     * 
     * @param limit 数量限制
     * @return 商品列表
     */
    List<ProductListVO> getHotProducts(Integer limit);

    /**
     * 获取新品商品列表
     * 
     * @param limit 数量限制
     * @return 商品列表
     */
    List<ProductListVO> getNewProducts(Integer limit);

    /**
     * 获取分类列表
     * 
     * 只返回一级分类。
     * 
     * @return 分类列表
     */
    List<CategoryVO> getCategoryList();

    /**
     * 获取分类树
     * 
     * 返回所有层级的分类，以树形结构组织。
     * 
     * @return 分类树
     */
    List<CategoryVO> getCategoryTree();

    /**
     * 根据ID获取分类
     * 
     * @param categoryId 分类ID
     * @return 分类信息
     */
    CategoryVO getCategoryById(Long categoryId);
}
