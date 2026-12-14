<template>
  <div class="product-detail" v-loading="loading">
    <el-card v-if="product">
      <el-row :gutter="40">
        <el-col :span="10">
          <el-image :src="getImageUrl(product.image)" fit="contain" style="width: 100%; height: 400px;" />
        </el-col>
        <el-col :span="14">
          <h1>{{ product.name }}</h1>
          <p class="desc">{{ product.description }}</p>
          <div class="rating-box">
            <template v-if="product.rating && product.rating > 0">
              <el-rate :model-value="Number(product.rating)" disabled show-score text-color="#ff9900" />
              <span class="rating-text">综合评分: {{ Number(product.rating).toFixed(1) }}分</span>
            </template>
            <span v-else class="no-rating">暂无评分</span>
          </div>
          <div class="price-box">
            <span class="label">价格</span>
            <span class="price">¥{{ product.price }}</span>
          </div>
          <div class="info-row"><span class="label">库存</span><span>{{ product.stock }} 件</span></div>
          <div class="info-row"><span class="label">分类</span><span>{{ product.categoryName || '未分类' }}</span></div>
          <div class="info-row">
            <span class="label">数量</span>
            <el-input-number v-model="quantity" :min="1" :max="product.stock" />
          </div>
          <div class="actions">
            <el-button type="primary" size="large" @click="handleBuy" :disabled="product.stock <= 0">立即购买</el-button>
            <el-button size="large" @click="handleFavorite">{{ isFavorite ? '取消收藏' : '收藏' }}</el-button>
          </div>
        </el-col>
      </el-row>
      <el-divider />
      <div class="detail-section">
        <h3>书籍详情</h3>
        <div v-html="product.richDescription || product.description || '暂无详情'"></div>
      </div>
      <el-divider />
      <review-list :product-id="product.id" ref="reviewListRef" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { productApi, orderApi } from '../../api'
import ReviewList from '../../components/ReviewList.vue'
import DEFAULT_IMAGE from '../../assets/default_img.png'


const route = useRoute()
const router = useRouter()
const product = ref(null)
const quantity = ref(1)
const loading = ref(false)
const isFavorite = ref(false)
const reviewListRef = ref(null)

const getImageUrl = (image) => {
  if (!image) return DEFAULT_IMAGE
  if (image.startsWith('http')) return image
  return `http://localhost:8080${image}`
}

const loadProduct = async () => {
  loading.value = true
  try {
    const res = await productApi.getDetail(route.params.id)
    product.value = res.data
    // 加载收藏状态
    await checkFavoriteStatus()
  } catch (e) { console.error(e) }
  loading.value = false
}

const checkFavoriteStatus = async () => {
  try {
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
    if (userInfo.id && product.value) {
      const res = await productApi.checkFavorite(userInfo.id, product.value.id)
      isFavorite.value = res.data || false
    }
  } catch (e) {
    console.error(e)
    isFavorite.value = false
  }
}

const handleBuy = async () => {
  try {
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
    if (!userInfo.id) {
      ElMessage.error('请先登录')
      return
    }

    const orderData = {
      userId: userInfo.id,
      userName: userInfo.username || userInfo.nickname || userInfo.mobile,
      orderType: 0, // 普通订单
      items: [{
        productId: product.value.id,
        productName: product.value.name,
        productImage: product.value.image,
        price: product.value.price,
        quantity: quantity.value
      }]
    }

    await orderApi.create(orderData)
    ElMessage.success('下单成功')
    router.push('/user/orders')
  } catch (e) {
    ElMessage.error('下单失败')
  }
}

const handleFavorite = async () => {
  try {
    if (isFavorite.value) {
      await productApi.removeFavorite(product.value.id)
      isFavorite.value = false
      ElMessage.success('已取消收藏')
    } else {
      await productApi.addFavorite(product.value.id)
      isFavorite.value = true
      ElMessage.success('收藏成功')
    }
  } catch (e) { console.error(e) }
}

onMounted(loadProduct)
</script>

<style scoped>
h1 { margin: 0 0 10px; font-size: 24px; }
.desc { color: #666; margin-bottom: 20px; }
.rating-box { margin-bottom: 20px; display: flex; align-items: center; gap: 10px; min-height: 24px; }
.rating-text { color: #ff9900; font-weight: bold; font-size: 16px; }
.no-rating { color: #999; font-size: 14px; }
.price-box { background: #fff4e5; padding: 15px; margin-bottom: 20px; }
.price-box .price { font-size: 28px; color: #f56c6c; font-weight: bold; }
.info-row { margin-bottom: 15px; display: flex; align-items: center; }
.label { color: #999; width: 60px; }
.actions { margin-top: 30px; }
.detail-section { margin-top: 20px; }
.detail-section h3 { margin-bottom: 15px; }
</style>
