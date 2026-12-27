<template>
  <div class="student-home">
    <!-- 欢迎卡片 -->
    <a-card class="welcome-card">
      <div class="welcome-inner">
        <a-avatar :size="64" class="welcome-avatar">
          <template #icon><UserOutlined /></template>
        </a-avatar>
        <div class="welcome-text">
          <h2>你好，{{ student.name }}</h2>
          <p>学号：{{ student.studentNo }}　|　{{ student.className }}　|　{{ student.major }}</p>
        </div>
        <a-button type="primary" size="large" @click="goBedSelect">
          <template #icon><AppstoreOutlined /></template>
          {{ student.roomId ? '更换床位' : '选择床位' }}
        </a-button>
      </div>
    </a-card>

    <!-- 信息区 -->
    <a-row :gutter="16" class="info-row">
      <a-col :span="12">
        <a-card title="我的宿舍">
          <a-empty v-if="!student.roomId" description="暂未选择宿舍床位" />
          <a-descriptions v-else :column="1" bordered size="small">
            <a-descriptions-item label="所在楼栋">
              {{ buildingName }}
            </a-descriptions-item>
            <a-descriptions-item label="房间号">
              {{ room.roomNo }}
            </a-descriptions-item>
            <a-descriptions-item label="楼层">
              {{ room.floor }} 层
            </a-descriptions-item>
            <a-descriptions-item label="床位号">
              {{ student.bedNo }} 号床
            </a-descriptions-item>
            <a-descriptions-item label="房间类型">
              {{ room.type }}
            </a-descriptions-item>
          </a-descriptions>
        </a-card>
      </a-col>

      <a-col :span="12">
        <a-card title="个人信息">
          <a-descriptions :column="1" bordered size="small">
            <a-descriptions-item label="姓名">{{ student.name }}</a-descriptions-item>
            <a-descriptions-item label="性别">{{ student.gender }}</a-descriptions-item>
            <a-descriptions-item label="联系电话">{{ student.phone || '未填写' }}</a-descriptions-item>
            <a-descriptions-item label="状态">{{ student.status }}</a-descriptions-item>
          </a-descriptions>
        </a-card>
      </a-col>
    </a-row>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { UserOutlined, AppstoreOutlined } from '@ant-design/icons-vue'
import request from '@/utils/request'

const router = useRouter()

const student = ref({})
const room = ref({})
const buildings = ref([])

const buildingName = computed(() => {
  const target = buildings.value.find((item) => item.id === room.value.buildingId)
  return target ? target.buildingName : '-'
})

const loadData = async () => {
  const infoRes = await request.get('/student-portal/info')
  student.value = infoRes.data

  if (student.value.roomId) {
    const [detailRes, buildingRes] = await Promise.all([
      request.get(`/student-portal/rooms/${student.value.roomId}`),
      request.get('/student-portal/buildings')
    ])
    room.value = detailRes.data.room
    buildings.value = buildingRes.data
  }
}

const goBedSelect = () => {
  router.push({ name: 'StudentBed' })
}

onMounted(loadData)
</script>

<style scoped lang="scss">
.welcome-card {
  margin-bottom: 16px;

  .welcome-inner {
    display: flex;
    align-items: center;
    gap: 20px;
  }

  .welcome-avatar {
    background: #1890ff;
    flex-shrink: 0;
  }

  .welcome-text {
    flex: 1;

    h2 {
      margin-bottom: 8px;
      color: #262626;
    }

    p {
      margin-bottom: 0;
      color: #8c8c8c;
    }
  }
}

.info-row {
  margin-top: 0;
}
</style>
