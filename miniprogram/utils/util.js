/**
 * ========================================
 * 通用工具函数
 * ========================================
 * 
 * 功能概述：
 * 提供常用的工具函数，如格式化、验证等。
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */

/**
 * 格式化价格
 * 将数字转换为价格字符串，保留两位小数
 * 
 * @param {number} price - 价格数值
 * @returns {string} 格式化后的价格字符串
 */
function formatPrice(price) {
  if (price === null || price === undefined) {
    return '0.00'
  }
  return Number(price).toFixed(2)
}

/**
 * 格式化日期时间
 * 
 * @param {string|Date} datetime - 日期时间
 * @param {string} format - 格式（默认：YYYY-MM-DD HH:mm:ss）
 * @returns {string} 格式化后的日期时间字符串
 */
function formatDateTime(datetime, format = 'YYYY-MM-DD HH:mm:ss') {
  if (!datetime) {
    return ''
  }
  
  const date = new Date(datetime)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  
  return format
    .replace('YYYY', year)
    .replace('MM', month)
    .replace('DD', day)
    .replace('HH', hours)
    .replace('mm', minutes)
    .replace('ss', seconds)
}

/**
 * 格式化手机号
 * 隐藏中间4位
 * 
 * @param {string} phone - 手机号
 * @returns {string} 格式化后的手机号
 */
function formatPhone(phone) {
  if (!phone || phone.length !== 11) {
    return phone
  }
  return phone.substring(0, 3) + '****' + phone.substring(7)
}

/**
 * 验证手机号
 * 
 * @param {string} phone - 手机号
 * @returns {boolean} 是否有效
 */
function isValidPhone(phone) {
  return /^1[3-9]\d{9}$/.test(phone)
}

/**
 * 验证验证码
 * 
 * @param {string} code - 验证码
 * @returns {boolean} 是否有效
 */
function isValidCode(code) {
  return /^\d{6}$/.test(code)
}

/**
 * 防抖函数
 * 
 * @param {Function} fn - 要执行的函数
 * @param {number} delay - 延迟时间（毫秒）
 * @returns {Function}
 */
function debounce(fn, delay = 300) {
  let timer = null
  return function(...args) {
    if (timer) {
      clearTimeout(timer)
    }
    timer = setTimeout(() => {
      fn.apply(this, args)
    }, delay)
  }
}

/**
 * 节流函数
 * 
 * @param {Function} fn - 要执行的函数
 * @param {number} interval - 间隔时间（毫秒）
 * @returns {Function}
 */
function throttle(fn, interval = 300) {
  let lastTime = 0
  return function(...args) {
    const now = Date.now()
    if (now - lastTime >= interval) {
      lastTime = now
      fn.apply(this, args)
    }
  }
}

/**
 * 深拷贝
 * 
 * @param {Object} obj - 要拷贝的对象
 * @returns {Object} 拷贝后的对象
 */
function deepClone(obj) {
  if (obj === null || typeof obj !== 'object') {
    return obj
  }
  
  if (obj instanceof Date) {
    return new Date(obj)
  }
  
  if (obj instanceof Array) {
    return obj.map(item => deepClone(item))
  }
  
  const clone = {}
  for (const key in obj) {
    if (obj.hasOwnProperty(key)) {
      clone[key] = deepClone(obj[key])
    }
  }
  return clone
}

/**
 * 获取订单状态描述
 * 
 * @param {number} status - 订单状态码
 * @returns {string} 状态描述
 */
function getOrderStatusDesc(status) {
  const statusMap = {
    0: '待支付',
    1: '待发货',
    2: '待收货',
    3: '已完成',
    4: '已取消',
    5: '已退款'
  }
  return statusMap[status] || '未知状态'
}

/**
 * 获取订单状态颜色
 * 
 * @param {number} status - 订单状态码
 * @returns {string} 颜色值
 */
function getOrderStatusColor(status) {
  const colorMap = {
    0: '#ff4d4f',  // 待支付 - 红色
    1: '#1890ff',  // 待发货 - 蓝色
    2: '#1890ff',  // 待收货 - 蓝色
    3: '#52c41a',  // 已完成 - 绿色
    4: '#999999',  // 已取消 - 灰色
    5: '#999999'   // 已退款 - 灰色
  }
  return colorMap[status] || '#999999'
}

/**
 * 显示成功提示
 * 
 * @param {string} title - 提示文字
 */
function showSuccess(title) {
  wx.showToast({
    title: title,
    icon: 'success',
    duration: 2000
  })
}

/**
 * 显示错误提示
 * 
 * @param {string} title - 提示文字
 */
function showError(title) {
  wx.showToast({
    title: title,
    icon: 'none',
    duration: 2000
  })
}

/**
 * 显示加载提示
 * 
 * @param {string} title - 提示文字
 */
function showLoading(title = '加载中...') {
  wx.showLoading({
    title: title,
    mask: true
  })
}

/**
 * 隐藏加载提示
 */
function hideLoading() {
  wx.hideLoading()
}

/**
 * 显示确认对话框
 * 
 * @param {string} title - 标题
 * @param {string} content - 内容
 * @returns {Promise}
 */
function showConfirm(title, content) {
  return new Promise((resolve, reject) => {
    wx.showModal({
      title: title,
      content: content,
      success: (res) => {
        if (res.confirm) {
          resolve(true)
        } else {
          resolve(false)
        }
      },
      fail: reject
    })
  })
}

/**
 * 页面跳转
 * 
 * @param {string} url - 页面路径
 * @param {Object} params - 页面参数
 */
function navigateTo(url, params = {}) {
  // 构建URL参数
  const queryString = Object.keys(params)
    .map(key => `${key}=${encodeURIComponent(params[key])}`)
    .join('&')
  
  const fullUrl = queryString ? `${url}?${queryString}` : url
  
  wx.navigateTo({
    url: fullUrl,
    fail: () => {
      // 如果navigateTo失败，尝试switchTab
      wx.switchTab({
        url: fullUrl
      })
    }
  })
}

/**
 * 返回上一页
 * 
 * @param {number} delta - 返回的页面数
 */
function navigateBack(delta = 1) {
  wx.navigateBack({
    delta: delta
  })
}

// 导出模块
module.exports = {
  formatPrice,
  formatDateTime,
  formatPhone,
  isValidPhone,
  isValidCode,
  debounce,
  throttle,
  deepClone,
  getOrderStatusDesc,
  getOrderStatusColor,
  showSuccess,
  showError,
  showLoading,
  hideLoading,
  showConfirm,
  navigateTo,
  navigateBack
}
