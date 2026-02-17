/**
 * ========================================
 * 用户认证工具
 * ========================================
 * 
 * 功能概述：
 * 提供用户登录、退出登录、登录状态检查等功能。
 * 支持微信登录和手机号登录两种方式。
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */

const { post } = require('./request')

/**
 * 微信登录
 * 
 * 流程：
 * 1. 调用wx.login获取code
 * 2. 将code发送到后端换取token
 * 3. 保存用户信息到全局和本地存储
 * 
 * @returns {Promise}
 */
function wechatLogin() {
  return new Promise((resolve, reject) => {
    // 获取微信登录code
    wx.login({
      success: (loginRes) => {
        if (loginRes.code) {
          // 发送到后端进行登录
          post('/user/wechat-login', {
            code: loginRes.code
          }).then(res => {
            if (res.code === 200) {
              // 保存用户信息
              const app = getApp()
              app.setUserInfo(res.data)
              
              // 登录成功提示
              wx.showToast({
                title: '登录成功',
                icon: 'success'
              })
              
              resolve(res.data)
            } else {
              reject(res)
            }
          }).catch(err => {
            reject(err)
          })
        } else {
          wx.showToast({
            title: '微信登录失败',
            icon: 'none'
          })
          reject(new Error('微信登录失败'))
        }
      },
      fail: (err) => {
        wx.showToast({
          title: '微信登录失败',
          icon: 'none'
        })
        reject(err)
      }
    })
  })
}

/**
 * 手机号登录
 * 
 * @param {string} phone - 手机号
 * @param {string} code - 验证码
 * @returns {Promise}
 */
function phoneLogin(phone, code) {
  return new Promise((resolve, reject) => {
    post('/user/phone-login', {
      phone: phone,
      code: code
    }).then(res => {
      if (res.code === 200) {
        // 保存用户信息
        const app = getApp()
        app.setUserInfo(res.data)
        
        // 登录成功提示
        wx.showToast({
          title: '登录成功',
          icon: 'success'
        })
        
        resolve(res.data)
      } else {
        reject(res)
      }
    }).catch(err => {
      reject(err)
    })
  })
}

/**
 * 发送验证码
 * 
 * @param {string} phone - 手机号
 * @param {string} type - 验证码类型（login/register/reset）
 * @returns {Promise}
 */
function sendCode(phone, type = 'login') {
  return post('/user/send-code', {
    phone: phone,
    type: type
  })
}

/**
 * 检查是否已登录
 * 
 * @returns {boolean}
 */
function checkLogin() {
  const app = getApp()
  return app.globalData.isLogin
}

/**
 * 获取用户信息
 * 
 * @returns {Object|null}
 */
function getUserInfo() {
  const app = getApp()
  return app.globalData.userInfo
}

/**
 * 获取Token
 * 
 * @returns {string|null}
 */
function getToken() {
  const app = getApp()
  return app.globalData.token
}

/**
 * 退出登录
 * 
 * @returns {Promise}
 */
function logout() {
  return new Promise((resolve) => {
    // 清除用户信息
    const app = getApp()
    app.clearUserInfo()
    
    // 提示用户
    wx.showToast({
      title: '已退出登录',
      icon: 'success'
    })
    
    // 延迟跳转到我的页面
    setTimeout(() => {
      wx.switchTab({
        url: '/pages/mine/mine'
      })
      resolve()
    }, 1500)
  })
}

/**
 * 检查登录状态，未登录则跳转登录
 * 
 * @param {Function} callback - 登录后的回调函数
 */
function requireLogin(callback) {
  if (checkLogin()) {
    // 已登录，执行回调
    if (callback) {
      callback()
    }
  } else {
    // 未登录，显示登录提示
    wx.showModal({
      title: '提示',
      content: '该功能需要登录后使用，是否立即登录？',
      confirmText: '去登录',
      cancelText: '取消',
      success: (res) => {
        if (res.confirm) {
          // 跳转到我的页面进行登录
          wx.switchTab({
            url: '/pages/mine/mine'
          })
        }
      }
    })
  }
}

// 导出模块
module.exports = {
  wechatLogin,
  phoneLogin,
  sendCode,
  checkLogin,
  getUserInfo,
  getToken,
  logout,
  requireLogin
}
