<template>
  <div class="student-notice">
    <a-card title="公告查看" class="main-card">
      <a-spin :spinning="loading">
        <a-empty v-if="noticeList.length === 0" description="暂无公告" />
        <a-list v-else item-layout="horizontal" :data-source="noticeList">
          <template #renderItem="{ item }">
            <a-list-item class="notice-item" @click="openDetail(item.id)">
              <a-list-item-meta>
                <template #title>
                  <span class="notice-title">{{ item.title }}</span>
                </template>
                <template #avatar>
                  <a-tag :color="typeColor(item.type)">{{ item.type || '通知' }}</a-tag>
                </template>
                <template #description>
                  发布人：{{ item.publisher || '管理员' }}　|　发布时间：{{ formatTime(item.createTime) }}　|　浏览 {{ item.viewCount || 0 }} 次
                </template>
              </a-list-item-meta>
              <template #actions>
                <a-button type="link" size="small">查看详情</a-button>
              </template>
            </a-list-item>
          </template>
        </a-list>
      </a-spin>
    </a-card>

    <!-- 公告详情弹窗 -->
    <a-modal
      v-model:open="detailVisible"
      :title="currentNotice.title"
      :footer="null"
      width="640px"
    >
      <div class="detail-meta">
        <a-tag :color="typeColor(currentNotice.type)">{{ currentNotice.type || '通知' }}</a-tag>
        <span>发布人：{{ currentNotice.publisher || '管理员' }}</span>
        <span>发布时间：{{ formatTime(currentNotice.createTime) }}</span>
      </div>
      <a-divider style="margin: 12px 0" />
      <div class="detail-content" v-html="currentNotice.content"></div>
    </a-modal>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import request from '@/utils/request'

const loading = ref(false)
const noticeList = ref([])
const detailVisible = ref(false)
const currentNotice = ref({})

const formatTime = (time) => {
  if (!time) return '-'
  return String(time).replace('T', ' ').slice(0, 19)
}

const typeColor = (type) => {
  if (type === '公告') return 'blue'
  if (type === '新闻') return 'orange'
  return 'green'
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/student-portal/notices')
    noticeList.value = res.data || []
  } finally {
    loading.value = false
  }
}

const openDetail = async (id) => {
  const res = await request.get(`/student-portal/notices/${id}`)
  currentNotice.value = res.data
  detailVisible.value = true
  // 详情浏览后同步列表中的浏览次数
  const target = noticeList.value.find((item) => item.id === id)
  if (target) target.viewCount = res.data.viewCount
}

onMounted(loadData)
</script>

<style scoped lang="scss">
.main-card {
  min-height: 400px;
}

.notice-item {
  cursor: pointer;
  transition: background 0.3s;

  &:hover {
    background: #f6faff;
  }

  .notice-title {
    font-size: 15px;
    font-weight: 500;
    color: #262626;
  }
}

.detail-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  color: #8c8c8c;
  font-size: 13px;
}

.detail-content {
  line-height: 1.8;
  color: #333;

  :deep(p) {
    margin-bottom: 8px;
  }
}
</style>
