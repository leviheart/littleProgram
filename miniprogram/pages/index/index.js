/**
 * ========================================
 * 首页页面逻辑 (Index Page)
 * ========================================
 * 
 * 【模块概述】
 * 首页是小程序的入口页面，展示商品分类、热销商品、推荐商品等内容。
 * 
 * 【微信小程序生命周期说明】
 * 小程序页面有固定的生命周期函数，由微信框架自动调用：
 * 
 * ┌─────────────────────────────────────────────────────────┐
 * │ 生命周期函数          │ 调用时机                         │
 * ├─────────────────────────────────────────────────────────┤
 * │ onLoad(options)      │ 页面加载时（只调用一次）         │
 * │ onShow()             │ 页面显示时（每次都调用）         │
 * │ onReady()            │ 页面初次渲染完成时               │
 * │ onHide()             │ 页面隐藏时                       │
 * │ onUnload()           │ 页面卸载时                       │
 * │ onPullDownRefresh()  │ 用户下拉刷新时                   │
 * │ onReachBottom()      │ 页面触底时（上拉加载更多）       │
 * └─────────────────────────────────────────────────────────┘
 * 
 * 【数据绑定说明】
 * 小程序使用MVVM模式，data对象中的数据会自动绑定到WXML模板：
 * - this.data.xxx: 读取数据
 * - this.setData({ xxx: value }): 更新数据，会触发视图更新
 * 
 * 【require关键字说明】
 * require(): CommonJS模块导入语法
 * - 用于导入其他JavaScript模块
 * - 参数是相对路径，以当前文件位置为基准
 * - 返回被导入模块的exports对象
 * 
 * 【async/await关键字说明】
 * async: 声明异步函数
 * - async函数总是返回Promise
 * - 可以在async函数内使用await
 * 
 * await: 等待Promise完成
 * - 只能在async函数内使用
 * - 暂停函数执行，等待Promise完成
 * - 获取Promise的resolve值
 * 
 * 为什么用async/await：
 * - 让异步代码看起来像同步代码
 * - 避免回调地狱（多层嵌套的回调函数）
 * - 配合try-catch进行错误处理
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */

// ==================== 模块导入 ====================

/**
 * 导入网络请求工具模块
 * 
 * require(): CommonJS模块导入函数
 * - 参数：模块的相对路径
 * - 返回：模块导出的对象
 * 
 * 解构赋值：const { get } = require(...)
 * - 从导入的对象中提取get方法
 * - 等价于：const request = require(...); const get = request.get;
 * 
 * 为什么用解构赋值：
 * - 只导入需要的方法，减少命名空间污染
 * - 代码更简洁，可读性更好
 */
const { get } = require('../../utils/request')

/**
 * Page()函数：注册小程序页面
 * 
 * Page()是微信小程序框架提供的全局函数，用于注册一个页面。
 * 参数是一个对象，包含：
 * - data: 页面的初始数据
 * - 生命周期函数: onLoad, onShow等
 * - 事件处理函数: 用户点击、滑动等事件的处理函数
 * - 自定义方法: 页面内部使用的函数
 */
Page({
    /**
     * ====================
     * 页面数据
     * ====================
     * 
     * data对象是小程序的数据模型：
     * - data中的数据会自动绑定到WXML模板
     * - 使用this.data.xxx读取数据
     * - 使用this.setData({ xxx: value })更新数据
     * 
     * 【为什么数据要定义在data中】
     * 小程序使用MVVM（Model-View-ViewModel）架构：
     * - Model: data对象
     * - View: WXML模板
     * - ViewModel: 小程序框架（自动完成数据绑定）
     * 
     * 当调用setData更新数据时，框架会自动更新视图。
     */
    data: {
        /**
         * 搜索关键词
         * 用于搜索框的双向绑定（虽然小程序没有真正的双向绑定）
         */
        searchKeyword: '',
        
        /**
         * 轮播图数据
         * 
         * 【数组说明】
         * []: 空数组字面量
         * 数组是JavaScript中最常用的数据结构之一
         * 
         * 【对象说明】
         * {}: 对象字面量
         * 对象是键值对的集合
         * 
         * 【为什么预先定义数据】
         * 1. 页面初次渲染时不会出现空白
         * 2. 数据结构清晰，便于维护
         */
        banners: [
            { id: 1, image: 'https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=800', title: '智能防盗解决方案' },
            { id: 2, image: 'https://images.unsplash.com/photo-1563013544-824ae1b704d3?w=800', title: 'RFID技术领先' },
            { id: 3, image: 'https://images.unsplash.com/photo-1558346490-a72e53ae2d4f?w=800', title: '品质保障' }
        ],
        
        /**
         * 分类列表
         * 初始为空数组，从后端API获取数据后填充
         */
        categories: [],
        
        /**
         * 热销商品列表
         * 用于首页"热销爆款"区域展示
         */
        hotProducts: [],
        
        /**
         * 推荐商品列表
         * 用于首页"为你推荐"区域展示
         */
        recommendProducts: [],
        
        /**
         * 加载状态
         * 用于控制页面加载动画的显示
         * true: 显示加载中
         * false: 隐藏加载中
         */
        loading: true
    },

    /**
     * ====================
     * 生命周期函数：页面加载
     * ====================
     * 
     * onLoad(options)
     * - 页面加载时调用，只会调用一次
     * - options: 页面参数，从其他页面跳转时传递
     * 
     * 【应用场景】
     * - 初始化页面数据
     * - 获取URL参数
     * - 调用API获取数据
     */
    onLoad() {
        // 页面加载时获取数据
        this.loadPageData()
    },

    /**
     * 生命周期函数：页面显示
     * 
     * onShow()
     * - 页面显示时调用，每次显示都会调用
     * - 包括从其他页面返回时
     * 
     * 【onLoad vs onShow】
     * - onLoad: 只在页面创建时调用一次
     * - onShow: 每次页面显示都调用
     * 
     * 【应用场景】
     * - 刷新购物车角标
     * - 更新用户登录状态
     */
    onShow() {
        // 调用更新购物车角标
        this.updateCartCount()
    },

    /**
     * 生命周期函数：下拉刷新
     * 
     * onPullDownRefresh()
     * - 用户下拉页面时触发
     * - 需要在app.json中配置 "enablePullDownRefresh": true
     * 
     * 【使用说明】
     * 1. 调用API获取最新数据
     * 2. 数据加载完成后调用wx.stopPullDownRefresh()停止刷新动画
     */
    onPullDownRefresh() {
        // 重新加载数据，完成后停止刷新动画
        this.loadPageData().then(() => {
            // wx.stopPullDownRefresh(): 停止下拉刷新动画
            // 必须调用，否则刷新动画会一直转
            wx.stopPullDownRefresh()
        })
    },

    /**
     * ====================
     * 加载页面数据
     * ====================
     * 
     * 【async关键字说明】
     * async: 声明这是一个异步函数
     * - async函数总是返回Promise
     * - 可以在函数内使用await
     * 
     * 【为什么用异步函数】
     * 网络请求是异步操作，使用async/await可以让代码更清晰：
     * 
     * 传统回调方式：
     * get('/api', function(res) {
     *   get('/api2', function(res2) {
     *     // 回调地狱
     *   })
     * })
     * 
     * async/await方式：
     * const res = await get('/api')
     * const res2 = await get('/api2')
     */
    async loadPageData() {
        // 显示加载状态
        // this.setData(): 更新data中的数据，触发视图更新
        // 参数是一个对象，包含要更新的字段
        this.setData({ loading: true })
        
        try {
            /**
             * Promise.all(): 并行执行多个Promise
             * 
             * 【参数说明】
             * 接收一个Promise数组，返回一个新的Promise
             * 
             * 【返回值说明】
             * 当所有Promise都resolve时，返回结果数组
             * 结果数组的顺序与传入的Promise数组顺序一致
             * 
             * 【为什么用Promise.all】
             * 分类、热销、推荐三个接口互不依赖，可以并行请求
             * 并行请求比串行请求更快（总时间 = 最慢的那个）
             * 
             * 【catch说明】
             * .catch(() => null): 捕获错误并返回null
             * 这样即使某个接口失败，也不会影响其他接口
             */
            const [categoriesRes, hotRes, recommendRes] = await Promise.all([
                get('/category/list').catch(() => null),
                get('/product/hot', { limit: 6 }).catch(() => null),
                get('/product/recommend', { limit: 6 }).catch(() => null)
            ])
            
            /**
             * 更新页面数据
             * 
             * 【数据判断说明】
             * categoriesRes && categoriesRes.data
             * - 先判断categoriesRes是否存在（请求是否成功）
             * - 再判断data是否存在（是否有数据）
             * - 如果都存在，使用API数据
             * - 否则使用空数组
             * 
             * 【逻辑或运算符 ||】
             * categoriesRes && categoriesRes.data || []
             * - 如果左边为真值，返回左边
             * - 如果左边为假值，返回右边的[]
             */
            this.setData({
                categories: (categoriesRes && categoriesRes.data) ? categoriesRes.data : [],
                hotProducts: (hotRes && hotRes.data) ? hotRes.data : [],
                recommendProducts: (recommendRes && recommendRes.data) ? recommendRes.data : [],
                loading: false
            })
        } catch (error) {
            // console.error(): 输出错误日志
            // 在开发阶段用于调试，生产环境可以上报错误
            console.error('加载首页数据失败', error)
            
            // 即使失败也要隐藏加载状态
            this.setData({
                categories: [],
                hotProducts: [],
                recommendProducts: [],
                loading: false
            })
        }
    },

    /**
     * ====================
     * 搜索框输入事件
     * ====================
     * 
     * 【事件对象说明】
     * e: 事件对象，由小程序框架传递
     * e.detail: 事件的详细信息
     * e.detail.value: 输入框的值
     * 
     * 【this关键字说明】
     * this: 指向当前Page实例
     * - this.data: 访问页面数据
     * - this.setData(): 更新页面数据
     * - this.xxx(): 调用页面方法
     */
    onSearchInput(e) {
        // 更新搜索关键词
        this.setData({ searchKeyword: e.detail.value })
    },

    /**
     * 搜索按钮点击事件
     * 
     * 【页面跳转说明】
     * wx.navigateTo(): 保留当前页面，跳转到新页面
     * - 可以返回（左上角有返回按钮）
     * - 页面栈最多10层
     * 
     * wx.redirectTo(): 关闭当前页面，跳转到新页面
     * - 不能返回
     * 
     * wx.switchTab(): 跳转到tabBar页面
     * - 只能用于app.json中配置的tabBar页面
     * - 会关闭其他所有非tabBar页面
     */
    onSearch() {
        // 跳转到商品列表页面
        wx.navigateTo({ url: '/pages/product-list/product-list' })
    },

    /**
     * 分类点击事件
     * 
     * 【事件传参说明】
     * 在WXML中绑定事件时可以传递参数：
     * bindtap="onCategoryTap" data-category="{{item}}"
     * 
     * 在事件处理函数中获取参数：
     * e.currentTarget.dataset.category
     * 
     * - e.currentTarget: 绑定事件的组件
     * - dataset: 自定义数据集合
     * - data-xxx 在JS中变成 dataset.xxx
     * 
     * @param e 事件对象
     */
    onCategoryTap(e) {
        // 获取点击的分类数据
        // e.currentTarget.dataset: 获取WXML中data-*传递的数据
        const category = e.currentTarget.dataset.category
        
        // 跳转到商品列表页，并传递分类ID
        // URL参数：?categoryId=xxx
        // 目标页面通过onLoad(options)获取参数
        wx.navigateTo({ url: `/pages/product-list/product-list?categoryId=${category.id}` })
    },

    /**
     * 商品点击事件
     * 
     * @param e 事件对象
     */
    onProductTap(e) {
        // 获取点击的商品数据
        const product = e.currentTarget.dataset.product
        
        // 跳转到商品详情页，传递商品ID
        wx.navigateTo({ url: `/pages/product-detail/product-detail?id=${product.id}` })
    },

    /**
     * ====================
     * 更新购物车角标
     * ====================
     * 
     * 【购物车角标说明】
     * 在TabBar的购物车图标上显示数字角标
     * 显示购物车中的商品数量
     */
    updateCartCount() {
        // 获取本地存储的token
        // wx.getStorageSync(): 同步获取本地缓存
        // 参数是缓存的key
        const token = wx.getStorageSync('token')
        
        // 只有登录状态才请求购物车数量
        if (token) {
            // 请求购物车数量
            // { showLoading: false }: 配置选项，不显示加载提示
            get('/cart/count', {}, { showLoading: false }).then(res => {
                // 获取购物车商品数量
                const count = res.data || 0
                
                // 如果数量大于0，显示角标
                if (count > 0) {
                    /**
                     * wx.setTabBarBadge(): 设置TabBar角标
                     * 参数：
                     * - index: TabBar项的索引（0=首页，1=购物车，2=我的）
                     * - text: 角标文字（必须是字符串）
                     */
                    wx.setTabBarBadge({ 
                        index: 1, 
                        text: count > 99 ? '99+' : String(count) 
                    })
                }
            }).catch(() => {
                // 请求失败不做处理，静默失败
            })
        }
    }
})
