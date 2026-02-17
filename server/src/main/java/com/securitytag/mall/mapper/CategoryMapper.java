package com.securitytag.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.securitytag.mall.entity.Category;
import org.apache.ibatis.annotations.Mapper;

/**
 * ========================================
 * 商品分类数据访问接口
 * ========================================
 * 
 * 功能概述：
 * 继承MyBatis-Plus的BaseMapper，提供分类表的CRUD操作。
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
}
