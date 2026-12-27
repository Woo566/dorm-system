<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-header">
        <h1>宿舍管理系统</h1>
        <p>Dormitory Management System</p>
      </div>

      <!-- 登录入口选择 -->
      <div class="role-switch">
        <div
          class="role-card"
          :class="{ active: loginType === 'admin' }"
          @click="switchType('admin')"
        >
          <TeamOutlined class="role-icon" />
          <span>管理员登录</span>
        </div>
        <div
          class="role-card"
          :class="{ active: loginType === 'student' }"
          @click="switchType('student')"
        >
          <UserOutlined class="role-icon" />
          <span>学生登录</span>
        </div>
      </div>

      <a-form
        :model="formState"
        :rules="rules"
        @finish="handleLogin"
        class="login-form"
      >
        <a-form-item v-if="loginType === 'admin'" name="username">
          <a-input
            v-model:value="formState.username"
            size="large"
            placeholder="请输入用户名"
            allow-clear
          >
            <template #prefix>
              <UserOutlined />
            </template>
          </a-input>
        </a-form-item>

        <a-form-item v-else name="studentNo">
          <a-input
            v-model:value="formState.studentNo"
            size="large"
            placeholder="请输入学号"
            allow-clear
          >
            <template #prefix>
              <UserOutlined />
            </template>
          </a-input>
        </a-form-item>

        <a-form-item name="password">
          <a-input-password
            v-model:value="formState.password"
            size="large"
            placeholder="请输入密码"
          >
            <template #prefix>
              <LockOutlined />
            </template>
          </a-input-password>
        </a-form-item>

        <a-form-item>
          <a-button
            type="primary"
            html-type="submit"
            size="large"
            block
            :loading="loading"
          >
            {{ loginType === 'admin' ? '管理员登录' : '学生登录' }}
          </a-button>
        </a-form-item>
      </a-form>

      <div class="login-tip">
        <p v-if="loginType === 'admin'">管理员默认账号：admin / 123456</p>
        <p v-else>学生默认密码：123456（可用学号 2024001 体验）</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { UserOutlined, LockOutlined, TeamOutlined } from '@ant-design/icons-vue'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const loginType = ref('admin')

const formState = reactive({
  username: 'admin',
  studentNo: '2024001',
  password: '123456'
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  studentNo: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const loading = ref(false)

const switchType = (type) => {
  loginType.value = type
}

const handleLogin = async () => {
  loading.value = true
  try {
    if (loginType.value === 'admin') {
      await userStore.login(formState.username, formState.password)
    } else {
      await userStore.studentLogin(formState.studentNo, formState.password)
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="scss">
.login-container {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    width: 500px;
    height: 500px;
    background: rgba(255, 255, 255, 0.1);
    border-radius: 50%;
    top: -250px;
    left: -250px;
  }

  &::after {
    content: '';
    position: absolute;
    width: 600px;
    height: 600px;
    background: rgba(255, 255, 255, 0.1);
    border-radius: 50%;
    bottom: -300px;
    right: -300px;
  }
}

.login-box {
  width: 420px;
  padding: 40px;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 16px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  backdrop-filter: blur(10px);
  z-index: 1;
  animation: slideIn 0.5s ease-out;
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateY(-30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.login-header {
  text-align: center;
  margin-bottom: 28px;

  h1 {
    font-size: 32px;
    font-weight: bold;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    margin-bottom: 8px;
  }

  p {
    color: #999;
    font-size: 14px;
  }
}

.role-switch {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;

  .role-card {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 6px;
    padding: 14px 0;
    border: 1px solid #d9d9d9;
    border-radius: 8px;
    cursor: pointer;
    font-size: 14px;
    color: #595959;
    transition: all 0.3s;

    .role-icon {
      font-size: 22px;
    }

    &:hover {
      border-color: #1890ff;
      color: #1890ff;
    }

    &.active {
      border-color: #1890ff;
      background: #e6f7ff;
      color: #1890ff;
      font-weight: 500;
    }
  }
}

.login-form {
  :deep(.ant-input-affix-wrapper) {
    padding: 12px 15px;
  }

  :deep(.ant-btn) {
    height: 48px;
    font-size: 16px;
    font-weight: 500;
    margin-top: 10px;
  }
}

.login-tip {
  text-align: center;
  margin-top: 12px;

  p {
    color: #999;
    font-size: 13px;
  }
}
</style>
