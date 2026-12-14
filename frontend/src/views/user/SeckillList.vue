<template>
  <div class="recommendation-page">
    <div class="welcome-banner">
      <div class="banner-content">
        <h1>为您推荐</h1>
        <p>基于您的购买历史和评价，为您精选优质书籍</p>
      </div>
    </div>

    <div class="stats-section" v-if="stats">
      <el-row :gutter="20">
        <el-col :span="8">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-item">
              <el-icon class="stat-icon" color="#409eff"><ShoppingCart /></el-icon>
              <div class="stat-info">
                <div class="stat-value">{{ stats.purchasedCount || 0 }}</div>
                <div class="stat-label">已购书籍</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-item">
              <el-icon class="stat-icon" color="#67c23a"><ChatDotRound /></el-icon>
              <div class="stat-info">
                <div class="stat-value">{{ stats.reviewCount || 0 }}</div>
                <div class="stat-label">评价数量</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-item">
              <el-icon class="stat-icon" color="#f56c6c"><Star /></el-icon>
              <div class="stat-info">
                <div class="stat-value">{{ stats.positiveCount || 0 }}</div>
                <div class="stat-label">积极评价</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <div class="section">
      <div class="section-header">
        <h3><el-icon><MagicStick /></el-icon> 为您推荐</h3>
        <span class="section-desc">基于余弦相似度算法和情感分析的智能推荐</span>
      </div>
      
      <el-empty v-if="!loading && recommendations.length === 0" description="暂无推荐，快去购买和评价书籍吧！" />
      
      <div v-loading="loading" v-else class="product-grid">
        <el-card 
          v-for="item in recommendations" 
          :key="item.id" 
          shadow="hover" 
          class="product-card"
          @click="$router.push('/user/products/' + item.id)"
        >
          <el-image 
            :src="item.image || 'https://via.placeholder.com/200x250?text=暂无图片'" 
            fit="cover" 
            class="product-image"
          >
            <template #error>
              <div class="image-slot">
                <el-icon><Picture /></el-icon>
                <span>暂无图片</span>
              </div>
            </template>
          </el-image>
          <div class="product-info">
            <div class="product-name" :title="item.name">{{ item.name }}</div>
            <div class="product-desc">{{ item.description || '暂无描述' }}</div>
            <div class="product-footer">
              <div class="product-price">¥{{ formatPrice(item.price) }}</div>
              <el-tag size="small" type="success">推荐</el-tag>
            </div>
            <div class="product-meta">
              <span><el-icon><Sell /></el-icon> 销量: {{ item.sales || 0 }}</span>
              <span><el-icon><Box /></el-icon> 库存: {{ item.stock || 0 }}</span>
            </div>
          </div>
        </el-card>
      </div>
    </div>

    <div class="section">
      <div class="section-header">
        <h3><el-icon><TrendCharts /></el-icon> 热门书籍</h3>
        <span class="section-desc">大家都在看</span>
      </div>
      <div class="product-grid">
        <el-card 
          v-for="item in hotProducts" 
          :key="item.id" 
          shadow="hover" 
          class="product-card"
          @click="$router.push('/user/products/' + item.id)"
        >
          <el-image 
            :src="item.image || 'https://via.placeholder.com/200x250?text=暂无图片'" 
            fit="cover" 
            class="product-image"
          >
            <template #error>
              <div class="image-slot">
                <el-icon><Picture /></el-icon>
                <span>暂无图片</span>
              </div>
            </template>
          </el-image>
          <div class="product-info">
            <div class="product-name" :title="item.name">{{ item.name }}</div>
            <div class="product-desc">{{ item.description || '暂无描述' }}</div>
            <div class="product-footer">
              <div class="product-price">¥{{ formatPrice(item.price) }}</div>
              <el-tag size="small" type="danger">热门</el-tag>
            </div>
            <div class="product-meta">
              <span><el-icon><Sell /></el-icon> 销量: {{ item.sales || 0 }}</span>
              <span><el-icon><Box /></el-icon> 库存: {{ item.stock || 0 }}</span>
            </div>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { 
  ShoppingCart, 
  ChatDotRound, 
  Star, 
  MagicStick, 
  TrendCharts, 
  Picture, 
  Sell, 
  Box 
} from '@element-plus/icons-vue'
import { productApi, recommendationApi } from '../../api'

const recommendations = ref([])
const hotProducts = ref([])
const stats = ref(null)
const loading = ref(false)

const formatPrice = (price) => {
  if (price == null) return '0.00'
  return Number(price).toFixed(2)
}

const loadRecommendations = async () => {
  loading.value = true
  try {
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
    if (!userInfo.id) {
      ElMessage.warning('请先登录以获取个性化推荐')
      loading.value = false
      return
    }

    // 获取推荐书籍
    const recRes = await recommendationApi.getRecommendations(userInfo.id, 8)
    recommendations.value = recRes.data || []

    // 获取统计信息
    const statsRes = await recommendationApi.getStats(userInfo.id)
    stats.value = statsRes.data || {}
  } catch (e) {
    console.error(e)
    ElMessage.error('加载推荐失败')
  }
  loading.value = false
}

const loadHotProducts = async () => {
  try {
    const res = await productApi.getHot(8)
    hotProducts.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  loadRecommendations()
  loadHotProducts()
})
</script>

<style scoped>
.recommendation-page {
  padding: 20px;
}

.welcome-banner {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  padding: 60px 40px;
  margin-bottom: 30px;
  color: white;
  text-align: center;
}

.banner-content h1 {
  font-size: 36px;
  margin: 0 0 10px;
  font-weight: bold;
}

.banner-content p {
  font-size: 16px;
  margin: 0;
  opacity: 0.9;
}

.stats-section {
  margin-bottom: 30px;
}

.stat-card {
  border-radius: 8px;
  cursor: default;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  font-size: 48px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #333;
  line-height: 1;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: #999;
}

.section {
  margin-bottom: 40px;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 2px solid #f0f0f0;
}

.section-header h3 {
  margin: 0;
  font-size: 20px;
  color: #333;
  display: flex;
  align-items: center;
  gap: 8px;
}

.section-desc {
  font-size: 13px;
  color: #999;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 20px;
}

.product-card {
  border-radius: 8px;
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
}

.product-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.15);
}

.product-image {
  width: 100%;
  height: 250px;
  border-radius: 4px;
}

.image-slot {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  background: #f5f5f5;
  color: #999;
  font-size: 12px;
}

.image-slot .el-icon {
  font-size: 48px;
  margin-bottom: 8px;
}

.product-info {
  padding: 12px 0 0;
}

.product-name {
  font-size: 15px;
  font-weight: 500;
  color: #333;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-desc {
  font-size: 12px;
  color: #999;
  margin-bottom: 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.product-price {
  font-size: 20px;
  color: #f56c6c;
  font-weight: bold;
}

.product-meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #999;
  padding-top: 8px;
  border-top: 1px solid #f0f0f0;
}

.product-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}
</style>
