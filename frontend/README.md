# 宿舍管理系统 - 前端

## 技术栈

- Vue 3.4 - 渐进式 JavaScript 框架
- Vite 5.0 - 下一代前端构建工具
- Ant Design Vue 4.1 - 企业级 UI 组件库
- Pinia 2.1 - Vue 状态管理
- Vue Router 4.2 - 路由管理
- Axios 1.6 - HTTP 客户端
- Sass - CSS 预处理器

## 快速开始

### 1. 安装依赖

```bash
npm install
```

### 2. 启动开发服务器

```bash
npm run dev
```

访问：http://localhost:3000

### 3. 构建生产版本

```bash
npm run build
```

构建产物将生成在 `dist` 目录。

### 4. 预览生产版本

```bash
npm run preview
```

## 项目结构

```
frontend/
├── public/              # 静态资源
├── src/
│   ├── api/            # API 接口（待扩展）
│   ├── assets/         # 资源文件
│   ├── components/     # 公共组件（待扩展）
│   ├── layout/         # 布局组件
│   │   └── index.vue       # 主布局
│   ├── router/         # 路由配置
│   │   └── index.js        # 路由定义
│   ├── stores/         # 状态管理
│   │   ├── user.js         # 用户状态
│   │   └── theme.js        # 主题状态
│   ├── styles/         # 全局样式
│   │   └── global.scss     # 全局样式
│   ├── utils/          # 工具函数
│   │   └── request.js      # Axios 封装
│   ├── views/          # 页面组件
│   │   ├── Login.vue           # 登录页
│   │   ├── Dashboard.vue       # 首页
│   │   ├── Student/            # 学生管理
│   │   ├── Building/           # 宿舍楼管理
│   │   ├── Room/               # 房间管理
│   │   ├── Repair/             # 报修管理
│   │   ├── Attendance/         # 考勤管理
│   │   ├── Notice/             # 公告管理
│   │   └── User/               # 用户管理
│   ├── App.vue         # 根组件
│   └── main.js         # 入口文件
├── index.html          # HTML 模板
├── vite.config.js      # Vite 配置
├── package.json        # 项目配置
└── README.md           # 项目说明
```

## 主要功能

### 认证系统
- ✅ 用户登录
- ✅ Token 管理
- ✅ 路由守卫
- ✅ 自动登出

### 主题系统
- ✅ 亮色/暗黑主题切换
- ✅ 主题持久化
- ✅ 平滑过渡动画

### 布局系统
- ✅ 响应式侧边栏
- ✅ 可折叠菜单
- ✅ 面包屑导航
- ✅ 用户信息展示

### 数据管理
- ✅ 分页表格
- ✅ 高级搜索
- ✅ 批量操作
- ✅ 表单验证
- ✅ 模态对话框

## 核心模块说明

### 1. 路由管理 (router/index.js)

```javascript
// 路由配置示例
{
  path: '/student',
  name: 'Student',
  component: () => import('@/views/Student/index.vue'),
  meta: { title: '学生管理', icon: 'UserOutlined' }
}
```

**路由守卫**：
- 未登录自动跳转到登录页
- 已登录访问登录页自动跳转到首页
- Token 验证

### 2. 状态管理 (stores/)

**用户状态 (user.js)**：
```javascript
const userStore = useUserStore()

// 登录
await userStore.login(username, password)

// 获取用户信息
await userStore.getUserInfo()

// 退出登录
await userStore.logout()

// 访问用户信息
const user = userStore.userInfo
```

**主题状态 (theme.js)**：
```javascript
const themeStore = useThemeStore()

// 切换主题
themeStore.toggleTheme()

// 当前是否暗黑模式
const isDark = themeStore.isDark
```

### 3. HTTP 请求 (utils/request.js)

**请求拦截器**：
- 自动添加 Token
- 请求日志

**响应拦截器**：
- 统一错误处理
- Token 失效处理
- 错误提示

**使用示例**：
```javascript
import request from '@/utils/request'

// GET 请求
const res = await request.get('/student/page', {
  params: { pageNum: 1, pageSize: 10 }
})

// POST 请求
const res = await request.post('/student', {
  name: '张三',
  studentNo: '2024001'
})

// PUT 请求
await request.put('/student', { id: 1, name: '李四' })

// DELETE 请求
await request.delete('/student/1')
```

### 4. 布局组件 (layout/index.vue)

**主要功能**：
- 侧边栏菜单
- 顶部工具栏
- 主题切换
- 用户信息
- 内容区域

**响应式适配**：
- 移动端自动收起侧边栏
- 适配不同屏幕尺寸

### 5. 页面组件 (views/)

**标准页面结构**：
```vue
<template>
  <div class="page">
    <a-card>
      <!-- 搜索表单 -->
      <a-form layout="inline">
        ...
      </a-form>

      <!-- 操作按钮 -->
      <div class="action-bar">
        ...
      </div>

      <!-- 数据表格 -->
      <a-table
        :columns="columns"
        :data-source="dataSource"
        :pagination="pagination"
      >
        ...
      </a-table>
    </a-card>

    <!-- 新增/编辑弹窗 -->
    <a-modal>
      ...
    </a-modal>
  </div>
</template>

<script setup>
// 组合式 API
import { ref, reactive, onMounted } from 'vue'
import request from '@/utils/request'

// 状态定义
const dataSource = ref([])
const loading = ref(false)

// 数据加载
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/...')
    dataSource.value = res.data.records
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>
```

## 开发规范

### 1. 组件命名
- 组件文件名：大驼峰（PascalCase）
- 组件内使用：kebab-case

### 2. 样式规范
- 使用 scoped 避免样式污染
- 使用 SCSS 变量统一颜色
- 遵循 BEM 命名规范

### 3. 代码风格
- 使用 ES6+ 语法
- 使用组合式 API
- 合理拆分组件
- 添加必要注释

### 4. Git 提交规范
```
feat: 新功能
fix: 修复问题
docs: 文档修改
style: 样式修改
refactor: 代码重构
test: 测试用例
chore: 构建/工具修改
```

## 配置说明

### Vite 配置 (vite.config.js)

```javascript
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src')  // @ 指向 src 目录
    }
  },
  server: {
    port: 3000,  // 开发服务器端口
    proxy: {
      '/api': {
        target: 'http://localhost:8080',  // 后端地址
        changeOrigin: true
      }
    }
  }
})
```

### 依赖说明

**核心依赖**：
- `vue`: Vue 3 核心库
- `vue-router`: 路由管理
- `pinia`: 状态管理
- `axios`: HTTP 请求
- `ant-design-vue`: UI 组件库
- `@ant-design/icons-vue`: 图标库
- `dayjs`: 日期处理

**开发依赖**：
- `@vitejs/plugin-vue`: Vue 3 插件
- `vite`: 构建工具
- `sass`: CSS 预处理器

## 常用命令

```bash
# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 构建生产版本
npm run build

# 预览生产版本
npm run preview

# 代码格式化（需配置）
npm run lint
```

## 环境变量

创建 `.env.development` 和 `.env.production` 文件：

```bash
# .env.development
VITE_API_BASE_URL=http://localhost:8080/api

# .env.production
VITE_API_BASE_URL=https://api.example.com
```

使用：
```javascript
const baseURL = import.meta.env.VITE_API_BASE_URL
```

## 常见问题

### 1. 端口被占用
修改 `vite.config.js` 中的端口：
```javascript
server: {
  port: 3001  // 修改为其他端口
}
```

### 2. 代理不生效
- 确保后端服务已启动
- 检查代理配置是否正确
- 重启开发服务器

### 3. 样式不生效
- 检查是否使用 `scoped`
- 检查选择器优先级
- 使用 `/deep/` 或 `:deep()` 穿透样式

### 4. 图标不显示
确保已安装并引入图标库：
```javascript
import { UserOutlined } from '@ant-design/icons-vue'
```

## 性能优化

### 1. 路由懒加载
```javascript
component: () => import('@/views/Student/index.vue')
```

### 2. 组件懒加载
```javascript
const MyComponent = defineAsyncComponent(() =>
  import('./components/MyComponent.vue')
)
```

### 3. 图片优化
- 使用 WebP 格式
- 懒加载图片
- 使用 CDN

### 4. 打包优化
- 代码分割
- Tree Shaking
- Gzip 压缩

## 浏览器支持

- Chrome >= 87
- Firefox >= 78
- Safari >= 14
- Edge >= 88

## 许可证

MIT License

