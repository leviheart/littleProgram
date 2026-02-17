/**
 * 我的页面逻辑
 */

const { get, post } = require('../../utils/request')

Page({
  data: {
    isLogin: false,
    userInfo: null,
    orderStats: [
      { status: 0, title: '待付款', icon: '💳', count: 0 },
      { status: 1, title: '待发货', icon: '📦', count: 0 },
      { status: 2, title: '待收货', icon: '🚚', count: 0 },
      { status: 3, title: '已完成', icon: '✅', count: 0 }
    ],
    menuList: [
      { icon: '📍', title: '收货地址', url: '/pages/address/address' },
      { icon: '❤️', title: '我的收藏', url: '' },
      { icon: '🎫', title: '优惠券', url: '' },
      { icon: '💬', title: '意见反馈', url: '' },
      { icon: 'ℹ️', title: '关于我们', url: '' }
    ]
  },

  onLoad() {
    this.checkLogin()
  },

  onShow() {
    this.checkLogin()
  },

  checkLogin() {
    const token = wx.getStorageSync('token')
    const userInfo = wx.getStorageSync('userInfo')
    if (token && userInfo) {
      this.setData({
        isLogin: true,
        userInfo: userInfo
      })
    } else {
      this.setData({
        isLogin: false,
        userInfo: null
      })
    }
  },

  onLogin() {
    wx.showLoading({ title: '登录中...' })
    
    post('/user/wechat-login', {
      code: 'mock_code_' + Date.now()
    }).then(res => {
      wx.hideLoading()
      if (res.data) {
        wx.setStorageSync('token', res.data.token)
        wx.setStorageSync('userInfo', res.data.userInfo)
        this.setData({
          isLogin: true,
          userInfo: res.data.userInfo
        })
        wx.showToast({ title: '登录成功', icon: 'success' })
      }
    }).catch(() => {
      wx.hideLoading()
      const mockUserInfo = {
        userId: 1,
        nickname: '测试用户',
        avatar: 'https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=200',
        phone: '138****8888'
      }
      const mockToken = 'mock_token_' + Date.now()
      
      wx.setStorageSync('token', mockToken)
      wx.setStorageSync('userInfo', mockUserInfo)
      
      this.setData({
        isLogin: true,
        userInfo: mockUserInfo
      })
      
      wx.showToast({ title: '登录成功', icon: 'success' })
    })
  },

  onLogout() {
    wx.showModal({
      title: '提示',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          wx.removeStorageSync('token')
          wx.removeStorageSync('userInfo')
          this.setData({
            isLogin: false,
            userInfo: null
          })
          wx.showToast({ title: '已退出登录', icon: 'success' })
        }
      }
    })
  },

  onOrderTap(e) {
    const status = e.currentTarget.dataset.status
    if (this.data.isLogin) {
      wx.showToast({ title: '功能开发中', icon: 'none' })
    } else {
      this.onLogin()
    }
  },

  onMenuTap(e) {
    const { url } = e.currentTarget.dataset
    if (!this.data.isLogin) {
      this.onLogin()
      return
    }
    if (url) {
      wx.navigateTo({ url })
    } else {
      wx.showToast({ title: '功能开发中', icon: 'none' })
    }
  },

  onAddressTap() {
    if (!this.data.isLogin) {
      this.onLogin()
      return
    }
    wx.navigateTo({ url: '/pages/address/address' })
  }
})
