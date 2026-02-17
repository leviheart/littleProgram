/**
 * ========================================
 * 商品详情页面逻辑
 * ========================================
 * 
 * 功能概述：
 * 展示商品详细信息，支持加入购物车和立即购买。
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */

const { get, post } = require('../../utils/request')
const { formatPrice, showSuccess, showError } = require('../../utils/util')
const { requireLogin } = require('../../utils/auth')

Page({
  data: {
    productId: null,
    product: null,
    quantity: 1,
    loading: true
  },

  onLoad(options) {
    this.setData({ productId: options.id })
    this.loadProductDetail()
  },

  async loadProductDetail() {
    try {
      const res = await get(`/product/detail/${this.data.productId}`)
      this.setData({
        product: res.data,
        loading: false
      })
      wx.setNavigationBarTitle({ title: res.data.name })
    } catch (error) {
      showError('加载商品失败')
      this.setData({ loading: false })
    }
  },

  onQuantityChange(e) {
    const type = e.currentTarget.dataset.type
    let quantity = this.data.quantity
    if (type === 'minus' && quantity > 1) {
      quantity--
    } else if (type === 'plus' && quantity < this.data.product.stock) {
      quantity++
    }
    this.setData({ quantity })
  },

  onInputQuantity(e) {
    let quantity = parseInt(e.detail.value) || 1
    if (quantity < 1) quantity = 1
    if (quantity > this.data.product.stock) quantity = this.data.product.stock
    this.setData({ quantity })
  },

  onAddToCart() {
    requireLogin(async () => {
      try {
        await post('/cart/add', {
          productId: this.data.productId,
          quantity: this.data.quantity
        })
        showSuccess('已加入购物车')
        getApp().updateCartCount()
      } catch (error) {
        showError(error.message || '加入购物车失败')
      }
    })
  },

  onBuyNow() {
    requireLogin(async () => {
      try {
        await post('/cart/add', {
          productId: this.data.productId,
          quantity: this.data.quantity
        })
        wx.switchTab({ url: '/pages/cart/cart' })
      } catch (error) {
        showError(error.message || '操作失败')
      }
    })
  }
})
