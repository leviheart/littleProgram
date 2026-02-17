package com.securitytag.mall.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * ========================================
 * MyBatis-Plus自动填充处理器
 * ========================================
 * 
 * 功能概述：
 * 自动填充实体类中的createTime、updateTime、deleted字段。
 * 在插入和更新操作时自动设置这些字段的值，无需手动设置。
 * 
 * 触发时机：
 * - INSERT操作：填充createTime、updateTime、deleted
 * - UPDATE操作：填充updateTime
 * 
 * 使用方式：
 * 在实体类字段上添加注解：
 * @TableField(fill = FieldFill.INSERT)      // 插入时填充
 * @TableField(fill = FieldFill.INSERT_UPDATE) // 插入和更新时填充
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Slf4j
@Component
public class MyMetaObjectHandler implements MetaObjectHandler {

    /**
     * 插入操作时的自动填充
     * 
     * 当执行INSERT操作时，自动设置以下字段：
     * - createTime：当前时间
     * - updateTime：当前时间
     * - deleted：0（未删除）
     * 
     * @param metaObject 元对象，包含实体类信息
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        log.debug("开始插入填充...");
        
        // 填充创建时间
        this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, LocalDateTime.now());
        
        // 填充更新时间
        this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
        
        // 填充逻辑删除标记（0表示未删除）
        this.strictInsertFill(metaObject, "deleted", Integer.class, 0);
    }

    /**
     * 更新操作时的自动填充
     * 
     * 当执行UPDATE操作时，自动设置以下字段：
     * - updateTime：当前时间
     * 
     * @param metaObject 元对象，包含实体类信息
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        log.debug("开始更新填充...");
        
        // 填充更新时间
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
    }
}
