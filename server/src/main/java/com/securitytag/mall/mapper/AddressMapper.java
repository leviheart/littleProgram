package com.securitytag.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.securitytag.mall.entity.Address;
import org.apache.ibatis.annotations.Mapper;

/**
 * ========================================
 * 收货地址数据访问接口
 * ========================================
 * 
 * 功能概述：
 * 继承MyBatis-Plus的BaseMapper，提供地址表的CRUD操作。
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Mapper
public interface AddressMapper extends BaseMapper<Address> {
}
