<template>
  <div class="student-password">
    <a-card title="修改密码" class="main-card">
      <a-form
        ref="formRef"
        :model="formState"
        :label-col="{ span: 6 }"
        :wrapper-col="{ span: 10 }"
        @finish="handleSubmit"
      >
        <a-form-item
          label="原密码"
          name="oldPassword"
          :rules="[{ required: true, message: '请输入原密码' }]"
        >
          <a-input-password v-model:value="formState.oldPassword" placeholder="请输入原密码" />
        </a-form-item>
        <a-form-item
          label="新密码"
          name="newPassword"
          :rules="[
            { required: true, message: '请输入新密码' },
            { min: 6, message: '新密码不能少于6位' }
          ]"
        >
          <a-input-password v-model:value="formState.newPassword" placeholder="请输入新密码（至少6位）" />
        </a-form-item>
        <a-form-item
          label="确认新密码"
          name="confirmPassword"
          :rules="[
            { required: true, message: '请再次输入新密码' },
            { validator: validateConfirm }
          ]"
        >
          <a-input-password v-model:value="formState.confirmPassword" placeholder="请再次输入新密码" />
        </a-form-item>
        <a-form-item :wrapper-col="{ offset: 6, span: 10 }">
          <a-space>
            <a-button type="primary" html-type="submit" :loading="submitting">保存修改</a-button>
            <a-button @click="handleReset">重置</a-button>
          </a-space>
        </a-form-item>
      </a-form>
    </a-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { message } from 'ant-design-vue'
import request from '@/utils/request'

const formRef = ref()
const submitting = ref(false)
const formState = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirm = async (_rule, value) => {
  if (!value) {
    return Promise.reject('请再次输入新密码')
  }
  if (value !== formState.newPassword) {
    return Promise.reject('两次输入的新密码不一致')
  }
  return Promise.resolve()
}

const handleSubmit = async () => {
  submitting.value = true
  try {
    await request.post('/student-portal/password', {
      oldPassword: formState.oldPassword,
      newPassword: formState.newPassword
    })
    message.success('密码修改成功，请使用新密码重新登录')
    handleReset()
  } finally {
    submitting.value = false
  }
}

const handleReset = () => {
  formState.oldPassword = ''
  formState.newPassword = ''
  formState.confirmPassword = ''
  formRef.value?.clearValidate()
}
</script>

<style scoped lang="scss">
.main-card {
  min-height: 400px;
}
</style>
