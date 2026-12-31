<!--
  公告管理页（路由 /notice，仅管理端可见）
  管理通知/公告/新闻的编写与发布：支持按标题、类型搜索，
  草稿可手动「发布」，另有详情查看弹窗展示公告正文。
-->
<template>
  <div class="notice-page">
    <a-card>
      <!-- 搜索栏 -->
      <a-form layout="inline" :model="searchForm" class="search-form">
        <a-form-item label="标题">
          <a-input v-model:value="searchForm.title" placeholder="请输入标题" allow-clear />
        </a-form-item>
        <a-form-item label="类型">
          <a-select v-model:value="searchForm.type" placeholder="请选择类型" allow-clear style="width: 150px">
            <a-select-option value="通知">通知</a-select-option>
            <a-select-option value="公告">公告</a-select-option>
            <a-select-option value="新闻">新闻</a-select-option>
          </a-select>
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
          新增公告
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
          <template v-if="column.key === 'type'">
            <a-tag>{{ record.type }}</a-tag>
          </template>
          <template v-else-if="column.key === 'status'">
            <a-tag :color="record.status === 1 ? 'success' : 'default'">
              {{ record.status === 1 ? '已发布' : '草稿' }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="handleView(record)">
                查看
              </a-button>
              <a-button v-if="record.status === 0" type="link" size="small" @click="handlePublish(record.id)">
                发布
              </a-button>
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
      width="800px"
      @ok="handleSubmit"
      @cancel="modalVisible = false"
    >
      <a-form :model="formState" :label-col="{ span: 4 }" :wrapper-col="{ span: 20 }">
        <a-form-item label="标题" required>
          <a-input v-model:value="formState.title" placeholder="请输入标题" />
        </a-form-item>
        <a-form-item label="类型" required>
          <a-select v-model:value="formState.type" placeholder="请选择类型">
            <a-select-option value="通知">通知</a-select-option>
            <a-select-option value="公告">公告</a-select-option>
            <a-select-option value="新闻">新闻</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="内容" required>
          <a-textarea v-model:value="formState.content" placeholder="请输入内容" :rows="10" />
        </a-form-item>
        <a-form-item label="发布人">
          <a-input v-model:value="formState.publisher" placeholder="请输入发布人" />
        </a-form-item>
        <a-form-item label="状态">
          <a-radio-group v-model:value="formState.status">
            <a-radio :value="0">草稿</a-radio>
            <a-radio :value="1">发布</a-radio>
          </a-radio-group>
        </a-form-item>
      </a-form>
    </a-modal>

    <!-- 查看详情弹窗 -->
    <a-modal v-model:open="viewModalVisible" title="公告详情" :footer="null" width="800px">
      <a-descriptions :column="1" bordered>
        <a-descriptions-item label="标题">{{ currentRecord.title }}</a-descriptions-item>
        <a-descriptions-item label="类型">
          <a-tag>{{ currentRecord.type }}</a-tag>
        </a-descriptions-item>
        <a-descriptions-item label="内容">
          <div v-html="currentRecord.content"></div>
        </a-descriptions-item>
        <a-descriptions-item label="发布人">{{ currentRecord.publisher }}</a-descriptions-item>
        <a-descriptions-item label="浏览次数">{{ currentRecord.viewCount || 0 }}</a-descriptions-item>
        <a-descriptions-item label="创建时间">{{ currentRecord.createTime }}</a-descriptions-item>
      </a-descriptions>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { SearchOutlined, ReloadOutlined, PlusOutlined } from '@ant-design/icons-vue'
import request from '@/utils/request'
import { showDeleteConfirm } from '@/utils/confirm'

// 搜索条件：标题、类型
const searchForm = reactive({
  title: '',
  type: undefined
})

// 表格列定义；type/status/action 列使用自定义插槽渲染
const columns = [
  { title: '标题', dataIndex: 'title', key: 'title' },
  { title: '类型', dataIndex: 'type', key: 'type' },
  { title: '发布人', dataIndex: 'publisher', key: 'publisher' },
  { title: '浏览次数', dataIndex: 'viewCount', key: 'viewCount' },
  { title: '状态', dataIndex: 'status', key: 'status' },
  { title: '创建时间', dataIndex: 'createTime', key: 'createTime' },
  { title: '操作', key: 'action', width: 250 }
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

// 弹窗控制：modalVisible 为新增/编辑弹窗，viewModalVisible 为详情弹窗
const modalVisible = ref(false)
const viewModalVisible = ref(false)
const modalTitle = ref('新增公告')
// 详情弹窗当前展示的公告记录
const currentRecord = ref({})

// 新增/编辑表单数据；status 0=草稿，1=已发布
const formState = reactive({
  id: null,
  title: '',
  type: '通知',
  content: '',
  publisher: '系统管理员',
  status: 0
})

// 分页查询公告列表
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/notice/page', {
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
  Object.assign(searchForm, { title: '', type: undefined })
  handleSearch()
}

// 分页变化时重新加载
const handleTableChange = (pag) => {
  pagination.current = pag.current
  pagination.pageSize = pag.pageSize
  loadData()
}

// 打开新增弹窗，表单恢复默认值（默认保存为草稿）
const handleAdd = () => {
  modalTitle.value = '新增公告'
  Object.assign(formState, {
    id: null,
    title: '',
    type: '通知',
    content: '',
    publisher: '系统管理员',
    status: 0
  })
  modalVisible.value = true
}

// 打开编辑弹窗，把行数据回填到表单
const handleEdit = (record) => {
  modalTitle.value = '编辑公告'
  Object.assign(formState, record)
  modalVisible.value = true
}

// 提交表单：有 id 走更新，否则走新增
const handleSubmit = async () => {
  try {
    if (formState.id) {
      await request.put('/notice', formState)
      message.success('修改成功')
    } else {
      await request.post('/notice', formState)
      message.success('添加成功')
    }
    modalVisible.value = false
    loadData()
  } catch (error) {
    console.error('提交失败：', error)
  }
}

// 查看详情：把当前行数据传给详情弹窗
const handleView = (record) => {
  currentRecord.value = record
  viewModalVisible.value = true
}

// 发布草稿：调用发布接口后刷新列表（状态变为已发布）
const handlePublish = async (id) => {
  try {
    await request.post(`/notice/publish/${id}`)
    message.success('发布成功')
    loadData()
  } catch (error) {
    console.error('发布失败：', error)
  }
}

// 删除确认：居中弹窗，确认后执行删除
const confirmDeleteRecord = (record) => {
  showDeleteConfirm({
    title: '删除公告',
    content: `确定删除公告「${record.title}」吗？删除后不可恢复。`,
    onOk: () => handleDelete(record.id)
  })
}

// 删除公告并刷新列表
const handleDelete = async (id) => {
  try {
    await request.delete(`/notice/${id}`)
    message.success('删除成功')
    loadData()
  } catch (error) {
    console.error('删除失败：', error)
  }
}

// 首次渲染加载公告列表
onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.notice-page {
  .search-form {
    margin-bottom: 16px;
  }

  .action-bar {
    margin-bottom: 16px;
  }
}
</style>

