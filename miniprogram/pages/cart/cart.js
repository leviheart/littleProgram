/**
 * 购物车页面逻辑
 */

const { get, post } = require('../../utils/request')

Page({
  data: {
    cartData: null,
    loading: true
  },

  onLoad() {
    this.loadCartData()
  },

  onShow() {
    this.loadCartData()
  },

  async loadCartData() {
    const token = wx.getStorageSync('token')
    if (!token) {
      this.setData({
        cartData: null,
        loading: false
      })
      return
    }
    
    this.setData({ loading: true })
    
    try {
      const res = await get('/cart/list')
      this.setData({
        cartData: res.data,
        loading: false
      })
    } catch (error) {
      console.error('加载购物车失败', error)
      this.setData({
        cartData: null,
        loading: false
      })
    }
  },

  onSelectItem(e) {
    const { cartId, selected } = e.currentTarget.dataset
    const items = this.data.cartData.items.map(item => {
      if (item.cartId === cartId) {
        return { ...item, selected: !selected }
      }
      return item
    })
    this.updateCartState(items)
  },

  onSelectAll() {
    const allSelected = !this.data.cartData.allSelected
    const items = this.data.cartData.items.map(item => ({
      ...item,
      selected: allSelected
    }))
    this.updateCartState(items)
  },

  updateCartState(items) {
    const selectedItems = items.filter(item => item.selected)
    const allSelected = items.length > 0 && selectedItems.length === items.length
    const selectedCount = selectedItems.reduce((sum, item) => sum + item.quantity, 0)
    const selectedAmount = selectedItems.reduce((sum, item) => sum + item.price * item.quantity, 0)
    
    this.setData({
      cartData: {
        ...this.data.cartData,
        items,
        allSelected,
        selectedCount,
        selectedAmount
      }
    })
  },

  onQuantityChange(e) {
    const { cartId, quantity, type } = e.currentTarget.dataset
    let newQuantity = type === 'plus' ? quantity + 1 : quantity - 1
    if (newQuantity < 1) newQuantity = 1
    
    const items = this.data.cartData.items.map(item => {
      if (item.cartId === cartId) {
        return { ...item, quantity: newQuantity }
      }
      return item
    })
    this.updateCartState(items)
  },

  onDeleteItem(e) {
    const { cartId } = e.currentTarget.dataset
    wx.showModal({
      title: '提示',
      content: '确定要删除这个商品吗？',
      success: (res) => {
        if (res.confirm) {
          const items = this.data.cartData.items.filter(item => item.cartId !== cartId)
          if (items.length === 0) {
            this.setData({ cartData: null })
          } else {
            this.updateCartState(items)
          }
        }
      }
    })
  },

  onSubmit() {
    const { cartData } = this.data
    if (!cartData || cartData.selectedCount === 0) {
      wx.showToast({ title: '请选择商品', icon: 'none' })
      return
    }
    wx.showToast({ title: '功能开发中', icon: 'none' })
  },

  goShopping() {
    wx.switchTab({ url: '/pages/index/index' })
  },

  onLogin() {
    wx.showToast({ title: '请先登录', icon: 'none' })
  }
})
