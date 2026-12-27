import { defineStore } from 'pinia'
import { ref } from 'vue'
import request from '@/utils/request'
import router from '@/router'
import { message } from 'ant-design-vue'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const role = ref(localStorage.getItem('role') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('user') || 'null'))

  // 管理员登录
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

  // 学生登录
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

  // 管理员获取用户信息
  const getUserInfo = async () => {
    try {
      const res = await request.get('/auth/info')
      userInfo.value = res.data
      localStorage.setItem('user', JSON.stringify(res.data))
    } catch (error) {
      console.error('获取用户信息失败：', error)
    }
  }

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
