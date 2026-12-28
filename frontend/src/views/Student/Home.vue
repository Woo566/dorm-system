<!--
  学生端首页（路由 /student-portal/home）
  展示当前登录学生的欢迎信息、宿舍信息（楼栋/房间/床位）和个人资料，
  顶部按钮可跳转到「选择床位」页面，未分配床位时提示先选房。
-->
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

// 当前登录学生的基本信息（含 roomId、bedNo）
const student = ref({})
// 该学生所住房间的详情（房间号、楼层、类型）
const room = ref({})
// 楼栋列表，用于把 room.buildingId 转成楼栋名称展示
const buildings = ref([])

// 楼栋名称：由房间的 buildingId 在楼栋列表中查找，找不到时显示 '-'
const buildingName = computed(() => {
  const target = buildings.value.find((item) => item.id === room.value.buildingId)
  return target ? target.buildingName : '-'
})

// 加载学生信息；已分配房间时再并行拉取房间详情与楼栋列表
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

// 跳转到选择/更换床位页面
const goBedSelect = () => {
  router.push({ name: 'StudentBed' })
}

// 页面加载即拉取学生与宿舍数据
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
