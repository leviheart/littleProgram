package com.securitytag.mall.common;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * ========================================
 * 分页结果封装类
 * ========================================
 * 
 * 功能概述：
 * 用于封装分页查询的结果，包含当前页数据和分页信息。
 * 前端可以根据这些信息实现分页导航。
 * 
 * 响应格式：
 * {
 *   "records": [],        // 当前页数据列表
 *   "total": 100,         // 总记录数
 *   "size": 10,           // 每页显示条数
 *   "current": 1,         // 当前页码
 *   "pages": 10           // 总页数
 * }
 * 
 * @param <T> 数据记录的类型
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Data
public class PageResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 当前页数据列表
     */
    private List<T> records;

    /**
     * 总记录数
     * 用于前端计算总页数和显示"共XX条"
     */
    private Long total;

    /**
     * 每页显示条数
     * 默认为10条
     */
    private Long size;

    /**
     * 当前页码
     * 从1开始计数
     */
    private Long current;

    /**
     * 总页数
     * = ceil(total / size)
     */
    private Long pages;

    /**
     * 默认构造函数
     */
    public PageResult() {
    }

    /**
     * 全参构造函数
     * 
     * @param records 当前页数据
     * @param total   总记录数
     * @param size    每页条数
     * @param current 当前页码
     */
    public PageResult(List<T> records, Long total, Long size, Long current) {
        this.records = records;
        this.total = total;
        this.size = size;
        this.current = current;
        // 计算总页数：向上取整
        this.pages = (total + size - 1) / size;
    }

    /**
     * 静态工厂方法：创建分页结果
     * 
     * @param records 当前页数据
     * @param total   总记录数
     * @param size    每页条数
     * @param current 当前页码
     * @param <T>     数据类型
     * @return PageResult对象
     */
    public static <T> PageResult<T> of(List<T> records, Long total, Long size, Long current) {
        return new PageResult<>(records, total, size, current);
    }

    /**
     * 判断是否有下一页
     * 
     * @return true表示有下一页，false表示没有
     */
    public boolean hasNext() {
        return current < pages;
    }

    /**
     * 判断是否有上一页
     * 
     * @return true表示有上一页，false表示没有
     */
    public boolean hasPrevious() {
        return current > 1;
    }

    /**
     * 判断当前页是否为第一页
     * 
     * @return true表示是第一页
     */
    public boolean isFirst() {
        return current == 1;
    }

    /**
     * 判断当前页是否为最后一页
     * 
     * @return true表示是最后一页
     */
    public boolean isLast() {
        return current.equals(pages);
    }
}
