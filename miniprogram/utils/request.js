/**
 * ========================================
 * 网络请求工具模块 (Request Utility)
 * ========================================
 * 
 * 【模块概述】
 * 本模块封装了微信小程序的网络请求功能，提供统一的API调用接口。
 * 
 * 【为什么需要封装】
 * 1. 统一处理请求头（如添加token）
 * 2. 统一处理响应（如错误提示）
 * 3. 统一处理加载状态
 * 4. 简化调用代码，提高可维护性
 * 
 * 【微信小程序网络请求说明】
 * 小程序使用wx.request()发起网络请求：
 * - 支持HTTP/HTTPS协议
 * - 域名需要在小程序后台配置（开发环境可勾选"不校验"）
 * - 请求方法是异步的，使用回调或Promise处理结果
 * 
 * 【Promise说明】
 * Promise是JavaScript异步编程的核心概念：
 * - 代表一个异步操作的最终结果
 * - 有三种状态：pending（进行中）、fulfilled（成功）、rejected（失败）
 * - 状态一旦改变就不可逆
 * 
 * 【模块导出说明】
 * module.exports: CommonJS模块导出语法
 * - 将对象暴露给外部使用
 * - 其他文件通过require()导入
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */

/**
 * API基础URL配置
 * 
 * 【const关键字说明】
 * const: 声明常量，值不可重新赋值
 * - 为什么用const：配置项不应该被修改
 * - 与let的区别：let声明的变量可以重新赋值
 * 
 * 【开发环境配置】
 * 本地开发使用localhost
 * 生产环境需要修改为实际服务器地址
 */
const BASE_URL = 'http://localhost:9090/api'

/**
 * 请求超时时间（毫秒）
 * 超过这个时间请求会自动取消
 */
const TIMEOUT = 30000

/**
 * ========================================
 * 核心请求函数
 * ========================================
 * 
 * 【函数参数说明】
 * @param {string} url - 请求路径（不含基础URL）
 * @param {object} data - 请求参数
 * @param {object} options - 配置选项
 * @returns {Promise} - 返回Promise对象
 * 
 * 【Promise构造函数说明】
 * new Promise((resolve, reject) => {...})
 * - resolve: 成功回调，调用后Promise状态变为fulfilled
 * - reject: 失败回调，调用后Promise状态变为rejected
 * 
 * 【为什么返回Promise】
 * 1. 支持链式调用：request().then().catch()
 * 2. 支持async/await语法
 * 3. 统一异步处理方式
 */
function request(url, method, data = {}, options = {}) {
    /**
     * 返回Promise对象
     * 
     * Promise是异步编程的核心，代表一个未来才会知道结果的操作
     * 调用者可以通过.then()和.catch()处理结果
     */
    return new Promise((resolve, reject) => {
        /**
         * 显示加载提示
         * 
         * 【options.showLoading说明】
         * options.showLoading !== false
         * - 如果options.showLoading是undefined，结果为true（显示）
         * - 如果options.showLoading是true，结果为true（显示）
         * - 如果options.showLoading是false，结果为false（不显示）
         * 
         * 【逻辑运算符说明】
         * !==: 严格不等于，比较值和类型
         * 为什么用严格比较：避免类型转换带来的意外结果
         */
        if (options.showLoading !== false) {
            /**
             * wx.showLoading(): 显示加载提示框
             * - title: 提示文字
             * - mask: 是否显示透明蒙层（防止触摸穿透）
             */
            wx.showLoading({
                title: '加载中...',
                mask: true
            })
        }

        /**
         * 获取本地存储的token
         * 
         * wx.getStorageSync(): 同步获取本地缓存
         * - 参数：缓存的key
         * - 返回：缓存的数据，不存在则返回空字符串
         * 
         * 【同步vs异步说明】
         * - Sync后缀：同步方法，阻塞执行，直接返回结果
         * - 无Sync后缀：异步方法，需要回调或Promise
         * 
         * 为什么用同步：token获取通常很快，且后续代码依赖它
         */
        const token = wx.getStorageSync('token')

        /**
         * 发起网络请求
         * 
         * wx.request(): 微信小程序网络请求API
         * - url: 请求地址
         * - method: 请求方法（GET/POST/PUT/DELETE）
         * - data: 请求数据
         * - header: 请求头
         * - timeout: 超时时间
         * - success: 成功回调
         * - fail: 失败回调
         * - complete: 完成回调（无论成功失败都执行）
         */
        wx.request({
            /**
             * 完整URL
             * 模板字符串：`${BASE_URL}${url}`
             * - 使用反引号``包裹
             * - ${}中可以写表达式
             * - 自动拼接字符串
             */
            url: `${BASE_URL}${url}`,
            
            /**
             * 请求方法
             * 转换为大写，确保格式统一
             */
            method: method.toUpperCase(),
            
            /**
             * 请求数据
             * - GET请求：data会拼接到URL后面
             * - POST请求：data放在请求体中
             */
            data: data,
            
            /**
             * 请求头
             * 
             * 【对象展开运算符说明】
             * {...obj}: 展开对象的所有属性
             * 常用于对象合并和复制
             * 
             * 【Content-Type说明】
             * application/json: 请求体是JSON格式
             * 这是最常用的RESTful API数据格式
             */
            header: {
                'Content-Type': 'application/json',
                // 如果有token，添加到请求头
                // 短路运算：token && 'Bearer ' + token
                // 如果token存在，返回'Bearer xxx'
                // 如果token不存在，返回undefined（不会添加这个属性）
                'Authorization': token ? `Bearer ${token}` : ''
            },
            
            /**
             * 超时时间
             * 超过这个时间请求会自动取消
             */
            timeout: TIMEOUT,
            
            /**
             * 请求成功回调
             * 
             * 【HTTP状态码说明】
             * - 2xx: 成功
             * - 3xx: 重定向
             * - 4xx: 客户端错误（401未授权，404未找到）
             * - 5xx: 服务器错误
             * 
             * 【注意】
             * wx.request的success回调在HTTP状态码为2xx时触发
             * 业务错误（如code=500）也会进入success回调
             * 所以需要在success中判断业务状态码
             */
            success(res) {
                /**
                 * 隐藏加载提示
                 * wx.hideLoading(): 隐藏加载提示框
                 */
                if (options.showLoading !== false) {
                    wx.hideLoading()
                }

                /**
                 * 判断HTTP状态码
                 * 200表示请求成功
                 */
                if (res.statusCode === 200) {
                    /**
                     * 判断业务状态码
                     * 后端返回格式：{ code: 200, message: 'xxx', data: {...} }
                     * code为200表示业务成功
                     */
                    if (res.data.code === 200) {
                        /**
                         * resolve(): 将Promise状态改为成功
                         * 参数会传递给.then()的回调函数
                         */
                        resolve(res.data)
                    } else {
                        /**
                         * 业务错误处理
                         * 显示错误提示，并reject Promise
                         */
                        wx.showToast({
                            title: res.data.message || '请求失败',
                            icon: 'none'
                        })
                        reject(res.data)
                    }
                } else if (res.statusCode === 401) {
                    /**
                     * 未授权处理
                     * token过期或无效，清除本地存储并跳转登录
                     */
                    wx.removeStorageSync('token')
                    wx.removeStorageSync('userInfo')
                    wx.showToast({
                        title: '请先登录',
                        icon: 'none'
                    })
                    reject(res)
                } else {
                    /**
                     * 其他HTTP错误
                     */
                    wx.showToast({
                        title: '网络错误',
                        icon: 'none'
                    })
                    reject(res)
                }
            },
            
            /**
             * 请求失败回调
             * 网络错误、超时等情况会触发
             */
            fail(err) {
                if (options.showLoading !== false) {
                    wx.hideLoading()
                }
                
                wx.showToast({
                    title: '网络连接失败',
                    icon: 'none'
                })
                
                reject(err)
            }
        })
    })
}

/**
 * ========================================
 * GET请求方法
 * ========================================
 * 
 * 【函数定义说明】
 * function get(url, data, options): 定义一个名为get的函数
 * 
 * 【参数默认值说明】
 * data = {}: 如果调用时不传data参数，默认使用空对象
 * options = {}: 如果调用时不传options参数，默认使用空对象
 * 
 * 【箭头函数说明】
 * (url, data, options) => {...}
 * 箭头函数是ES6语法，更简洁的函数写法
 * 
 * 【使用示例】
 * get('/product/list', { pageNum: 1, pageSize: 10 })
 *   .then(res => console.log(res))
 *   .catch(err => console.error(err))
 */
function get(url, data = {}, options = {}) {
    /**
     * 调用request函数发起GET请求
     * 
     * return: 返回Promise对象
     * 这样调用者可以使用.then()和.catch()
     */
    return request(url, 'GET', data, options)
}

/**
 * ========================================
 * POST请求方法
 * ========================================
 * 
 * POST请求通常用于创建资源或提交数据
 * 数据放在请求体中，不会显示在URL中
 * 
 * 【使用示例】
 * post('/cart/add', { productId: 1, quantity: 2 })
 *   .then(res => console.log('添加成功'))
 */
function post(url, data = {}, options = {}) {
    return request(url, 'POST', data, options)
}

/**
 * ========================================
 * PUT请求方法
 * ========================================
 * 
 * PUT请求通常用于更新资源
 * 
 * 【使用示例】
 * put('/cart/update', { cartId: 1, quantity: 3 })
 */
function put(url, data = {}, options = {}) {
    return request(url, 'PUT', data, options)
}

/**
 * ========================================
 * DELETE请求方法
 * ========================================
 * 
 * DELETE请求用于删除资源
 * 
 * 【使用示例】
 * del('/cart/123')
 */
function del(url, data = {}, options = {}) {
    return request(url, 'DELETE', data, options)
}

/**
 * ========================================
 * 模块导出
 * ========================================
 * 
 * 【module.exports说明】
 * CommonJS模块导出语法
 * 将函数暴露给外部使用
 * 
 * 【导出对象说明】
 * 导出一个对象，包含四个方法：
 * - get: GET请求
 * - post: POST请求
 * - put: PUT请求
 * - del: DELETE请求
 * 
 * 【使用方式】
 * const { get, post } = require('../../utils/request')
 * 
 * 或者：
 * const request = require('../../utils/request')
 * request.get('/api/xxx')
 */
module.exports = {
    get,
    post,
    put,
    del
}
