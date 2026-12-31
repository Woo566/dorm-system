<!--
  系统用户管理页（路由 /user，管理端）
  维护后台登录账号：用户名、真实姓名、手机号、角色（管理员/普通用户）与启用状态。
  编辑时密码留空表示不修改，新增时密码为必填项。
-->
<template>
  <div class="user-page">
    <a-card>
      <!-- 搜索栏 -->
      <a-form layout="inline" :model="searchForm" class="search-form">
        <a-form-item label="用户名">
          <a-input v-model:value="searchForm.username" placeholder="请输入用户名" allow-clear />
        </a-form-item>
        <a-form-item label="姓名">
          <a-input v-model:value="searchForm.realName" placeholder="请输入姓名" allow-clear />
        </a-form-item>
        <a-form-item>
          <a-space>
            <a-button type="primary" @click="handleSearch">
              <template #icon><SearchOutlined /></template>
              查询
            </a-button>
            <a-button @click="handleReset">
              <template #icon><ReloadOutlined /></template>
              重置
            </a-button>
          </a-space>
        </a-form-item>
      </a-form>

      <!-- 操作按钮 -->
      <div class="action-bar">
        <a-button type="primary" @click="handleAdd">
          <template #icon><PlusOutlined /></template>
          新增用户
        </a-button>
      </div>

      <!-- 表格 -->
      <a-table
        :columns="columns"
        :data-source="dataSource"
        :loading="loading"
        :pagination="pagination"
        row-key="id"
        @change="handleTableChange"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.key === 'status'">
            <a-tag :color="record.status === 1 ? 'success' : 'error'">
              {{ record.status === 1 ? '启用' : '禁用' }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'role'">
            <a-tag color="blue">{{ record.role === 'admin' ? '管理员' : '普通用户' }}</a-tag>
          </template>
          <template v-else-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="handleEdit(record)">
                编辑
              </a-button>
              <a-button type="link" size="small" danger @click="confirmDeleteRecord(record)">
                删除
              </a-button>
            </a-space>
          </template>
        </template>
      </a-table>
    </a-card>

    <!-- 新增/编辑弹窗 -->
    <a-modal
      v-model:open="modalVisible"
      :title="modalTitle"
      width="600px"
      @ok="handleSubmit"
      @cancel="modalVisible = false"
    >
      <a-form :model="formState" :label-col="{ span: 6 }" :wrapper-col="{ span: 16 }">
        <a-form-item label="用户名" required>
          <a-input v-model:value="formState.username" placeholder="请输入用户名" />
        </a-form-item>
        <a-form-item label="密码" :required="!formState.id">
          <a-input-password v-model:value="formState.password" :placeholder="formState.id ? '不修改请留空' : '请输入密码'" />
        </a-form-item>
        <a-form-item label="真实姓名">
          <a-input v-model:value="formState.realName" placeholder="请输入真实姓名" />
        </a-form-item>
        <a-form-item label="手机号">
          <a-input v-model:value="formState.phone" placeholder="请输入手机号" />
        </a-form-item>
        <a-form-item label="角色">
          <a-select v-model:value="formState.role" placeholder="请选择角色">
            <a-select-option value="admin">管理员</a-select-option>
            <a-select-option value="user">普通用户</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="状态">
          <a-select v-model:value="formState.status" placeholder="请选择状态">
            <a-select-option :value="1">启用</a-select-option>
            <a-select-option :value="0">禁用</a-select-option>
          </a-select>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { SearchOutlined, ReloadOutlined, PlusOutlined } from '@ant-design/icons-vue'
import request from '@/utils/request'
import { showDeleteConfirm } from '@/utils/confirm'

// 搜索条件：用户名、真实姓名
const searchForm = reactive({
  username: '',
  realName: ''
})

// 表格列定义；status/role/action 列使用自定义插槽渲染
const columns = [
  { title: '用户名', dataIndex: 'username', key: 'username' },
  { title: '真实姓名', dataIndex: 'realName', key: 'realName' },
  { title: '手机号', dataIndex: 'phone', key: 'phone' },
  { title: '角色', dataIndex: 'role', key: 'role' },
  { title: '状态', dataIndex: 'status', key: 'status' },
  { title: '操作', key: 'action', width: 180 }
]

// 表格数据、加载状态与分页配置（后端分页）
const dataSource = ref([])
const loading = ref(false)
const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showTotal: total => `共 ${total} 条`
})

// 弹窗状态、标题与表单数据；status 1=启用，0=禁用
const modalVisible = ref(false)
const modalTitle = ref('新增用户')
const formState = reactive({
  id: null,
  username: '',
  password: '',
  realName: '',
  phone: '',
  role: 'admin',
  status: 1
})

// 分页查询用户列表
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/user/page', {
      params: {
        pageNum: pagination.current,
        pageSize: pagination.pageSize,
        ...searchForm
      }
    })
    dataSource.value = res.data.records
    pagination.total = res.data.total
  } finally {
    loading.value = false
  }
}

// 查询：回到第一页后按新条件检索
const handleSearch = () => {
  pagination.current = 1
  loadData()
}

// 重置搜索条件
const handleReset = () => {
  Object.assign(searchForm, { username: '', realName: '' })
  handleSearch()
}

// 分页变化时重新加载
const handleTableChange = (pag) => {
  pagination.current = pag.current
  pagination.pageSize = pag.pageSize
  loadData()
}

// 打开新增弹窗，表单恢复默认值
const handleAdd = () => {
  modalTitle.value = '新增用户'
  Object.assign(formState, {
    id: null,
    username: '',
    password: '',
    realName: '',
    phone: '',
    role: 'admin',
    status: 1
  })
  modalVisible.value = true
}

// 打开编辑弹窗：回填行数据，但密码置空表示不修改
const handleEdit = (record) => {
  modalTitle.value = '编辑用户'
  Object.assign(formState, { ...record, password: '' })
  modalVisible.value = true
}

// 提交表单：有 id 走更新，否则走新增
const handleSubmit = async () => {
  try {
    if (formState.id) {
      await request.put('/user', formState)
      message.success('修改成功')
    } else {
      await request.post('/user', formState)
      message.success('添加成功')
    }
    modalVisible.value = false
    loadData()
  } catch (error) {
    console.error('提交失败：', error)
  }
}

// 删除确认：居中弹窗，确认后执行删除
const confirmDeleteRecord = (record) => {
  showDeleteConfirm({
    title: '删除账号',
    content: `确定删除账号「${record.username}」（${record.realName || '未填写姓名'}）吗？删除后该账号无法登录。`,
    onOk: () => handleDelete(record.id)
  })
}

// 删除用户并刷新列表
const handleDelete = async (id) => {
  try {
    await request.delete(`/user/${id}`)
    message.success('删除成功')
    loadData()
  } catch (error) {
    console.error('删除失败：', error)
  }
}

// 首次渲染加载用户列表
onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.user-page {
  .search-form {
    margin-bottom: 16px;
  }

  .action-bar {
    margin-bottom: 16px;
  }
}
</style>

