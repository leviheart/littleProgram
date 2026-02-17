/**
 * ========================================
 * 防盗标签商城小程序 - 全局应用配置
 * ========================================
 * 
 * 功能概述：
 * 小程序的入口文件，负责初始化应用全局状态。
 * 包含用户登录状态检查、全局数据存储等功能。
 * 
 * 全局数据说明：
 * - userInfo: 用户信息对象
 * - token: JWT认证令牌
 * - isLogin: 登录状态标记
 * 
 * 生命周期说明：
 * - onLaunch: 小程序初始化时执行，检查登录状态
 * - onShow: 小程序显示时执行
 * - onHide: 小程序隐藏时执行
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */

// 引入工具类
const { request } = require('./utils/request')
const { checkLogin, login } = require('./utils/auth')

App({
  /**
   * 全局数据对象
   * 存储应用级别的共享数据
   */
  globalData: {
    userInfo: null,      // 用户信息对象
    token: null,         // JWT认证令牌
    isLogin: false,      // 登录状态标记
    cartCount: 0         // 购物车商品数量
  },

  /**
   * 小程序初始化生命周期
   * 在小程序启动时执行，用于检查登录状态
   */
  onLaunch() {
    console.log('小程序启动')
    
    // 检查登录状态
    this.checkLoginStatus()
    
    // 获取系统信息
    this.getSystemInfo()
  },

  /**
   * 小程序显示生命周期
   * 当小程序从后台进入前台显示时触发
   */
  onShow() {
    console.log('小程序显示')
    
    // 如果已登录，刷新购物车数量
    if (this.globalData.isLogin) {
      this.updateCartCount()
    }
  },

  /**
   * 小程序隐藏生命周期
   * 当小程序从前台进入后台时触发
   */
  onHide() {
    console.log('小程序隐藏')
  },

  /**
   * 检查登录状态
   * 从本地存储读取token，验证是否已登录
   */
  checkLoginStatus() {
    const token = wx.getStorageSync('token')
    const userInfo = wx.getStorageSync('userInfo')
    
    if (token && userInfo) {
      this.globalData.token = token
      this.globalData.userInfo = userInfo
      this.globalData.isLogin = true
      
      // 更新购物车数量
      this.updateCartCount()
    }
  },

  /**
   * 获取系统信息
   * 用于适配不同设备
   */
  getSystemInfo() {
    const systemInfo = wx.getSystemInfoSync()
    this.globalData.systemInfo = systemInfo
    this.globalData.statusBarHeight = systemInfo.statusBarHeight
    this.globalData.screenWidth = systemInfo.screenWidth
    this.globalData.screenHeight = systemInfo.screenHeight
  },

  /**
   * 更新购物车数量
   * 从服务器获取最新的购物车商品数量
   */
  updateCartCount() {
    if (!this.globalData.isLogin) {
      return
    }
    
    request({
      url: '/cart/count',
      method: 'GET'
    }).then(res => {
      if (res.code === 200) {
        this.globalData.cartCount = res.data || 0
        
        // 更新tabBar徽标
        if (res.data > 0) {
          wx.setTabBarBadge({
            index: 1,
            text: res.data > 99 ? '99+' : String(res.data)
          })
        } else {
          wx.removeTabBarBadge({
            index: 1
          })
        }
      }
    }).catch(err => {
      console.error('获取购物车数量失败', err)
    })
  },

  /**
   * 设置用户信息
   * 登录成功后调用，保存用户信息和token
   * 
   * @param {Object} data - 登录返回的数据
   */
  setUserInfo(data) {
    this.globalData.userInfo = {
      userId: data.userId,
      nickname: data.nickname,
      avatar: data.avatar,
      phone: data.phone
    }
    this.globalData.token = data.token
    this.globalData.isLogin = true
    
    // 保存到本地存储
    wx.setStorageSync('token', data.token)
    wx.setStorageSync('userInfo', this.globalData.userInfo)
    wx.setStorageSync('tokenExpire', data.tokenExpire)
    
    // 更新购物车数量
    this.updateCartCount()
  },

  /**
   * 清除用户信息
   * 退出登录时调用
   */
  clearUserInfo() {
    this.globalData.userInfo = null
    this.globalData.token = null
    this.globalData.isLogin = false
    this.globalData.cartCount = 0
    
    // 清除本地存储
    wx.removeStorageSync('token')
    wx.removeStorageSync('userInfo')
    wx.removeStorageSync('tokenExpire')
    
    // 清除tabBar徽标
    wx.removeTabBarBadge({
      index: 1
    })
  }
})
