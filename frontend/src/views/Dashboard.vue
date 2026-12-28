<!--
  管理端首页 / 数据看板（路由 /dashboard，管理端默认首页）
  包含三部分：顶部统计卡片（学生数、楼栋数、床位占用）、
  两张 ECharts 饼图（性别分布、入住率）、以及各管理模块的快捷入口。
-->
<template>
  <div class="dashboard">
    <!-- 统计卡片行 -->
    <a-row :gutter="[16, 16]">
      <a-col :xs="24" :sm="12" :lg="8">
        <div class="stat-card stat-card-green">
          <div class="stat-icon">
            <UserOutlined />
          </div>
          <div class="stat-content">
            <div class="stat-title">学生总数</div>
            <div class="stat-value">{{ stats.studentCount }}</div>
          </div>
        </div>
      </a-col>

      <a-col :xs="24" :sm="12" :lg="8">
        <div class="stat-card stat-card-blue">
          <div class="stat-icon">
            <BankOutlined />
          </div>
          <div class="stat-content">
            <div class="stat-title">宿舍楼数量</div>
            <div class="stat-value">{{ stats.buildingCount }}</div>
          </div>
        </div>
      </a-col>

      <a-col :xs="24" :sm="12" :lg="8">
        <div class="stat-card stat-card-orange">
          <div class="stat-icon">
            <AppstoreOutlined />
          </div>
          <div class="stat-content">
            <div class="stat-title">已入住床位</div>
            <div class="stat-value">{{ stats.occupiedBeds }} / {{ stats.totalBeds }}</div>
          </div>
        </div>
      </a-col>
    </a-row>

    <!-- 图表行 -->
    <a-row :gutter="[16, 16]" :style="{ marginTop: '16px' }">
      <!-- 学生性别分布 -->
      <a-col :xs="24" :lg="12">
        <a-card title="学生性别分布" :bordered="false" class="chart-card">
          <v-chart :option="genderChartOption" style="height: 300px" autoresize />
        </a-card>
      </a-col>

      <!-- 宿舍入住率 -->
      <a-col :xs="24" :lg="12">
        <a-card title="宿舍入住率" :bordered="false" class="chart-card">
          <v-chart :option="occupancyChartOption" style="height: 300px" autoresize />
        </a-card>
      </a-col>
    </a-row>

    <!-- 快捷入口 -->
    <a-card title="快捷入口" :bordered="false" :style="{ marginTop: '16px' }" class="quick-access-card">
      <a-row :gutter="[16, 16]">
        <a-col :xs="12" :sm="8" :md="6" v-for="item in quickAccessItems" :key="item.key">
          <div class="quick-item" @click="handleQuickAccess(item.key)">
            <div class="quick-icon" :style="{ background: item.color }">
              <component :is="item.icon" />
            </div>
            <div class="quick-label">{{ item.label }}</div>
          </div>
        </a-col>
      </a-row>
    </a-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import {
  UserOutlined,
  BankOutlined,
  AppstoreOutlined,
  NotificationOutlined,
  TeamOutlined,
  HomeOutlined
} from '@ant-design/icons-vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { PieChart } from 'echarts/charts'
import {
  TitleComponent,
  TooltipComponent,
  LegendComponent
} from 'echarts/components'
import request from '@/utils/request'

// 注册 ECharts 组件
use([
  CanvasRenderer,
  PieChart,
  TitleComponent,
  TooltipComponent,
  LegendComponent
])

const router = useRouter()

// 统计数据
// 分别对应三张统计卡片：学生总数、宿舍楼数量、床位总数与已入住床位数
const stats = ref({
  studentCount: 0,
  buildingCount: 0,
  totalBeds: 0,
  occupiedBeds: 0
})

// 学生数据（用于按性别统计饼图）
const studentData = ref([])

// 入住率（真实数据，按房间床位汇总计算）
// 已入住 = 床位总数 - 剩余床位；总床位为 0 时返回 0，避免除零得到 NaN
const occupancyRate = computed(() => {
  if (stats.value.totalBeds === 0) return 0
  return Math.round((stats.value.occupiedBeds / stats.value.totalBeds) * 100)
})

// 快捷入口配置：key 即目标路由 name，color 为图标渐变背景
const quickAccessItems = [
  { key: 'Student', label: '学生管理', icon: UserOutlined, color: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
  { key: 'Building', label: '宿舍楼管理', icon: BankOutlined, color: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
  { key: 'Room', label: '房间管理', icon: HomeOutlined, color: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
  { key: 'Notice', label: '公告管理', icon: NotificationOutlined, color: 'linear-gradient(135deg, #30cfd0 0%, #330867 100%)' },
  { key: 'User', label: '用户管理', icon: TeamOutlined, color: 'linear-gradient(135deg, #a8edea 0%, #fed6e3 100%)' }
]

// 学生性别分布图表配置（按 gender 字段分别统计男/女生人数）
const genderChartOption = computed(() => ({
  tooltip: {
    trigger: 'item',
    formatter: '{a} <br/>{b}: {c} ({d}%)'
  },
  legend: {
    bottom: '5%',
    left: 'center'
  },
  series: [
    {
      name: '性别分布',
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 10,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: {
        show: false,
        position: 'center'
      },
      emphasis: {
        label: {
          show: true,
          fontSize: 24,
          fontWeight: 'bold'
        }
      },
      labelLine: {
        show: false
      },
      data: [
        {
          value: studentData.value.filter(s => s.gender === '男').length,
          name: '男生',
          itemStyle: { color: '#5470c6' }
        },
        {
          value: studentData.value.filter(s => s.gender === '女').length,
          name: '女生',
          itemStyle: { color: '#ee6666' }
        }
      ]
    }
  ]
}))

// 宿舍入住率图表配置（真实入住率）
// 用环形图表示：已入住占比 + 剩余空闲占比，中心文字显示百分比
const occupancyChartOption = computed(() => ({
  tooltip: {
    formatter: '{a} <br/>{b}: {c}%'
  },
  series: [
    {
      name: '入住率',
      type: 'pie',
      radius: ['50%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 10,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: {
        show: true,
        position: 'center',
        formatter: `${occupancyRate.value}%\n入住率`,
        fontSize: 20,
        fontWeight: 'bold',
        color: '#333'
      },
      emphasis: {
        label: {
          show: true,
          fontSize: 24
        }
      },
      labelLine: {
        show: false
      },
      data: [
        {
          value: occupancyRate.value,
          name: '已入住',
          itemStyle: {
            color: {
              type: 'linear',
              x: 0,
              y: 0,
              x2: 0,
              y2: 1,
              colorStops: [
                { offset: 0, color: '#91cc75' },
                { offset: 1, color: '#5ab54f' }
              ]
            }
          }
        },
        {
          value: 100 - occupancyRate.value,
          name: '空闲',
          itemStyle: { color: '#f0f0f0' }
        }
      ]
    }
  ]
}))

// 加载统计数据：三个接口并行请求，再在本地做汇总计算
const loadStats = async () => {
  try {
    const [students, buildings, rooms] = await Promise.all([
      request.get('/student/list'),
      request.get('/building/list'),
      request.get('/room/list')
    ])

    studentData.value = students.data || []
    const roomList = rooms.data || []

    stats.value.studentCount = studentData.value.length
    stats.value.buildingCount = buildings.data?.length || 0
    // 总床位：所有房间 bedCount 之和
    stats.value.totalBeds = roomList.reduce((sum, r) => sum + (r.bedCount || 0), 0)
    // 已入住：每间房「总床位 - 剩余床位」之和
    stats.value.occupiedBeds = roomList.reduce(
      (sum, r) => sum + ((r.bedCount || 0) - (r.availableBeds || 0)),
      0
    )
  } catch (error) {
    console.error('加载统计数据失败：', error)
  }
}

// 快捷访问：点击某一项跳转到对应管理页面
const handleQuickAccess = (key) => {
  router.push({ name: key })
}

// 进入页面即加载统计数据
onMounted(() => {
  loadStats()
})
</script>

<style scoped lang="scss">
.dashboard {
  // 统计卡片
  .stat-card {
    position: relative;
    display: flex;
    align-items: center;
    padding: 24px;
    background: #fff;
    border-radius: 12px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
    overflow: hidden;
    transition: all 0.3s;
    cursor: pointer;

    &:hover {
      transform: translateY(-4px);
      box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
    }

    &::before {
      content: '';
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      height: 4px;
      background: currentColor;
    }

    .stat-icon {
      width: 64px;
      height: 64px;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 32px;
      color: #fff;
      border-radius: 12px;
      margin-right: 16px;
    }

    .stat-content {
      flex: 1;

      .stat-title {
        font-size: 14px;
        color: #666;
        margin-bottom: 8px;
      }

      .stat-value {
        font-size: 28px;
        font-weight: bold;
        color: #333;
      }
    }
  }

  .stat-card-green {
    &::before {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    }

    .stat-icon {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    }
  }

  .stat-card-blue {
    &::before {
      background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
    }

    .stat-icon {
      background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
    }
  }

  .stat-card-orange {
    &::before {
      background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
    }

    .stat-icon {
      background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
    }
  }

  // 图表卡片
  .chart-card {
    border-radius: 12px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
    transition: all 0.3s;

    &:hover {
      box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
    }

    :deep(.ant-card-head) {
      border-bottom: 2px solid #f0f0f0;
      font-weight: 600;
    }

    :deep(.ant-card-body) {
      padding: 24px;
    }
  }

  // 快捷入口
  .quick-access-card {
    border-radius: 12px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);

    :deep(.ant-card-head) {
      border-bottom: 2px solid #f0f0f0;
      font-weight: 600;
    }

    .quick-item {
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 20px;
      background: #fff;
      border: 2px solid #f0f0f0;
      border-radius: 12px;
      cursor: pointer;
      transition: all 0.3s;

      &:hover {
        transform: translateY(-4px);
        border-color: #1890ff;
        box-shadow: 0 4px 12px rgba(24, 144, 255, 0.2);

        .quick-icon {
          transform: scale(1.1);
        }
      }

      .quick-icon {
        width: 56px;
        height: 56px;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 28px;
        color: #fff;
        border-radius: 12px;
        margin-bottom: 12px;
        transition: all 0.3s;
      }

      .quick-label {
        font-size: 14px;
        color: #333;
        font-weight: 500;
      }
    }
  }
}
</style>
