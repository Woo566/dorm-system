<template>
  <div class="bed-select">
    <a-card title="选择宿舍床位" class="main-card">
      <!-- 第一步：选择楼栋 -->
      <div class="step-block">
        <div class="step-title">第一步：选择宿舍楼</div>
        <a-radio-group
          v-model:value="buildingId"
          button-style="solid"
          @change="loadRooms"
        >
          <a-radio-button
            v-for="item in buildings"
            :key="item.id"
            :value="item.id"
          >
            {{ item.buildingName }}（{{ item.type }}）
          </a-radio-button>
        </a-radio-group>
      </div>

      <!-- 第二步：选择房间 -->
      <div class="step-block">
        <div class="step-title">第二步：选择房间</div>
        <a-empty v-if="rooms.length === 0" description="该楼栋暂无可选房间" />
        <a-row v-else :gutter="[16, 16]">
          <a-col
            v-for="item in rooms"
            :key="item.id"
            :xs="24"
            :sm="12"
            :md="8"
            :lg="6"
          >
            <div
              class="room-card"
              :class="{ current: item.id === student.roomId }"
              @click="openBedModal(item.id)"
            >
              <div class="room-no">{{ item.roomNo }} 室</div>
              <div class="room-meta">{{ item.floor }} 层 · {{ item.type }}</div>
              <div class="room-beds">
                剩余床位：<b>{{ item.availableBeds }}</b> / {{ item.bedCount }}
              </div>
              <div v-if="item.id === student.roomId" class="current-tag">我的房间</div>
            </div>
          </a-col>
        </a-row>
      </div>
    </a-card>

    <!-- 第三步：选择床位 -->
    <a-modal
      v-model:open="bedModalOpen"
      :title="`${currentRoom.roomNo} 室床位选择`"
      :footer="null"
      @cancel="bedModalOpen = false"
    >
      <a-spin :spinning="detailLoading">
        <div class="bed-grid">
          <div
            v-for="bedNo in currentRoom.bedCount"
            :key="bedNo"
            class="bed-item"
            :class="getBedClass(bedNo)"
            @click="chooseBed(bedNo)"
          >
            <AppstoreOutlined />
            <span>{{ bedNo }} 号床</span>
          </div>
        </div>
        <div class="bed-legend">
          <span><i class="dot available"></i> 可选</span>
          <span><i class="dot occupied"></i> 已占用</span>
          <span><i class="dot current"></i> 我的床位</span>
        </div>
      </a-spin>
    </a-modal>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { message, Modal } from 'ant-design-vue'
import { AppstoreOutlined } from '@ant-design/icons-vue'
import request from '@/utils/request'

const buildings = ref([])
const rooms = ref([])
const student = ref({})

const buildingId = ref(null)
const bedModalOpen = ref(false)
const detailLoading = ref(false)
const currentRoom = ref({})
const occupiedBeds = ref([])

const loadBuildings = async () => {
  const res = await request.get('/student-portal/buildings')
  buildings.value = res.data
  if (buildings.value.length > 0) {
    buildingId.value = buildings.value[0].id
    await loadRooms()
  }
}

const loadStudent = async () => {
  const res = await request.get('/student-portal/info')
  student.value = res.data
}

const loadRooms = async () => {
  if (!buildingId.value) return
  const res = await request.get('/student-portal/rooms', {
    params: { buildingId: buildingId.value }
  })
  rooms.value = res.data
}

const openBedModal = async (roomId) => {
  bedModalOpen.value = true
  detailLoading.value = true
  try {
    const res = await request.get(`/student-portal/rooms/${roomId}`)
    currentRoom.value = res.data.room
    occupiedBeds.value = res.data.occupiedBeds
  } finally {
    detailLoading.value = false
  }
}

const isOccupied = (bedNo) => occupiedBeds.value.includes(bedNo)
const isCurrent = (bedNo) =>
  currentRoom.value.id === student.value.roomId && bedNo === student.value.bedNo

const getBedClass = (bedNo) => ({
  occupied: isOccupied(bedNo) && !isCurrent(bedNo),
  current: isCurrent(bedNo)
})

const chooseBed = (bedNo) => {
  if (isOccupied(bedNo)) {
    message.warning('该床位已被占用，请选择其他床位')
    return
  }
  if (isCurrent(bedNo)) {
    message.info('这已是你的当前床位')
    return
  }

  Modal.confirm({
    title: '确认选择床位',
    content: `确认选择 ${currentRoom.value.roomNo} 室 ${bedNo} 号床吗？`,
    okText: '确认',
    cancelText: '取消',
    onOk: async () => {
      await request.post('/student-portal/select-bed', {
        roomId: currentRoom.value.id,
        bedNo
      })
      message.success('床位选择成功')
      bedModalOpen.value = false
      await Promise.all([loadRooms(), loadStudent()])
    }
  })
}

onMounted(() => {
  loadBuildings()
  loadStudent()
})
</script>

<style scoped lang="scss">
.step-block {
  margin-bottom: 28px;

  &:last-child {
    margin-bottom: 0;
  }
}

.step-title {
  font-size: 15px;
  font-weight: 500;
  margin-bottom: 14px;
  color: #262626;
}

.room-card {
  position: relative;
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  padding: 18px 16px;
  cursor: pointer;
  transition: all 0.3s;
  background: #fff;

  &:hover {
    border-color: #1890ff;
    box-shadow: 0 4px 12px rgba(24, 144, 255, 0.15);
    transform: translateY(-2px);
  }

  &.current {
    border-color: #52c41a;
    background: #f6ffed;
  }

  .room-no {
    font-size: 18px;
    font-weight: bold;
    color: #262626;
    margin-bottom: 6px;
  }

  .room-meta {
    font-size: 13px;
    color: #8c8c8c;
    margin-bottom: 8px;
  }

  .room-beds {
    font-size: 13px;
    color: #595959;

    b {
      color: #1890ff;
      font-size: 15px;
    }
  }

  .current-tag {
    position: absolute;
    top: 0;
    right: 12px;
    background: #52c41a;
    color: #fff;
    font-size: 12px;
    padding: 2px 8px;
    border-radius: 0 0 4px 4px;
  }
}

.bed-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 14px;
  margin-bottom: 18px;
}

.bed-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 18px 0;
  border: 1px solid #d9d9d9;
  border-radius: 8px;
  cursor: pointer;
  color: #595959;
  transition: all 0.3s;

  :deep(.anticon) {
    font-size: 26px;
  }

  &:hover {
    border-color: #1890ff;
    color: #1890ff;
  }

  &.occupied {
    background: #f5f5f5;
    color: #bfbfbf;
    border-color: #e8e8e8;
    cursor: not-allowed;

    &:hover {
      border-color: #e8e8e8;
      color: #bfbfbf;
    }
  }

  &.current {
    background: #f6ffed;
    border-color: #52c41a;
    color: #52c41a;
  }
}

.bed-legend {
  display: flex;
  justify-content: center;
  gap: 24px;
  font-size: 13px;
  color: #8c8c8c;

  .dot {
    display: inline-block;
    width: 10px;
    height: 10px;
    border-radius: 50%;
    margin-right: 4px;

    &.available {
      background: #fff;
      border: 1px solid #d9d9d9;
    }

    &.occupied {
      background: #bfbfbf;
    }

    &.current {
      background: #52c41a;
    }
  }
}
</style>
