package com.securitytag.mall.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * ========================================
 * 基础实体类
 * ========================================
 * 
 * 功能概述：
 * 所有实体类的基类，包含通用的字段：
 * - id：主键ID（自增）
 * - createTime：创建时间（自动填充）
 * - updateTime：更新时间（自动填充）
 * - deleted：逻辑删除标记（0未删除，1已删除）
 * 
 * 使用方式：
 * 其他实体类继承此类即可获得以上通用字段
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Data
public class BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     * 使用数据库自增策略
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 创建时间
     * 插入时自动填充当前时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     * 插入和更新时自动填充当前时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 逻辑删除标记
     * 0：未删除
     * 1：已删除
     * 删除操作会自动将此字段置为1，而不是真正删除记录
     */
    @TableLogic
    @TableField(fill = FieldFill.INSERT)
    private Integer deleted;
}
