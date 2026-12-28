/**
 * Vite 构建与开发服务器配置
 * - 使用 @vitejs/plugin-vue 支持 .vue 单文件组件
 * - 配置 @ 别名指向 src，便于统一使用 '@/xxx' 形式的绝对路径导入
 * - 开发服务器固定 3000 端口，并把 /api 开头的请求代理到后端 8080，规避跨域
 */
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      // 路径别名：'@' 等价于 frontend/src
      '@': path.resolve(__dirname, 'src')
    }
  },
  server: {
    port: 3000,
    proxy: {
      // 前端请求 /api/** 时转发到本地 Spring Boot 服务（8080）
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
