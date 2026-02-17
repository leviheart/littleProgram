/**
 * ========================================
 * 订单相关API
 * ========================================
 */
import request from '@/utils/request'

// 获取订单列表
export function getOrderList(params) {
  return request({
    url: '/admin/order/list',
    method: 'get',
    params
  })
}

// 获取订单详情
export function getOrderDetail(id) {
  return request({
    url: `/admin/order/${id}`,
    method: 'get'
  })
}

// 发货
export function shipOrder(id) {
  return request({
    url: `/admin/order/${id}/ship`,
    method: 'post'
  })
}

// 取消订单
export function cancelOrder(id) {
  return request({
    url: `/admin/order/${id}/cancel`,
    method: 'post'
  })
}
