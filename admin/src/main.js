/**
 * ========================================
 * 管理后台入口文件
 * ========================================
 * 
 * 功能概述：
 * 初始化Vue应用，注册全局组件和插件。
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

import App from './App.vue'
import router from './router'
import './styles/index.scss'

// 创建Vue应用
const app = createApp(App)

// 注册Pinia状态管理
app.use(createPinia())

// 注册Vue Router
app.use(router)

// 注册Element Plus
app.use(ElementPlus, {
  locale: zhCn
})

// 注册Element Plus图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 挂载应用
app.mount('#app')
