<!--
  房间管理页（路由 /room）
  维护各宿舍楼下的房间信息，除常规 CRUD 外，还额外展示
  「床位情况（剩余/总数）」与「入住学生名单」，便于管理员掌握住宿分布。
  剩余床位由后端根据实际入住情况计算，前端只读展示。
-->
<template>
  <div class="room-page">
    <a-card>
      <!-- 搜索栏 -->
      <a-form layout="inline" :model="searchForm" class="search-form">
        <a-form-item label="所属楼栋">
          <a-select
            v-model:value="searchForm.buildingId"
            placeholder="请选择楼栋"
            allow-clear
            style="width: 200px"
          >
            <a-select-option v-for="item in buildingList" :key="item.id" :value="item.id">
              {{ item.buildingName }}
            </a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="房间号">
          <a-input v-model:value="searchForm.roomNo" placeholder="请输入房间号" allow-clear />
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
          新增房间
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
          <template v-if="column.key === 'buildingId'">
            {{ getBuildingName(record.buildingId) }}
          </template>
          <template v-else-if="column.key === 'beds'">
            <a-tag :color="record.availableBeds > 0 ? 'success' : 'error'">
              {{ record.availableBeds }} / {{ record.bedCount }}
            </a-tag>
          </template>
          <template v-else-if="column.key === 'students'">
            <span v-if="getRoomStudents(record.id).length === 0" class="text-muted">暂无入住</span>
            <a-tag
              v-for="stu in getRoomStudents(record.id)"
              :key="stu.id"
              color="blue"
              style="margin-bottom: 4px"
            >
              {{ stu.name }}（{{ stu.bedNo }}号床）
            </a-tag>
          </template>
          <template v-else-if="column.key === 'status'">
            <a-tag :color="record.status === '正常' ? 'success' : 'warning'">
              {{ record.status }}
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
        <a-form-item label="所属楼栋" required>
          <a-select v-model:value="formState.buildingId" placeholder="请选择楼栋">
            <a-select-option v-for="item in buildingList" :key="item.id" :value="item.id">
              {{ item.buildingName }}
            </a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="房间号" required>
          <a-input v-model:value="formState.roomNo" placeholder="请输入房间号" />
        </a-form-item>
        <a-form-item label="楼层">
          <a-input-number v-model:value="formState.floor" :min="1" placeholder="请输入楼层" style="width: 100%" />
        </a-form-item>
        <a-form-item label="床位总数">
          <a-input-number v-model:value="formState.bedCount" :min="1" placeholder="请输入床位总数" style="width: 100%" />
        </a-form-item>
        <a-form-item label="剩余床位">
          <a-input-number v-model:value="formState.availableBeds" disabled style="width: 100%" />
          <div class="form-tip">剩余床位由后端按入住情况自动计算，不可手工修改</div>
        </a-form-item>
        <a-form-item label="房间类型">
          <a-input v-model:value="formState.type" placeholder="请输入房间类型" />
        </a-form-item>
        <a-form-item label="状态">
          <a-select v-model:value="formState.status" placeholder="请选择状态">
            <a-select-option value="正常">正常</a-select-option>
            <a-select-option value="维修中">维修中</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="描述">
          <a-textarea v-model:value="formState.description" placeholder="请输入描述" :rows="3" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { message } from 'ant-design-vue'
import {
  SearchOutlined,
  ReloadOutlined,
  PlusOutlined
} from '@ant-design/icons-vue'
import request from '@/utils/request'
import { showDeleteConfirm } from '@/utils/confirm'

// 搜索条件：所属楼栋（下拉选择 id）+ 房间号
const searchForm = reactive({
  buildingId: undefined,
  roomNo: ''
})

// 楼栋下拉列表数据
const buildingList = ref([])

const columns = [
  { title: '所属楼栋', dataIndex: 'buildingId', key: 'buildingId' },
  { title: '房间号', dataIndex: 'roomNo', key: 'roomNo' },
  { title: '楼层', dataIndex: 'floor', key: 'floor' },
  { title: '床位情况', key: 'beds' },
  { title: '入住学生', key: 'students', width: 200 },
  { title: '房间类型', dataIndex: 'type', key: 'type' },
  { title: '状态', dataIndex: 'status', key: 'status' },
  { title: '操作', key: 'action', width: 180 }
]

// 全部学生，用于按房间展示入住名单
const studentList = ref([])

// 从学生列表中筛出属于指定房间的学生，模板中据此渲染入住标签
const getRoomStudents = (roomId) =>
  studentList.value.filter((item) => item.roomId === roomId)

// 加载全部学生，用于上方的分房间入住名单
const loadStudentList = async () => {
  const res = await request.get('/student/list')
  studentList.value = res.data || []
}

// 表格数据与加载状态
const dataSource = ref([])
const loading = ref(false)

// 分页配置（后端分页）
const pagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
  showSizeChanger: true,
  showQuickJumper: true,
  showTotal: total => `共 ${total} 条`
})

// 弹窗状态、标题与表单数据（新增与编辑共用同一个弹窗）
const modalVisible = ref(false)
const modalTitle = ref('新增房间')
const formState = reactive({
  id: null,
  buildingId: undefined,
  roomNo: '',
  floor: 1,
  bedCount: 4,
  availableBeds: 4,
  type: '标准间',
  status: '正常',
  description: ''
})

// 根据楼栋 id 反查楼栋名称，表格中不直接展示 id 而是展示名称
const getBuildingName = (buildingId) => {
  const building = buildingList.value.find(item => item.id === buildingId)
  return building ? building.buildingName : '-'
}

// 新增房间时剩余床位（展示用）随床位总数联动；编辑时以后端返回值为准
watch(() => formState.bedCount, (newCount) => {
  if (!formState.id && newCount != null) {
    formState.availableBeds = newCount
  }
})

// 加载楼栋下拉列表（搜索栏与新增表单共用）
const loadBuildingList = async () => {
  try {
    const res = await request.get('/building/list')
    buildingList.value = res.data || []
  } catch (error) {
    console.error('加载楼栋列表失败：', error)
  }
}

// 分页查询房间列表，搜索条件随参数一并发给后端
const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/room/page', {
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

// 查询：重置到第一页后按新条件检索
const handleSearch = () => {
  pagination.current = 1
  loadData()
}

// 重置：清空搜索条件并重新查询
const handleReset = () => {
  Object.assign(searchForm, {
    buildingId: undefined,
    roomNo: ''
  })
  handleSearch()
}

// 分页变化时更新页码并按页加载
const handleTableChange = (pag) => {
  pagination.current = pag.current
  pagination.pageSize = pag.pageSize
  loadData()
}

// 打开新增弹窗：表单恢复默认值（默认 4 人间）
const handleAdd = () => {
  modalTitle.value = '新增房间'
  Object.assign(formState, {
    id: null,
    buildingId: undefined,
    roomNo: '',
    floor: 1,
    bedCount: 4,
    availableBeds: 4,
    type: '标准间',
    status: '正常',
    description: ''
  })
  modalVisible.value = true
}

// 打开编辑弹窗：把当前行数据回填到表单
const handleEdit = (record) => {
  modalTitle.value = '编辑房间'
  Object.assign(formState, record)
  modalVisible.value = true
}

// 提交表单：有 id 为编辑（PUT），否则为新增（POST）
const handleSubmit = async () => {
  try {
    if (formState.id) {
      await request.put('/room', formState)
      message.success('修改成功')
    } else {
      await request.post('/room', formState)
      message.success('添加成功')
    }
    modalVisible.value = false
    loadData()
  } catch (error) {
    console.error('提交失败：', error)
  }
}

// 取消：关闭弹窗，不提交
const handleCancel = () => {
  modalVisible.value = false
}

// 删除确认：居中弹窗，确认后执行删除
const confirmDeleteRecord = (record) => {
  showDeleteConfirm({
    title: '删除房间',
    content: `确定删除「${getBuildingName(record.buildingId)} ${record.roomNo}室」吗？删除后不可恢复。`,
    onOk: () => handleDelete(record.id)
  })
}

// 删除房间，成功后刷新列表
const handleDelete = async (id) => {
  try {
    await request.delete(`/room/${id}`)
    message.success('删除成功')
    loadData()
  } catch (error) {
    console.error('删除失败：', error)
  }
}

// 首次进入：并行加载楼栋下拉、学生名单和房间列表
onMounted(() => {
  loadBuildingList()
  loadStudentList()
  loadData()
})
</script>

<style scoped lang="scss">
.room-page {
  .search-form {
    margin-bottom: 16px;
  }

  .action-bar {
    margin-bottom: 16px;
  }

  .form-tip {
    margin-top: 4px;
    font-size: 12px;
    color: #8c8c8c;
  }

  .text-muted {
    color: #8c8c8c;
  }
}
</style>

