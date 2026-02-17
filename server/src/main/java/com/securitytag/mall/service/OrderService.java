package com.securitytag.mall.service;

import com.securitytag.mall.common.PageResult;
import com.securitytag.mall.dto.CreateOrderDTO;
import com.securitytag.mall.vo.CreateOrderResultVO;
import com.securitytag.mall.vo.OrderVO;

/**
 * ========================================
 * 订单服务接口
 * ========================================
 * 
 * 功能概述：
 * 定义订单相关的业务方法。
 * 
 * 订单状态流转：
 * 待支付(0) -> 待发货(1) -> 待收货(2) -> 已完成(3)
 *         \-> 已取消(4)
 *         \-> 已退款(5)
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
public interface OrderService {

    /**
     * 创建订单
     * 
     * 从购物车选中商品创建订单。
     * 
     * @param userId 用户ID
     * @param dto    创建订单请求
     * @return 创建结果（包含订单号和支付信息）
     */
    CreateOrderResultVO createOrder(Long userId, CreateOrderDTO dto);

    /**
     * 取消订单
     * 
     * 只有待支付状态的订单可以取消。
     * 
     * @param userId  用户ID
     * @param orderId 订单ID
     * @return 是否取消成功
     */
    boolean cancelOrder(Long userId, Long orderId);

    /**
     * 支付订单
     * 
     * 模拟支付成功，更新订单状态。
     * 
     * @param userId  用户ID
     * @param orderId 订单ID
     * @return 是否支付成功
     */
    boolean payOrder(Long userId, Long orderId);

    /**
     * 确认收货
     * 
     * 只有待收货状态的订单可以确认收货。
     * 
     * @param userId  用户ID
     * @param orderId 订单ID
     * @return 是否确认成功
     */
    boolean confirmReceive(Long userId, Long orderId);

    /**
     * 获取订单详情
     * 
     * @param userId  用户ID
     * @param orderId 订单ID
     * @return 订单详情
     */
    OrderVO getOrderDetail(Long userId, Long orderId);

    /**
     * 获取订单列表
     * 
     * @param userId   用户ID
     * @param status   订单状态（可选，null表示全部）
     * @param pageNum  页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    PageResult<OrderVO> getOrderList(Long userId, Integer status, Integer pageNum, Integer pageSize);

    /**
     * 根据订单号获取订单
     * 
     * @param orderNo 订单号
     * @return 订单详情
     */
    OrderVO getOrderByOrderNo(String orderNo);
}
