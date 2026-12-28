/**
 * 应用入口文件
 * 职责：创建 Vue 应用实例，依次注册 Pinia（状态管理）、Vue Router（路由）、
 * Ant Design Vue（UI 组件库），最后挂载到 index.html 的 #app 节点上。
 */
import { createApp } from 'vue'
import { createPinia } from 'pinia'
import router from './router'
import Antd from 'ant-design-vue'
// Ant Design Vue 4.x 使用 reset.css 做样式重置，避免浏览器默认样式干扰
import 'ant-design-vue/dist/reset.css'
import './styles/global.scss'
import App from './App.vue'

const app = createApp(App)

// 注册 Pinia，使各组件可通过 useUserStore() 等访问全局状态
app.use(createPinia())
// 注册路由；需在挂载前完成，否则首屏无法解析当前地址
app.use(router)
// 全量注册 Ant Design Vue 组件（教学项目为简化使用，未做按需引入）
app.use(Antd)

app.mount('#app')
