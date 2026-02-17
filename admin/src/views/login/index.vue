<!--
========================================
登录页面 (Login Page)
========================================

【模块概述】
这是管理后台的登录页面，管理员通过此页面登录后才能访问后台管理功能。

【Vue 3 组合式API说明】
本页面使用Vue 3的<script setup>语法，这是Vue 3推荐的编写组件的方式：
- <script setup>: 在setup中编写的代码会在组件创建时自动执行
- 无需return，顶层变量和函数自动暴露给模板使用
- 更简洁，更符合现代JavaScript开发习惯

【技术栈说明】
1. Vue 3: 渐进式JavaScript框架
   - 响应式数据绑定
   - 组件化开发
   - 虚拟DOM

2. Element Plus: Vue 3组件库
   - 提供丰富的UI组件
   - 统一的设计风格
   - 开箱即用

3. Vue Router: Vue官方路由
   - 单页面应用路由管理
   - 页面导航控制

4. Pinia: Vue状态管理（本项目使用localStorage替代）

【页面结构】
┌─────────────────────────────────────┐
│           背景装饰区域               │
│  ┌─────────────────────────────┐    │
│  │        登录卡片              │    │
│  │  ┌─────────────────────┐    │    │
│  │  │      Logo           │    │    │
│  │  │      标题           │    │    │
│  │  │   用户名输入框       │    │    │
│  │  │   密码输入框         │    │    │
│  │  │   登录按钮           │    │    │
│  │  │   测试账号提示       │    │    │
│  │  └─────────────────────┘    │    │
│  └─────────────────────────────┘    │
└─────────────────────────────────────┘

@author SecurityTag Team
@version 1.0.0
-->

<!-- ==================== 模板区域 ==================== -->
<template>
  <!-- 
  登录页面容器
  class="login-container": 绑定CSS类名
  -->
  <div class="login-container">
    <!-- 
    背景装饰区域
    使用绝对定位，包含多个装饰性圆形元素
    -->
    <div class="login-bg">
      <!-- 
      装饰性圆形
      通过CSS动画实现浮动效果
      -->
      <div class="bg-circle circle-1"></div>
      <div class="bg-circle circle-2"></div>
      <div class="bg-circle circle-3"></div>
    </div>
    
    <!-- 
    登录卡片
    包含Logo、表单、按钮等元素
    -->
    <div class="login-card">
      <!-- 
      卡片头部
      包含Logo和标题
      -->
      <div class="login-header">
        <!-- 
        Logo区域
        使用emoji作为临时Logo
        -->
        <div class="logo">
          <span class="logo-icon">🛡️</span>
        </div>
        <!-- 
        标题
        h1: 一级标题，语义化HTML标签
        -->
        <h1 class="login-title">防盗标签商城</h1>
        <p class="login-subtitle">管理后台</p>
      </div>
      
      <!-- 
      登录表单
      el-form: Element Plus表单组件
      - ref: 模板引用，用于在JS中访问组件实例
      - :model: 绑定表单数据对象
      - :rules: 绑定表单验证规则
      -->
      <el-form ref="formRef" :model="form" :rules="rules" class="login-form">
        <!-- 
        用户名输入项
        el-form-item: 表单项组件
        - prop: 对应rules中的验证规则名称
        -->
        <el-form-item prop="username">
          <!-- 
          用户名输入框
          el-input: Element Plus输入框组件
          - v-model: 双向数据绑定
          - placeholder: 输入提示文字
          - prefix-icon: 前缀图标
          - size: 组件尺寸
          -->
          <el-input 
            v-model="form.username" 
            placeholder="请输入用户名" 
            prefix-icon="User"
            size="large"
          />
        </el-form-item>
        
        <!-- 
        密码输入项
        -->
        <el-form-item prop="password">
          <!-- 
          密码输入框
          - type="password": 密码类型，输入内容显示为圆点
          - show-password: 显示密码切换按钮
          - @keyup.enter: 回车事件，按回车触发登录
          -->
          <el-input 
            v-model="form.password" 
            type="password" 
            placeholder="请输入密码" 
            prefix-icon="Lock" 
            show-password 
            size="large"
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        
        <!-- 
        登录按钮项
        -->
        <el-form-item>
          <!-- 
          登录按钮
          el-button: Element Plus按钮组件
          - type="primary": 主要按钮样式（蓝色）
          - :loading: 加载状态，显示加载动画
          - @click: 点击事件
          -->
          <el-button 
            type="primary" 
            class="login-btn" 
            :loading="loading" 
            @click="handleLogin"
            size="large"
          >
            <!-- 
            按钮文字
            三元运算符：loading为true显示"登录中..."，否则显示"登 录"
            -->
            {{ loading ? '登录中...' : '登 录' }}
          </el-button>
        </el-form-item>
      </el-form>
      
      <!-- 
      卡片底部
      显示测试账号信息
      -->
      <div class="login-footer">
        <p class="tip">测试账号: admin / 123456</p>
      </div>
    </div>
  </div>
</template>

<!-- ==================== 脚本区域 ==================== -->
<script setup>
/**
 * Vue 3 组合式API导入
 * 
 * 【import语句说明】
 * import: ES6模块导入语法
 * - 从指定模块导入需要的功能
 * - 花括号{}内是具名导入
 * 
 * 【ref函数说明】
 * ref: Vue 3响应式API
 * - 创建响应式数据
 * - 基本类型和对象都可以使用
 * - 在JS中通过.value访问和修改
 * - 在模板中自动解包，直接使用变量名
 * 
 * 【reactive函数说明】
 * reactive: Vue 3响应式API
 * - 创建响应式对象
 * - 只能用于对象类型
 * - 直接访问属性，无需.value
 */
import { ref, reactive } from 'vue'

/**
 * Vue Router导入
 * 
 * useRouter: 获取路由实例
 * - 用于编程式导航
 * - router.push(): 跳转到指定路由
 * - router.replace(): 替换当前路由
 * - router.back(): 返回上一页
 */
import { useRouter } from 'vue-router'

/**
 * Element Plus组件导入
 * 
 * ElMessage: 消息提示组件
 * - ElMessage.success(): 成功提示
 * - ElMessage.error(): 错误提示
 * - ElMessage.warning(): 警告提示
 * - ElMessage.info(): 信息提示
 */
import { ElMessage } from 'element-plus'

/**
 * API接口导入
 * 
 * 相对路径说明：
 * @: vite配置的路径别名，代表src目录
 * @/api/user = src/api/user.js
 * 
 * 为什么用路径别名：
 * - 避免相对路径层级过深（../../../）
 * - 文件移动后无需修改导入路径
 */
import { login } from '@/api/user'

/**
 * 路由实例
 * 
 * useRouter(): 获取当前路由实例
 * 返回的对象包含路由相关方法和属性
 */
const router = useRouter()

/**
 * 表单引用
 * 
 * 【ref在模板中的使用】
 * ref="formRef": 在模板中绑定引用
 * const formRef = ref(null): 在JS中声明引用
 * 
 * 【用途】
 * - 访问组件实例
 * - 调用组件方法（如validate验证表单）
 * - 获取组件属性
 * 
 * 【注意】
 * ref的值在组件挂载前是null
 * 挂载后才是组件实例
 */
const formRef = ref(null)

/**
 * 加载状态
 * 
 * ref(false): 创建响应式变量，初始值为false
 * 
 * 【响应式原理】
 * Vue 3使用Proxy实现响应式：
 * - 当数据变化时，自动更新视图
 * - ref返回一个RefImpl对象
 * - 通过.value访问和修改值
 */
const loading = ref(false)

/**
 * 表单数据
 * 
 * 【reactive vs ref】
 * reactive: 用于对象，直接修改属性
 * ref: 用于基本类型或需要替换整个对象的情况
 * 
 * 【为什么这里用reactive】
 * form是一个对象，包含多个属性
 * 使用reactive更直观，无需.value
 */
const form = reactive({
  username: 'admin',   // 用户名，默认填充admin方便测试
  password: '123456'   // 密码，默认填充123456方便测试
})

/**
 * 表单验证规则
 * 
 * 【Element Plus表单验证】
 * rules对象定义每个表单项的验证规则
 * 规则类型：
 * - required: 必填
 * - min/max: 最小/最大长度
 * - pattern: 正则表达式
 * - validator: 自定义验证函数
 * 
 * 【trigger说明】
 * trigger: 触发验证的时机
 * - blur: 失去焦点时
 * - change: 值改变时
 */
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

/**
 * 处理登录
 * 
 * 【async关键字说明】
 * async: 声明异步函数
 * - 函数内部可以使用await
 * - 函数返回Promise
 * 
 * 【为什么用异步函数】
 * 登录需要调用后端API，是异步操作
 * 使用async/await让代码更清晰
 */
const handleLogin = async () => {
  /**
   * 表单验证
   * 
   * 【await说明】
   * await: 等待Promise完成
   * - 只能在async函数内使用
   * - 暂停函数执行，等待Promise
   * - 获取Promise的resolve值
   * 
   * 【validate方法】
   * formRef.value.validate(): Element Plus表单验证方法
   * - 返回Promise
   * - 验证通过resolve(true)
   * - 验证失败reject(false)
   */
  const valid = await formRef.value.validate()
  
  // 如果验证失败，直接返回
  if (!valid) return
  
  // 显示加载状态
  loading.value = true
  
  try {
    /**
     * 调用登录API
     * 
     * 【参数说明】
     * 后端期望的参数是phone和password
     * 但表单使用username字段
     * 所以这里做字段映射
     */
    const res = await login({
      phone: form.username,    // 将username映射为phone
      password: form.password
    })
    
    /**
     * 保存登录信息到本地存储
     * 
     * 【localStorage说明】
     * localStorage: 浏览器本地存储
     * - 数据永久保存，除非手动清除
     * - 同源的所有页面共享
     * - 只能存储字符串
     * 
     * 【setItem方法】
     * localStorage.setItem(key, value)
     * - key: 存储的键名
     * - value: 存储的值（必须是字符串）
     * 
     * 【JSON.stringify说明】
     * 将对象转换为JSON字符串
     * localStorage只能存储字符串
     * 所以对象需要先序列化
     */
    localStorage.setItem('admin_token', res.data.token)
    localStorage.setItem('admin_userInfo', JSON.stringify(res.data.userInfo))
    
    /**
     * 显示成功提示
     * 
     * ElMessage.success(): Element Plus成功消息
     * 自动消失的提示框，默认3秒
     */
    ElMessage.success('登录成功')
    
    /**
     * 跳转到首页
     * 
     * router.push(): 编程式导航
     * 参数可以是路径字符串或路由对象
     * 
     * '/': 根路由，对应首页
     */
    router.push('/')
  } catch (error) {
    /**
     * 错误处理
     * 
     * 【try-catch说明】
     * try: 尝试执行的代码
     * catch: 捕获try中的错误
     * 
     * 【为什么需要错误处理】
     * 1. 网络请求可能失败
     * 2. 后端可能返回错误
     * 3. 代码可能有bug
     * 
     * 【console.error】
     * 输出错误日志到控制台
     * 便于开发调试
     */
    console.error(error)
  } finally {
    /**
     * 无论成功失败都执行
     * 
     * 【finally说明】
     * finally块在try和catch之后执行
     * 无论成功还是失败都会执行
     * 
     * 【用途】
     * 清理工作，如隐藏加载状态
     */
    loading.value = false
  }
}
</script>

<!-- ==================== 样式区域 ==================== -->
<style lang="scss" scoped>
/**
 * 样式说明
 * 
 * 【lang="scss"】
 * 使用SCSS预处理器
 * - 支持变量、嵌套、混入等高级特性
 * - 编译后生成普通CSS
 * 
 * 【scoped】
 * 样式作用域限定在当前组件
 * - 不会影响其他组件
 * - 通过添加唯一属性选择器实现
 */

/**
 * 登录页面容器
 * 
 * 【CSS属性说明】
 * width: 100% - 宽度占满父元素
 * height: 100vh - 高度为视口高度
 * display: flex - 弹性布局
 * align-items: center - 垂直居中
 * justify-content: center - 水平居中
 * 
 * 【background说明】
 * linear-gradient: 线性渐变背景
 * 参数：方向, 起始颜色, 结束颜色
 * 135deg: 渐变角度
 */
.login-container {
  width: 100%;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  position: relative;
  overflow: hidden;
}

/**
 * 背景装饰区域
 * 
 * 【position说明】
 * absolute: 绝对定位
 * - 相对于最近的定位祖先元素
 * - 脱离文档流
 * 
 * 【定位属性】
 * top/left/right/bottom: 距离各边的距离
 */
.login-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  overflow: hidden;
}

/**
 * 装饰性圆形
 * 
 * 【border-radius】
 * 50%: 圆形（宽高相等时）
 * 
 * 【rgba颜色】
 * rgba(红, 绿, 蓝, 透明度)
 * 透明度0-1，0完全透明，1完全不透明
 */
.bg-circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
}

.circle-1 {
  width: 600px;
  height: 600px;
  top: -200px;
  right: -100px;
}

.circle-2 {
  width: 400px;
  height: 400px;
  bottom: -100px;
  left: -100px;
}

.circle-3 {
  width: 300px;
  height: 300px;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
}

/**
 * 登录卡片
 * 
 * 【box-shadow】
 * 阴影效果
 * 参数：水平偏移 垂直偏移 模糊半径 扩散半径 颜色
 * 
 * 【backdrop-filter】
 * 背景滤镜效果
 * blur(20rpx): 背景模糊
 * 实现毛玻璃效果
 */
.login-card {
  width: 420px;
  padding: 48px 40px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 24px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.2);
  backdrop-filter: blur(20px);
  position: relative;
  z-index: 1;
}

/**
 * 卡片头部
 */
.login-header {
  text-align: center;
  margin-bottom: 40px;
}

/**
 * Logo区域
 */
.logo {
  width: 80px;
  height: 80px;
  margin: 0 auto 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 10px 30px rgba(102, 126, 234, 0.4);
}

.logo-icon {
  font-size: 40px;
}

/**
 * 标题样式
 */
.login-title {
  font-size: 28px;
  font-weight: 700;
  color: #333;
  margin: 0 0 8px;
}

.login-subtitle {
  font-size: 16px;
  color: #999;
  margin: 0;
}

/**
 * 表单样式
 * 
 * 【:deep()选择器】
 * Vue 3中的作用域穿透
 * 用于修改子组件内部样式
 * 因为scoped会阻止样式穿透
 */
.login-form {
  :deep(.el-input__wrapper) {
    border-radius: 12px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
    border: 2px solid #f0f0f0;
    transition: all 0.3s;
    
    &:hover, &.is-focus {
      border-color: #667eea;
      box-shadow: 0 4px 12px rgba(102, 126, 234, 0.15);
    }
  }
  
  :deep(.el-input__inner) {
    height: 48px;
    line-height: 48px;
  }
}

/**
 * 登录按钮
 */
.login-btn {
  width: 100%;
  height: 52px;
  font-size: 18px;
  font-weight: 600;
  border-radius: 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.4);
  transition: all 0.3s;
  
  /**
   * 悬停状态
   * &: 父选择器引用
   */
  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 12px 32px rgba(102, 126, 234, 0.5);
  }
  
  /**
   * 点击状态
   */
  &:active {
    transform: translateY(0);
  }
}

/**
 * 底部提示
 */
.login-footer {
  text-align: center;
  margin-top: 24px;
  
  .tip {
    font-size: 14px;
    color: #999;
    margin: 0;
    padding: 12px 20px;
    background: #f8f9fa;
    border-radius: 8px;
  }
}
</style>
