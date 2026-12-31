<!--
  宿舍楼管理页（路由 /building）
  以「搜索 + 分页表格 + 新增/编辑弹窗」的典型 CRUD 结构实现，
  支持按楼栋号、楼栋名称模糊查询，新增、编辑和删除宿舍楼信息。
-->
<template>
  <div class="building-page">
    <a-card>
      <!-- 搜索栏 -->
      <a-form layout="inline" :model="searchForm" class="search-form">
        <a-form-item label="楼栋号">
          <a-input v-model:value="searchForm.buildingNo" placeholder="请输入楼栋号" allow-clear />
        </a-form-item>
        <a-form-item label="楼栋名称">
          <a-input v-model:value="searchForm.buildingName" placeholder="请输入楼栋名称" allow-clear />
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
          新增楼栋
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
            <a-tag :color="record.type === '男生宿舍' ? 'blue' : 'pink'">
              {{ record.type }}
            </a-tag>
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
      @cancel="handleCancel"
    >
      <a-form :model="formState" :label-col="{ span: 6 }" :wrapper-col="{ span: 16 }">
        <a-form-item label="楼栋号" required>
          <a-input v-model:value="formState.buildingNo" placeholder="请输入楼栋号" />
        </a-form-item>
        <a-form-item label="楼栋名称" required>
          <a-input v-model:value="formState.buildingName" placeholder="请输入楼栋名称" />
        </a-form-item>
        <a-form-item label="楼层数">
          <a-input-number v-model:value="formState.floors" :min="1" placeholder="请输入楼层数" style="width: 100%" />
        </a-form-item>
        <a-form-item label="类型">
          <a-select v-model:value="formState.type" placeholder="请选择类型">
            <a-select-option value="男生宿舍">男生宿舍</a-select-option>
            <a-select-option value="女生宿舍">女生宿舍</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="负责人">
          <a-input v-model:value="formState.manager" placeholder="请输入负责人" />
        </a-form-item>
        <a-form-item label="负责人电话">
          <a-input v-model:value="formState.managerPhone" placeholder="请输入负责人电话" />
        </a-form-item>
        <a-form-item label="描述">
          <a-textarea v-model:value="formState.description" placeholder="请输入描述" :rows="3" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import {
  SearchOutlined,
  ReloadOutlined,
  PlusOutlined
} from '@ant-design/icons-vue'
import request from '@/utils/request'
import { showDeleteConfirm } from '@/utils/confirm'

// 搜索条件：楼栋号、楼栋名称（作为分页查询的附加参数）
const searchForm = reactive({
  buildingNo: '',
  buildingName: ''
})

// 表格列定义；type 与 action 列使用自定义插槽渲染（标签、操作按钮）
const columns = [
  { title: '楼栋号', dataIndex: 'buildingNo', key: 'buildingNo' },
  { title: '楼栋名称', dataIndex: 'buildingName', key: 'buildingName' },
  { title: '楼层数', dataIndex: 'floors', key: 'floors' },
  { title: '类型', dataIndex: 'type', key: 'type' },
  { title: '负责人', dataIndex: 'manager', key: 'manager' },
  { title: '负责人电话', dataIndex: 'managerPhone', key: 'managerPhone' },
  { title: '操作', key: 'action', width: 180 }
]

// 表格数据与加载状态
const dataSource = ref([])
const loading = ref(false)

// 分页配置（后端分页，total 由接口返回）
const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showQuickJumper: true,
  showTotal: total => `共 ${total} 条`
})

// 弹窗显示状态、标题与表单数据（同一个弹窗复用于新增和编辑）
const modalVisible = ref(false)
const modalTitle = ref('新增楼栋')
const formState = reactive({
  id: null,
  buildingNo: '',
  buildingName: '',
  floors: 1,
  type: '男生宿舍',
  manager: '',
  managerPhone: '',
  description: ''
})

// 分页查询楼栋列表，搜索条件随参数一并发给后端
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/building/page', {
      params: {
        pageNum: pagination.current,
        pageSize: pagination.pageSize,
        ...searchForm
      }
    })
    dataSource.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    console.error('加载数据失败：', error)
  } finally {
    loading.value = false
  }
}

// 查询：条件变化后必须回到第一页，否则可能停留在不存在的页码上
const handleSearch = () => {
  pagination.current = 1
  loadData()
}

// 重置：清空搜索条件后重新查询
const handleReset = () => {
  Object.assign(searchForm, {
    buildingNo: '',
    buildingName: ''
  })
  handleSearch()
}

// 表格分页/排序变化时，同步分页参数并重新加载
const handleTableChange = (pag) => {
  pagination.current = pag.current
  pagination.pageSize = pag.pageSize
  loadData()
}

// 打开新增弹窗：先把表单重置为默认值，避免残留上一次的编辑内容
const handleAdd = () => {
  modalTitle.value = '新增楼栋'
  Object.assign(formState, {
    id: null,
    buildingNo: '',
    buildingName: '',
    floors: 1,
    type: '男生宿舍',
    manager: '',
    managerPhone: '',
    description: ''
  })
  modalVisible.value = true
}

// 打开编辑弹窗：把当前行数据回填到表单
const handleEdit = (record) => {
  modalTitle.value = '编辑楼栋'
  Object.assign(formState, record)
  modalVisible.value = true
}

// 提交弹窗表单：有 id 说明是编辑（PUT），否则为新增（POST）
const handleSubmit = async () => {
  try {
    if (formState.id) {
      await request.put('/building', formState)
      message.success('修改成功')
    } else {
      await request.post('/building', formState)
      message.success('添加成功')
    }
    modalVisible.value = false
    loadData()
  } catch (error) {
    console.error('提交失败：', error)
  }
}

// 取消：仅关闭弹窗，不提交任何数据
const handleCancel = () => {
  modalVisible.value = false
}

// 删除确认：居中弹窗，确认后执行删除
const confirmDeleteRecord = (record) => {
  showDeleteConfirm({
    title: '删除宿舍楼',
    content: `确定删除宿舍楼「${record.buildingName}」（${record.buildingNo}）吗？删除后不可恢复。`,
    onOk: () => handleDelete(record.id)
  })
}

// 删除单条楼栋记录，成功后刷新列表
const handleDelete = async (id) => {
  try {
    await request.delete(`/building/${id}`)
    message.success('删除成功')
    loadData()
  } catch (error) {
    console.error('删除失败：', error)
  }
}

// 首次渲染时加载表格数据
onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.building-page {
  .search-form {
    margin-bottom: 16px;
  }

  .action-bar {
    margin-bottom: 16px;
  }
}
</style>

