package com.securitytag.mall.service;

import com.securitytag.mall.dto.AddCartDTO;
import com.securitytag.mall.dto.UpdateCartDTO;
import com.securitytag.mall.vo.CartVO;

import java.util.List;

/**
 * ========================================
 * 购物车服务接口
 * ========================================
 * 
 * 功能概述：
 * 定义购物车相关的业务方法，包括：
 * - 添加商品到购物车
 * - 更新购物车商品数量
 * - 删除购物车商品
 * - 获取购物车列表
 * - 选中/取消选中商品
 * - 清空购物车
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
public interface CartService {

    /**
     * 添加商品到购物车
     * 
     * 如果商品已在购物车中，则增加数量。
     * 
     * @param userId    用户ID
     * @param dto       添加请求参数
     * @return 是否添加成功
     */
    boolean addToCart(Long userId, AddCartDTO dto);

    /**
     * 更新购物车商品数量
     * 
     * 如果数量为0，则删除该购物车项。
     * 
     * @param userId 用户ID
     * @param dto    更新请求参数
     * @return 是否更新成功
     */
    boolean updateCart(Long userId, UpdateCartDTO dto);

    /**
     * 删除购物车商品
     * 
     * @param userId 用户ID
     * @param cartId 购物车项ID
     * @return 是否删除成功
     */
    boolean deleteCart(Long userId, Long cartId);

    /**
     * 批量删除购物车商品
     * 
     * @param userId  用户ID
     * @param cartIds 购物车项ID列表
     * @return 是否删除成功
     */
    boolean batchDeleteCart(Long userId, List<Long> cartIds);

    /**
     * 获取购物车列表
     * 
     * @param userId 用户ID
     * @return 购物车信息
     */
    CartVO getCartList(Long userId);

    /**
     * 选中/取消选中购物车商品
     * 
     * @param userId   用户ID
     * @param cartId   购物车项ID
     * @param selected 是否选中
     * @return 是否操作成功
     */
    boolean selectCart(Long userId, Long cartId, Integer selected);

    /**
     * 全选/取消全选
     * 
     * @param userId   用户ID
     * @param selected 是否选中
     * @return 是否操作成功
     */
    boolean selectAll(Long userId, Integer selected);

    /**
     * 清空购物车
     * 
     * @param userId 用户ID
     * @return 是否清空成功
     */
    boolean clearCart(Long userId);

    /**
     * 获取购物车商品数量
     * 
     * @param userId 用户ID
     * @return 商品数量
     */
    Integer getCartCount(Long userId);
}
