package com.securitytag.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.securitytag.mall.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * ========================================
 * 订单商品数据访问接口
 * ========================================
 * 
 * 功能概述：
 * 继承MyBatis-Plus的BaseMapper，提供订单商品表的CRUD操作。
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {
}
