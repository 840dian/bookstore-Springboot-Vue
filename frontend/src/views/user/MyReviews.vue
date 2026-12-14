<template>
  <div class="my-reviews">
    <h2>我的评价</h2>
    <el-empty v-if="reviews.length === 0 && !loading" description="暂无评价记录" />
    <div v-else v-loading="loading" class="reviews-container">
      <div v-for="review in reviews" :key="review.id" class="review-card">
        <div class="review-main">
          <el-image 
            :src="getImageUrl(review.productImage)" 
            fit="cover" 
            class="product-image"
          >
            <template #error>
              <el-image 
                :src="DEFAULT_IMAGE" 
                fit="cover" 
                class="product-image"
              />
            </template>
          </el-image>
          
          <div class="review-details">
            <div class="review-header">
              <div class="product-info">
                <span class="product-name">{{ review.productName }}</span>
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
            <div class="review-actions">
              <el-button size="small" type="danger" @click="handleDelete(review)">删除</el-button>
            </div>
          </div>
        </div>
      </div>
    </div>
    <el-pagination v-if="total > pageSize" v-model:current-page="currentPage" :page-size="pageSize" :total="total" layout="prev, pager, next" @current-change="loadReviews" style="margin-top: 20px; justify-content: center;" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { reviewApi } from '../../api'
import DEFAULT_IMAGE from '../../assets/default_img.png'


const reviews = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const getImageUrl = (image) => {
  if (!image) return DEFAULT_IMAGE
  if (image.startsWith('http')) return image
  return `http://localhost:8080${image}`
}

const loadReviews = async () => {
  loading.value = true
  try {
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
    if (!userInfo.id) {
      ElMessage.error('请先登录')
      return
    }
    const res = await reviewApi.getUserReviews(userInfo.id, {
      page: currentPage.value - 1,
      size: pageSize.value
    })
    reviews.value = res.data?.content || res.data || []
    total.value = res.data?.totalElements || reviews.value.length
  } catch (e) {
    console.error(e)
  }
  loading.value = false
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
  return new Date(time).toLocaleString('zh-CN')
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

const handleDelete = async (review) => {
  try {
    await ElMessageBox.confirm('确认删除该评价？', '删除确认')
    await reviewApi.delete(review.id)
    ElMessage.success('删除成功')
    loadReviews()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(loadReviews)
</script>

<style scoped>
.my-reviews {
  padding: 20px;
}

h2 {
  margin: 0 0 20px;
  font-size: 20px;
  color: #333;
}

.reviews-container {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.review-card {
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.review-main {
  display: flex;
  gap: 16px;
}

.product-image {
  width: 100px;
  height: 100px;
  border-radius: 4px;
  flex-shrink: 0;
}

.review-details {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.review-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.product-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.product-name {
  font-weight: 500;
  color: #333;
}

.sentiment-info {
  display: flex;
  align-items: center;
  gap: 8px;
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
  margin-bottom: 12px;
}

.review-img {
  width: 80px;
  height: 80px;
  border-radius: 4px;
  cursor: pointer;
}

.review-actions {
  display: flex;
  justify-content: flex-end;
}
</style>

