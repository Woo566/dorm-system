/**
 * 路由配置
 * 路由分为三大块：
 * 1. /login          —— 公共登录页（不分角色，页内自行切换管理员/学生）
 * 2. /               —— 管理端，使用 layout/index.vue 作为带侧边栏的父布局
 * 3. /student-portal —— 学生端，使用 layout/StudentLayout.vue 作为父布局
 * 所有页面组件均采用路由懒加载（() => import(...)），按需下载分包。
 */
import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue')
  },
  // ---------- 管理端（父布局：侧边栏 + 顶栏 + 内容区） ----------
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      // 首页数据看板：统计卡片 + 图表
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue')
      },
      // 学生信息管理
      {
        path: 'student',
        name: 'Student',
        component: () => import('@/views/Student/index.vue')
      },
      // 宿舍楼管理
      {
        path: 'building',
        name: 'Building',
        component: () => import('@/views/Building/index.vue')
      },
      // 房间管理（含床位占用情况）
      {
        path: 'room',
        name: 'Room',
        component: () => import('@/views/Room/index.vue')
      },
      // 公告管理
      {
        path: 'notice',
        name: 'Notice',
        component: () => import('@/views/Notice/index.vue')
      },
      // 系统用户管理
      {
        path: 'user',
        name: 'User',
        component: () => import('@/views/User/index.vue')
      }
    ]
  },
  // ---------- 学生端（父布局：学生侧边栏） ----------
  {
    path: '/student-portal',
    component: () => import('@/layout/StudentLayout.vue'),
    redirect: '/student-portal/home',
    children: [
      // 学生首页：个人信息 + 我的宿舍
      {
        path: 'home',
        name: 'StudentHome',
        component: () => import('@/views/student/Home.vue')
      },
      // 在线选择/更换床位
      {
        path: 'bed',
        name: 'StudentBed',
        component: () => import('@/views/student/BedSelect.vue')
      },
      // 公告查看
      {
        path: 'notice',
        name: 'StudentNotice',
        component: () => import('@/views/student/Notice.vue')
      },
      // 修改密码
      {
        path: 'password',
        name: 'StudentPassword',
        component: () => import('@/views/student/Password.vue')
      }
    ]
  },
  // 未匹配到的任意地址统一回登录页，避免出现白屏
  {
    path: '/:pathMatch(.*)*',
    redirect: '/login'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 全局登录与角色守卫
// 分流规则：
// 1. 访问 /login 一律放行；
// 2. 没有 token（未登录）一律跳回 /login；
// 3. 已登录时按 localStorage 中的 role 隔离两端：
//    学生只能进入 /student-portal/**，访问管理端会被强制送回学生首页；
//    管理员访问学生端会被送回管理端首页。
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const role = localStorage.getItem('role')

  if (to.path === '/login') {
    next()
    return
  }

  // 未登录：直接去登录页
  if (!token) {
    next('/login')
    return
  }

  if (to.path.startsWith('/student-portal')) {
    // 学生端只允许学生角色
    if (role === 'student') {
      next()
    } else {
      next('/')
    }
  } else {
    // 管理端不允许学生角色进入
    if (role === 'student') {
      next('/student-portal')
    } else {
      next()
    }
  }
})

export default router
