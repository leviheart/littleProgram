/**
 * ========================================
 * 路由配置文件
 * ========================================
 * 
 * 功能概述：
 * 定义管理后台的所有路由规则。
 * 包含登录页、布局页和各功能模块页面。
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
import { createRouter, createWebHistory } from 'vue-router'

// 定义路由规则
const routes = [
  // 登录页面
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  
  // 主布局页面
  {
    path: '/',
    component: () => import('@/views/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      // 仪表盘
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '仪表盘', icon: 'DataAnalysis' }
      },
      
      // 商品管理
      {
        path: 'product',
        name: 'Product',
        redirect: '/product/list',
        meta: { title: '商品管理', icon: 'Goods' },
        children: [
          {
            path: 'list',
            name: 'ProductList',
            component: () => import('@/views/product/list.vue'),
            meta: { title: '商品列表' }
          },
          {
            path: 'category',
            name: 'Category',
            component: () => import('@/views/product/category.vue'),
            meta: { title: '分类管理' }
          }
        ]
      },
      
      // 订单管理
      {
        path: 'order',
        name: 'Order',
        component: () => import('@/views/order/index.vue'),
        meta: { title: '订单管理', icon: 'List' }
      },
      
      // 用户管理
      {
        path: 'user',
        name: 'User',
        component: () => import('@/views/user/index.vue'),
        meta: { title: '用户管理', icon: 'User' }
      }
    ]
  }
]

// 创建路由实例
const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫：检查登录状态
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 防盗标签商城管理后台` : '防盗标签商城管理后台'
  
  // 检查登录状态
  const token = localStorage.getItem('admin_token')
  if (to.path === '/login') {
    next()
  } else if (!token) {
    next('/login')
  } else {
    next()
  }
})

export default router
