package com.securitytag.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.securitytag.mall.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * ========================================
 * 用户数据访问接口
 * ========================================
 * 
 * 功能概述：
 * 继承MyBatis-Plus的BaseMapper，自动拥有基础的CRUD功能。
 * 无需编写XML即可完成大部分数据库操作。
 * 
 * 内置方法（无需编写）：
 * - insert(entity)：插入一条记录
 * - deleteById(id)：根据ID删除
 * - updateById(entity)：根据ID更新
 * - selectById(id)：根据ID查询
 * - selectList(wrapper)：条件查询列表
 * - selectPage(page, wrapper)：分页查询
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
