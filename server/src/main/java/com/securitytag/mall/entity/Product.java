package com.securitytag.mall.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * ========================================
 * 商品实体类
 * ========================================
 * 
 * 功能概述：
 * 对应数据库表t_product，存储商品基本信息。
 * 商品详情、规格等信息存储在关联表中。
 * 
 * 数据库表结构：
 * CREATE TABLE t_product (
 *   id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '商品ID',
 *   category_id BIGINT NOT NULL COMMENT '分类ID',
 *   name VARCHAR(128) NOT NULL COMMENT '商品名称',
 *   subtitle VARCHAR(255) COMMENT '商品副标题',
 *   main_image VARCHAR(255) COMMENT '主图URL',
 *   sub_images TEXT COMMENT '副图URLs，逗号分隔',
 *   detail TEXT COMMENT '商品详情（富文本）',
 *   price DECIMAL(10,2) NOT NULL COMMENT '销售价格',
 *   original_price DECIMAL(10,2) COMMENT '原价（划线价）',
 *   stock INT DEFAULT 0 COMMENT '库存数量',
 *   sales INT DEFAULT 0 COMMENT '销量',
 *   unit VARCHAR(16) COMMENT '单位（个、件、套等）',
 *   sort INT DEFAULT 0 COMMENT '排序序号',
 *   status TINYINT DEFAULT 1 COMMENT '状态：0下架 1上架',
 *   is_hot TINYINT DEFAULT 0 COMMENT '是否热销：0否 1是',
 *   is_new TINYINT DEFAULT 0 COMMENT '是否新品：0否 1是',
 *   is_recommend TINYINT DEFAULT 0 COMMENT '是否推荐：0否 1是',
 *   create_time DATETIME COMMENT '创建时间',
 *   update_time DATETIME COMMENT '更新时间',
 *   deleted TINYINT DEFAULT 0 COMMENT '逻辑删除'
 * );
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_product")
public class Product extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 分类ID
     * 关联t_category表
     */
    private Long categoryId;

    /**
     * 商品名称
     * 如：RFID防盗标签、AM防盗扣等
     */
    private String name;

    /**
     * 商品副标题
     * 用于补充说明商品特点
     */
    private String subtitle;

    /**
     * 主图URL
     * 商品列表显示的图片
     */
    private String mainImage;

    /**
     * 副图URLs
     * 多张图片用逗号分隔
     * 用于商品详情页轮播
     */
    private String subImages;

    /**
     * 商品详情
     * 富文本内容，包含图文详情
     */
    private String detail;

    /**
     * 销售价格
     * 实际售卖价格
     */
    private BigDecimal price;

    /**
     * 原价（划线价）
     * 用于展示折扣效果
     */
    private BigDecimal originalPrice;

    /**
     * 库存数量
     * 下单时会扣减库存
     */
    private Integer stock;

    /**
     * 销量
     * 销售成功后累加
     */
    private Integer sales;

    /**
     * 单位
     * 如：个、件、套、盒等
     */
    private String unit;

    /**
     * 排序序号
     * 数值越小越靠前
     */
    private Integer sort;

    /**
     * 商品状态
     * 0：下架（不可购买）
     * 1：上架（可购买）
     */
    private Integer status;

    /**
     * 是否热销
     * 0：否
     * 1：是（前端展示热销标签）
     */
    private Integer isHot;

    /**
     * 是否新品
     * 0：否
     * 1：是（前端展示新品标签）
     */
    private Integer isNew;

    /**
     * 是否推荐
     * 0：否
     * 1：是（在首页推荐位展示）
     */
    private Integer isRecommend;
}
