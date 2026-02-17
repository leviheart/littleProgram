package com.securitytag.mall.dto;

import lombok.Data;

/**
 * ========================================
 * 商品查询请求DTO
 * ========================================
 * 
 * 功能概述：
 * 接收商品列表查询请求的参数。
 * 支持按分类、关键词、排序等条件查询。
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Data
public class ProductQueryDTO {

    /**
     * 分类ID
     * 查询指定分类下的商品
     */
    private Long categoryId;

    /**
     * 搜索关键词
     * 模糊匹配商品名称
     */
    private String keyword;

    /**
     * 是否只查询热销商品
     */
    private Integer isHot;

    /**
     * 是否只查询新品
     */
    private Integer isNew;

    /**
     * 是否只查询推荐商品
     */
    private Integer isRecommend;

    /**
     * 排序字段
     * price：按价格排序
     * sales：按销量排序
     * createTime：按创建时间排序
     */
    private String sortField;

    /**
     * 排序方式
     * asc：升序
     * desc：降序
     */
    private String sortOrder;

    /**
     * 当前页码
     * 从1开始
     */
    private Integer pageNum = 1;

    /**
     * 每页条数
     * 默认10条
     */
    private Integer pageSize = 10;
}
