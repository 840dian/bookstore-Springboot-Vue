<template>
  <div class="review-list">
    <div class="review-header">
      <h3>用户评价 ({{ total }})</h3>
    </div>
    <el-empty v-if="reviews.length === 0" description="暂无评价" />
    <div v-else class="reviews">
      <div v-for="review in reviews" :key="review.id" class="review-item">
        <div class="review-user">
          <el-avatar :size="40">{{ review.userName?.charAt(0) || 'U' }}</el-avatar>
          <div class="user-info">
            <div class="user-name">{{ review.userName || '匿名用户' }}</div>
            <el-rate v-model="review.rating" disabled show-score text-color="#ff9900" />
          </div>
          <div class="sentiment-info">
            <el-tag :type="getSentimentType(review.sentiment)" size="small">
              {{ getSentimentText(review.sentiment) }}
            </el-tag>
            <span class="sentiment-score">得分: {{ review.sentimentScore || 0 }}</span>
          </div>
          <div class="review-time">{{ formatTime(review.createTime) }}</div>
        </div>
        <div class="review-content">{{ review.content }}</div>
        <div v-if="review.images" class="review-images">
          <el-image v-for="(img, idx) in parseImages(review.images)" :key="idx" :src="img" :preview-src-list="parseImages(review.images)" fit="cover" class="review-img" />
        </div>
        <div v-if="review.images" class="review-images">
          <el-image v-for="(img, idx) in parseImages(review.images)" :key="idx" :src="img" :preview-src-list="parseImages(review.images)" fit="cover" class="review-img" />
        </div>
      </div>
    </div>
    <el-pagination v-if="total > pageSize" v-model:current-page="currentPage" :page-size="pageSize" :total="total" layout="prev, pager, next" @current-change="loadReviews" style="margin-top: 20px; justify-content: center;" />
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { reviewApi } from '../api'

const props = defineProps({
  productId: {
    type: Number,
    required: true
  }
})

const reviews = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const loadReviews = async () => {
  try {
    const res = await reviewApi.getProductReviews(props.productId, {
      status: 1,
      page: currentPage.value - 1,
      size: pageSize.value
    })
    reviews.value = res.data?.content || res.data || []
    total.value = res.data?.totalElements || reviews.value.length
  } catch (e) {
    console.error(e)
  }
}

const parseImages = (images) => {
  try {
    return JSON.parse(images)
  } catch {
    return []
  }
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleDateString('zh-CN')
}

const getSentimentText = (sentiment) => {
  const map = {
    'positive': '积极',
    'negative': '消极',
    'neutral': '中性'
  }
  return map[sentiment] || '未知'
}

const getSentimentType = (sentiment) => {
  const map = {
    'positive': 'success',
    'negative': 'danger',
    'neutral': 'info'
  }
  return map[sentiment] || 'info'
}

watch(() => props.productId, () => {
  currentPage.value = 1
  loadReviews()
})

onMounted(loadReviews)

defineExpose({ loadReviews })
</script>

<style scoped>
.review-list {
  padding: 20px;
  background: #fff;
  border-radius: 8px;
}

.review-header {
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
}

.review-header h3 {
  margin: 0;
  font-size: 18px;
  color: #333;
}

.reviews {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.review-item {
  padding: 20px;
  background: #fafafa;
  border-radius: 8px;
}

.review-user {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
}

.user-info {
  flex: 1;
  margin-left: 12px;
}

.user-name {
  font-weight: 500;
  margin-bottom: 4px;
}

.sentiment-info {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-left: auto;
  margin-right: 15px;
}

.sentiment-score {
  font-size: 12px;
  color: #666;
}

.review-time {
  color: #999;
  font-size: 13px;
}

.review-content {
  color: #666;
  line-height: 1.6;
  margin-bottom: 12px;
}

.review-images {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.review-img {
  width: 80px;
  height: 80px;
  border-radius: 4px;
  cursor: pointer;
}
</style>

