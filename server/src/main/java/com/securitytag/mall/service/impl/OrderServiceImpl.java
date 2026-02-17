package com.securitytag.mall.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.securitytag.mall.common.PageResult;
import com.securitytag.mall.common.ResultCode;
import com.securitytag.mall.dto.CreateOrderDTO;
import com.securitytag.mall.entity.*;
import com.securitytag.mall.exception.BusinessException;
import com.securitytag.mall.mapper.*;
import com.securitytag.mall.service.CartService;
import com.securitytag.mall.service.OrderService;
import com.securitytag.mall.vo.CreateOrderResultVO;
import com.securitytag.mall.vo.OrderItemVO;
import com.securitytag.mall.vo.OrderVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ========================================
 * 订单服务实现类
 * ========================================
 * 
 * 功能概述：
 * 实现订单相关的业务逻辑。
 * 
 * 订单状态流转：
 * 待支付(0) -> 待发货(1) -> 待收货(2) -> 已完成(3)
 *         \-> 已取消(4)
 *         \-> 已退款(5)
 * 
 * 业务规则：
 * 1. 创建订单时扣减库存
 * 2. 取消订单时恢复库存
 * 3. 订单号格式：年月日时分秒+4位随机数
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Slf4j
@Service
public class OrderServiceImpl implements OrderService {

    /**
     * 订单数据访问
     */
    @Autowired
    private OrderMapper orderMapper;

    /**
     * 订单商品数据访问
     */
    @Autowired
    private OrderItemMapper orderItemMapper;

    /**
     * 购物车数据访问
     */
    @Autowired
    private CartMapper cartMapper;

    /**
     * 商品数据访问
     */
    @Autowired
    private ProductMapper productMapper;

    /**
     * 地址数据访问
     */
    @Autowired
    private AddressMapper addressMapper;

    /**
     * 创建订单
     * 
     * 实现流程：
     * 1. 获取收货地址信息
     * 2. 获取购物车选中商品
     * 3. 检查商品库存
     * 4. 创建订单主表
     * 5. 创建订单商品表
     * 6. 扣减库存
     * 7. 删除购物车
     * 
     * @param userId 用户ID
     * @param dto    创建订单请求
     * @return 创建结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public CreateOrderResultVO createOrder(Long userId, CreateOrderDTO dto) {
        log.info("创建订单，userId={}, addressId={}", userId, dto.getAddressId());

        // 1. 获取收货地址信息
        Address address = addressMapper.selectById(dto.getAddressId());
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.ADDRESS_NOT_EXIST);
        }

        // 2. 获取购物车选中商品
        LambdaQueryWrapper<Cart> cartQuery = new LambdaQueryWrapper<>();
        cartQuery.eq(Cart::getUserId, userId)
                .eq(Cart::getSelected, 1);
        if (dto.getCartIds() != null && !dto.getCartIds().isEmpty()) {
            cartQuery.in(Cart::getId, dto.getCartIds());
        }
        List<Cart> cartList = cartMapper.selectList(cartQuery);
        if (cartList.isEmpty()) {
            throw new BusinessException("请选择要购买的商品");
        }

        // 3. 检查商品库存并计算总金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<Product> products = new ArrayList<>();
        for (Cart cart : cartList) {
            Product product = productMapper.selectById(cart.getProductId());
            if (product == null) {
                throw new BusinessException(ResultCode.PRODUCT_NOT_EXIST, "商品不存在：" + cart.getProductId());
            }
            if (product.getStatus() != 1) {
                throw new BusinessException(ResultCode.PRODUCT_OFF_SHELF, "商品已下架：" + product.getName());
            }
            if (product.getStock() < cart.getQuantity()) {
                throw new BusinessException(ResultCode.PRODUCT_STOCK_NOT_ENOUGH, "库存不足：" + product.getName());
            }
            products.add(product);
            totalAmount = totalAmount.add(product.getPrice().multiply(new BigDecimal(cart.getQuantity())));
        }

        // 4. 创建订单主表
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setAddressId(address.getId());
        order.setReceiver(address.getReceiver());
        order.setReceiverPhone(address.getPhone());
        order.setReceiverAddress(buildFullAddress(address));
        order.setTotalAmount(totalAmount);
        order.setFreightAmount(BigDecimal.ZERO); // 暂不收运费
        order.setPayAmount(totalAmount);
        order.setPayType(dto.getPayType());
        order.setStatus(0); // 待支付
        order.setRemark(dto.getRemark());
        orderMapper.insert(order);

        // 5. 创建订单商品表
        for (int i = 0; i < cartList.size(); i++) {
            Cart cart = cartList.get(i);
            Product product = products.get(i);

            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setOrderNo(order.getOrderNo());
            orderItem.setProductId(product.getId());
            orderItem.setProductName(product.getName());
            orderItem.setProductImage(product.getMainImage());
            orderItem.setPrice(product.getPrice());
            orderItem.setQuantity(cart.getQuantity());
            orderItem.setTotalAmount(product.getPrice().multiply(new BigDecimal(cart.getQuantity())));
            orderItemMapper.insert(orderItem);
        }

        // 6. 扣减库存
        for (int i = 0; i < cartList.size(); i++) {
            Cart cart = cartList.get(i);
            Product product = products.get(i);
            
            Product updateProduct = new Product();
            updateProduct.setId(product.getId());
            updateProduct.setStock(product.getStock() - cart.getQuantity());
            updateProduct.setSales(product.getSales() + cart.getQuantity());
            productMapper.updateById(updateProduct);
        }

        // 7. 删除购物车
        List<Long> cartIds = cartList.stream().map(Cart::getId).collect(Collectors.toList());
        cartMapper.deleteBatchIds(cartIds);

        // 8. 构建返回结果
        CreateOrderResultVO result = new CreateOrderResultVO();
        result.setOrderId(order.getId());
        result.setOrderNo(order.getOrderNo());
        result.setPayAmount(order.getPayAmount());
        result.setPayType(order.getPayType());
        // 实际项目中需要调用微信支付API获取支付参数
        result.setPayParams(null);

        return result;
    }

    /**
     * 取消订单
     * 
     * @param userId  用户ID
     * @param orderId 订单ID
     * @return 是否取消成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelOrder(Long userId, Long orderId) {
        log.info("取消订单，userId={}, orderId={}", userId, orderId);

        // 查询订单
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }

        // 检查订单状态
        if (order.getStatus() != 0) {
            throw new BusinessException(ResultCode.ORDER_CANNOT_CANCEL, "只有待支付的订单可以取消");
        }

        // 更新订单状态
        order.setStatus(4); // 已取消
        orderMapper.updateById(order);

        // 恢复库存
        LambdaQueryWrapper<OrderItem> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OrderItem::getOrderId, orderId);
        List<OrderItem> orderItems = orderItemMapper.selectList(queryWrapper);
        
        for (OrderItem item : orderItems) {
            Product product = productMapper.selectById(item.getProductId());
            if (product != null) {
                Product updateProduct = new Product();
                updateProduct.setId(product.getId());
                updateProduct.setStock(product.getStock() + item.getQuantity());
                updateProduct.setSales(product.getSales() - item.getQuantity());
                productMapper.updateById(updateProduct);
            }
        }

        return true;
    }

    /**
     * 支付订单
     * 
     * @param userId  用户ID
     * @param orderId 订单ID
     * @return 是否支付成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean payOrder(Long userId, Long orderId) {
        log.info("支付订单，userId={}, orderId={}", userId, orderId);

        // 查询订单
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }

        // 检查订单状态
        if (order.getStatus() != 0) {
            throw new BusinessException(ResultCode.ORDER_CANNOT_PAY, "只有待支付的订单可以支付");
        }

        // 更新订单状态
        order.setStatus(1); // 待发货
        order.setPayTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        orderMapper.updateById(order);

        return true;
    }

    /**
     * 确认收货
     * 
     * @param userId  用户ID
     * @param orderId 订单ID
     * @return 是否确认成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean confirmReceive(Long userId, Long orderId) {
        log.info("确认收货，userId={}, orderId={}", userId, orderId);

        // 查询订单
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }

        // 检查订单状态
        if (order.getStatus() != 2) {
            throw new BusinessException(ResultCode.ORDER_CANNOT_RECEIVE, "只有待收货的订单可以确认收货");
        }

        // 更新订单状态
        order.setStatus(3); // 已完成
        order.setReceiveTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        orderMapper.updateById(order);

        return true;
    }

    /**
     * 获取订单详情
     * 
     * @param userId  用户ID
     * @param orderId 订单ID
     * @return 订单详情
     */
    @Override
    public OrderVO getOrderDetail(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.ORDER_NOT_EXIST);
        }
        return convertToVO(order);
    }

    /**
     * 获取订单列表
     * 
     * @param userId   用户ID
     * @param status   订单状态
     * @param pageNum  页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    @Override
    public PageResult<OrderVO> getOrderList(Long userId, Integer status, Integer pageNum, Integer pageSize) {
        log.info("获取订单列表，userId={}, status={}", userId, status);

        // 构建查询条件
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Order::getUserId, userId);
        if (status != null) {
            queryWrapper.eq(Order::getStatus, status);
        }
        queryWrapper.orderByDesc(Order::getCreateTime);

        // 分页查询
        Page<Order> page = new Page<>(pageNum, pageSize);
        Page<Order> result = orderMapper.selectPage(page, queryWrapper);

        // 转换为VO
        List<OrderVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, result.getTotal(), result.getSize(), result.getCurrent());
    }

    /**
     * 根据订单号获取订单
     * 
     * @param orderNo 订单号
     * @return 订单详情
     */
    @Override
    public OrderVO getOrderByOrderNo(String orderNo) {
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Order::getOrderNo, orderNo);
        Order order = orderMapper.selectOne(queryWrapper);
        return order != null ? convertToVO(order) : null;
    }

    /**
     * 生成订单号
     * 
     * 格式：年月日时分秒+4位随机数
     * 如：202401011200001234
     * 
     * @return 订单号
     */
    private String generateOrderNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String randomStr = IdUtil.randomUUID().substring(0, 4).toUpperCase();
        return dateStr + randomStr;
    }

    /**
     * 构建完整地址
     * 
     * @param address 地址实体
     * @return 完整地址
     */
    private String buildFullAddress(Address address) {
        StringBuilder sb = new StringBuilder();
        if (address.getProvince() != null) {
            sb.append(address.getProvince());
        }
        if (address.getCity() != null) {
            sb.append(address.getCity());
        }
        if (address.getDistrict() != null) {
            sb.append(address.getDistrict());
        }
        sb.append(address.getAddress());
        return sb.toString();
    }

    /**
     * 将订单实体转换为VO
     * 
     * @param order 订单实体
     * @return 订单VO
     */
    private OrderVO convertToVO(Order order) {
        OrderVO vo = new OrderVO();
        BeanUtils.copyProperties(order, vo);

        // 设置状态描述
        vo.setStatusDesc(getStatusDesc(order.getStatus()));

        // 查询订单商品
        LambdaQueryWrapper<OrderItem> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OrderItem::getOrderId, order.getId());
        List<OrderItem> orderItems = orderItemMapper.selectList(queryWrapper);

        List<OrderItemVO> itemVOList = orderItems.stream()
                .map(item -> {
                    OrderItemVO itemVO = new OrderItemVO();
                    BeanUtils.copyProperties(item, itemVO);
                    return itemVO;
                })
                .collect(Collectors.toList());
        vo.setItems(itemVOList);

        return vo;
    }

    /**
     * 获取订单状态描述
     * 
     * @param status 订单状态
     * @return 状态描述
     */
    private String getStatusDesc(Integer status) {
        switch (status) {
            case 0:
                return "待支付";
            case 1:
                return "待发货";
            case 2:
                return "待收货";
            case 3:
                return "已完成";
            case 4:
                return "已取消";
            case 5:
                return "已退款";
            default:
                return "未知状态";
        }
    }
}
