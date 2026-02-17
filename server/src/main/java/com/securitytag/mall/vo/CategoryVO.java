package com.securitytag.mall.vo;

import lombok.Data;

import java.util.List;

/**
 * ========================================
 * 分类VO
 * ========================================
 * 
 * 功能概述：
 * 分类列表显示的分类信息。
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Data
public class CategoryVO {

    /**
     * 分类ID
     */
    private Long id;

    /**
     * 分类名称
     */
    private String name;

    /**
     * 父分类ID
     */
    private Long parentId;

    /**
     * 分类层级
     */
    private Integer level;

    /**
     * 分类图标
     */
    private String icon;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 子分类列表
     */
    private List<CategoryVO> children;
}
