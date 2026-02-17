import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

/**
 * ========================================
 * Vite配置文件
 * ========================================
 * 
 * 功能概述：
 * 配置Vite构建工具的各项参数
 * 
 * @author SecurityTag Team
 * @version 1.0.0
 */
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src')
    }
  },
  server: {
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:9090',
        changeOrigin: true
      }
    }
  }
})
