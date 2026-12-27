import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue')
  },
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue')
      },
      {
        path: 'student',
        name: 'Student',
        component: () => import('@/views/Student/index.vue')
      },
      {
        path: 'building',
        name: 'Building',
        component: () => import('@/views/Building/index.vue')
      },
      {
        path: 'room',
        name: 'Room',
        component: () => import('@/views/Room/index.vue')
      },
      {
        path: 'notice',
        name: 'Notice',
        component: () => import('@/views/Notice/index.vue')
      },
      {
        path: 'user',
        name: 'User',
        component: () => import('@/views/User/index.vue')
      }
    ]
  },
  {
    path: '/student-portal',
    component: () => import('@/layout/StudentLayout.vue'),
    redirect: '/student-portal/home',
    children: [
      {
        path: 'home',
        name: 'StudentHome',
        component: () => import('@/views/student/Home.vue')
      },
      {
        path: 'bed',
        name: 'StudentBed',
        component: () => import('@/views/student/BedSelect.vue')
      },
      {
        path: 'notice',
        name: 'StudentNotice',
        component: () => import('@/views/student/Notice.vue')
      },
      {
        path: 'password',
        name: 'StudentPassword',
        component: () => import('@/views/student/Password.vue')
      }
    ]
  },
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
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const role = localStorage.getItem('role')

  if (to.path === '/login') {
    next()
    return
  }

  if (!token) {
    next('/login')
    return
  }

  if (to.path.startsWith('/student-portal')) {
    if (role === 'student') {
      next()
    } else {
      next('/')
    }
  } else {
    if (role === 'student') {
      next('/student-portal')
    } else {
      next()
    }
  }
})

export default router
