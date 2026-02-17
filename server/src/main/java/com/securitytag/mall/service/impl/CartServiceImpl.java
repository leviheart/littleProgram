package com.securitytag.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.securitytag.mall.common.ResultCode;
import com.securitytag.mall.dto.AddCartDTO;
import com.securitytag.mall.dto.UpdateCartDTO;
import com.securitytag.mall.entity.Cart;
import com.securitytag.mall.entity.Product;
import com.securitytag.mall.exception.BusinessException;
import com.securitytag.mall.mapper.CartMapper;
import com.securitytag.mall.mapper.ProductMapper;
import com.securitytag.mall.service.CartService;
import com.securitytag.mall.vo.CartItemVO;
import com.securitytag.mall.vo.CartVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ========================================
 * 购物车服务实现类
 * ========================================
 * 
 * 功能概述：
 * 实现购物车相关的业务逻辑。
 * 
 * 业务规则：
 * 1. 同一商品只能有一条购物车记录，数量累加
 * 2. 购物车商品数量不能超过库存
 * 3. 商品下架后购物车中不显示
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
@Slf4j
@Service
public class CartServiceImpl implements CartService {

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
     * 添加商品到购物车
     * 
     * 实现流程：
     * 1. 检查商品是否存在且上架
     * 2. 检查库存是否充足
     * 3. 查询购物车是否已有该商品
     * 4. 有则更新数量，无则新增记录
     * 
     * @param userId 用户ID
     * @param dto    添加请求参数
     * @return 是否添加成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addToCart(Long userId, AddCartDTO dto) {
        log.info("添加商品到购物车，userId={}, productId={}, quantity={}", 
                userId, dto.getProductId(), dto.getQuantity());

        // 1. 检查商品是否存在且上架
        Product product = productMapper.selectById(dto.getProductId());
        if (product == null) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_EXIST);
        }
        if (product.getStatus() != 1) {
            throw new BusinessException(ResultCode.PRODUCT_OFF_SHELF);
        }

        // 2. 检查库存是否充足
        if (product.getStock() < dto.getQuantity()) {
            throw new BusinessException(ResultCode.PRODUCT_STOCK_NOT_ENOUGH);
        }

        // 3. 查询购物车是否已有该商品
        LambdaQueryWrapper<Cart> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Cart::getUserId, userId)
                .eq(Cart::getProductId, dto.getProductId());
        Cart existCart = cartMapper.selectOne(queryWrapper);

        if (existCart != null) {
            // 4. 已存在则更新数量
            int newQuantity = existCart.getQuantity() + dto.getQuantity();
            // 检查更新后的数量是否超过库存
            if (newQuantity > product.getStock()) {
                throw new BusinessException(ResultCode.PRODUCT_STOCK_NOT_ENOUGH, 
                        "购物车中已有该商品" + existCart.getQuantity() + "件，库存不足");
            }
            existCart.setQuantity(newQuantity);
            return cartMapper.updateById(existCart) > 0;
        } else {
            // 5. 不存在则新增记录
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setProductId(dto.getProductId());
            cart.setQuantity(dto.getQuantity());
            cart.setSelected(1); // 默认选中
            return cartMapper.insert(cart) > 0;
        }
    }

    /**
     * 更新购物车商品数量
     * 
     * @param userId 用户ID
     * @param dto    更新请求参数
     * @return 是否更新成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateCart(Long userId, UpdateCartDTO dto) {
        log.info("更新购物车，userId={}, cartId={}, quantity={}", 
                userId, dto.getCartId(), dto.getQuantity());

        // 查询购物车项
        Cart cart = cartMapper.selectById(dto.getCartId());
        if (cart == null || !cart.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.CART_ITEM_NOT_EXIST);
        }

        // 数量为0则删除
        if (dto.getQuantity() == 0) {
            return cartMapper.deleteById(dto.getCartId()) > 0;
        }

        // 检查库存
        Product product = productMapper.selectById(cart.getProductId());
        if (product == null) {
            throw new BusinessException(ResultCode.PRODUCT_NOT_EXIST);
        }
        if (dto.getQuantity() > product.getStock()) {
            throw new BusinessException(ResultCode.PRODUCT_STOCK_NOT_ENOUGH);
        }

        // 更新数量
        cart.setQuantity(dto.getQuantity());
        return cartMapper.updateById(cart) > 0;
    }

    /**
     * 删除购物车商品
     * 
     * @param userId 用户ID
     * @param cartId 购物车项ID
     * @return 是否删除成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteCart(Long userId, Long cartId) {
        log.info("删除购物车商品，userId={}, cartId={}", userId, cartId);

        // 检查购物车项是否属于当前用户
        Cart cart = cartMapper.selectById(cartId);
        if (cart == null || !cart.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.CART_ITEM_NOT_EXIST);
        }

        return cartMapper.deleteById(cartId) > 0;
    }

    /**
     * 批量删除购物车商品
     * 
     * @param userId  用户ID
     * @param cartIds 购物车项ID列表
     * @return 是否删除成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchDeleteCart(Long userId, List<Long> cartIds) {
        log.info("批量删除购物车商品，userId={}, cartIds={}", userId, cartIds);

        if (cartIds == null || cartIds.isEmpty()) {
            return true;
        }

        // 删除指定购物车项（只删除属于当前用户的）
        LambdaQueryWrapper<Cart> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Cart::getUserId, userId)
                .in(Cart::getId, cartIds);
        return cartMapper.delete(queryWrapper) > 0;
    }

    /**
     * 获取购物车列表
     * 
     * @param userId 用户ID
     * @return 购物车信息
     */
    @Override
    public CartVO getCartList(Long userId) {
        log.info("获取购物车列表，userId={}", userId);

        // 查询用户的购物车记录
        LambdaQueryWrapper<Cart> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Cart::getUserId, userId)
                .orderByDesc(Cart::getCreateTime);
        List<Cart> cartList = cartMapper.selectList(queryWrapper);

        // 构建购物车项VO列表
        List<CartItemVO> items = new ArrayList<>();
        for (Cart cart : cartList) {
            Product product = productMapper.selectById(cart.getProductId());
            // 商品不存在或已下架则跳过
            if (product == null || product.getStatus() != 1) {
                continue;
            }
            
            CartItemVO item = new CartItemVO();
            item.setCartId(cart.getId());
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setProductImage(product.getMainImage());
            item.setPrice(product.getPrice());
            item.setQuantity(cart.getQuantity());
            item.setSubtotal(product.getPrice().multiply(new BigDecimal(cart.getQuantity())));
            item.setStock(product.getStock());
            item.setProductStatus(product.getStatus());
            item.setSelected(cart.getSelected());
            item.setUnit(product.getUnit());
            items.add(item);
        }

        // 构建购物车VO
        CartVO cartVO = new CartVO();
        cartVO.setItems(items);
        
        // 计算汇总信息
        int totalCount = 0;
        int selectedCount = 0;
        BigDecimal selectedAmount = BigDecimal.ZERO;
        boolean allSelected = true;
        
        for (CartItemVO item : items) {
            totalCount += item.getQuantity();
            if (item.getSelected() == 1) {
                selectedCount += item.getQuantity();
                selectedAmount = selectedAmount.add(item.getSubtotal());
            } else {
                allSelected = false;
            }
        }
        
        cartVO.setTotalCount(totalCount);
        cartVO.setSelectedCount(selectedCount);
        cartVO.setSelectedAmount(selectedAmount);
        cartVO.setAllSelected(allSelected && !items.isEmpty());

        return cartVO;
    }

    /**
     * 选中/取消选中购物车商品
     * 
     * @param userId   用户ID
     * @param cartId   购物车项ID
     * @param selected 是否选中
     * @return 是否操作成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean selectCart(Long userId, Long cartId, Integer selected) {
        log.info("选中/取消选中购物车商品，userId={}, cartId={}, selected={}", 
                userId, cartId, selected);

        // 检查购物车项是否属于当前用户
        Cart cart = cartMapper.selectById(cartId);
        if (cart == null || !cart.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.CART_ITEM_NOT_EXIST);
        }

        // 更新选中状态
        LambdaUpdateWrapper<Cart> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Cart::getId, cartId)
                .set(Cart::getSelected, selected);
        return cartMapper.update(null, updateWrapper) > 0;
    }

    /**
     * 全选/取消全选
     * 
     * @param userId   用户ID
     * @param selected 是否选中
     * @return 是否操作成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean selectAll(Long userId, Integer selected) {
        log.info("全选/取消全选，userId={}, selected={}", userId, selected);

        LambdaUpdateWrapper<Cart> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Cart::getUserId, userId)
                .set(Cart::getSelected, selected);
        return cartMapper.update(null, updateWrapper) > 0;
    }

    /**
     * 清空购物车
     * 
     * @param userId 用户ID
     * @return 是否清空成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean clearCart(Long userId) {
        log.info("清空购物车，userId={}", userId);

        LambdaQueryWrapper<Cart> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Cart::getUserId, userId);
        return cartMapper.delete(queryWrapper) >= 0;
    }

    /**
     * 获取购物车商品数量
     * 
     * @param userId 用户ID
     * @return 商品数量
     */
    @Override
    public Integer getCartCount(Long userId) {
        LambdaQueryWrapper<Cart> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Cart::getUserId, userId);
        Long count = cartMapper.selectCount(queryWrapper);
        return count.intValue();
    }
}
