/**
 * 用户状态管理 Store（Pinia，组合式写法）
 * 统一维护登录态：token、角色（admin / student）、用户信息，
 * 并把它们同步到 localStorage，保证刷新页面后登录状态不丢失。
 * 同时封装管理员/学生两套登录、退出登录、获取用户信息的请求。
 */
import { defineStore } from 'pinia'
import { ref } from 'vue'
import request from '@/utils/request'
import router from '@/router'
import { message } from 'ant-design-vue'

export const useUserStore = defineStore('user', () => {
  // 登录令牌，请求拦截器会把它写入 Authorization 头
  const token = ref(localStorage.getItem('token') || '')
  // 当前角色：'admin' 管理端 / 'student' 学生端，路由守卫据此分流
  const role = ref(localStorage.getItem('role') || '')
  // 当前登录用户（管理员为 user 对象，学生为 student 对象）
  const userInfo = ref(JSON.parse(localStorage.getItem('user') || 'null'))

  /**
   * 管理员登录：调用 /auth/login，成功后写入状态与 localStorage 并进入管理端首页
   */
  const login = async (username, password) => {
    const res = await request.post('/auth/login', { username, password })
    token.value = res.data.token
    role.value = 'admin'
    userInfo.value = res.data.user

    localStorage.setItem('token', res.data.token)
    localStorage.setItem('role', 'admin')
    localStorage.setItem('user', JSON.stringify(res.data.user))

    message.success('登录成功')
    router.push('/')
  }

  /**
   * 学生登录：调用 /student-auth/login（凭证为学号+密码），成功后写入状态并进入学生端
   */
  const studentLogin = async (studentNo, password) => {
    const res = await request.post('/student-auth/login', { studentNo, password })
    token.value = res.data.token
    role.value = 'student'
    userInfo.value = res.data.student

    localStorage.setItem('token', res.data.token)
    localStorage.setItem('role', 'student')
    localStorage.setItem('user', JSON.stringify(res.data.student))

    message.success('登录成功')
    router.push('/student-portal')
  }

  // 退出登录
  // 两端退出接口不同，按 role 分别调用；无论接口成功与否都在 finally 中清空本地登录态
  const logout = async () => {
    try {
      if (role.value === 'student') {
        await request.post('/student-auth/logout')
      } else {
        await request.post('/auth/logout')
      }
    } catch (error) {
      console.error('退出登录失败：', error)
    } finally {
      token.value = ''
      role.value = ''
      userInfo.value = null
      localStorage.removeItem('token')
      localStorage.removeItem('role')
      localStorage.removeItem('user')
      router.push('/login')
      message.success('退出成功')
    }
  }

  // 管理员获取用户信息（用于刷新后同步最新的姓名等资料）
  const getUserInfo = async () => {
    try {
      const res = await request.get('/auth/info')
      userInfo.value = res.data
      localStorage.setItem('user', JSON.stringify(res.data))
    } catch (error) {
      console.error('获取用户信息失败：', error)
    }
  }

  // 对外暴露的状态与方法，组件中通过 useUserStore() 访问
  return {
    token,
    role,
    userInfo,
    login,
    studentLogin,
    logout,
    getUserInfo
  }
})
