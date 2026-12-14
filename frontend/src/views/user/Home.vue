<template>
  <div class="home">
    <el-carousel height="450px" class="banner">
      <el-carousel-item v-for="(img, index) in bannerImages" :key="index">
        <el-image :src="img" fit="cover" style="width: 100%; height: 100%;" />
      </el-carousel-item>
    </el-carousel>

    <div class="section">
      <h3>为您推荐</h3>
      <el-empty v-if="!loading && recommendations.length === 0" description="暂无推荐，快去购买和评价书籍吧！" />
      <el-row v-else :gutter="20" v-loading="loading">
        <el-col :span="6" v-for="item in recommendations" :key="item.id">
          <el-card shadow="hover" @click="$router.push('/user/products/' + item.id)">
            <el-image :src="getImageUrl(item.image)" fit="cover" style="height: 150px; width: 100%;" />
            <div class="product-info">
              <div class="name">{{ item.name }}</div>
              <div class="rating">
                <el-rate v-if="item.rating && item.rating > 0" :model-value="Number(item.rating)" disabled show-score text-color="#ff9900" score-template="{value}分" />
                <span v-else class="no-rating">暂无评分</span>
              </div>
              <div class="price">¥{{ formatPrice(item.price) }}</div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <div class="section">
      <h3>热门书籍</h3>
      <el-row :gutter="20">
        <el-col :span="6" v-for="item in hotProducts" :key="item.id">
          <el-card shadow="hover" @click="$router.push('/user/products/' + item.id)">
            <el-image :src="getImageUrl(item.image)" fit="cover" style="height: 150px; width: 100%;" />
            <div class="product-info">
              <div class="name">{{ item.name }}</div>
              <div class="rating">
                <el-rate v-if="item.rating && item.rating > 0" :model-value="Number(item.rating)" disabled show-score text-color="#ff9900" score-template="{value}分" />
                <span v-else class="no-rating">暂无评分</span>
              </div>
              <div class="price">¥{{ formatPrice(item.price) }}</div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { productApi, recommendationApi } from '../../api'
import DEFAULT_IMAGE from '../../assets/default_img.png'


const hotProducts = ref([])
const recommendations = ref([])
const loading = ref(false)

const bannerImages = [
  new URL('../../assets/images/1746709614347.jpg', import.meta.url).href,
  new URL('../../assets/images/1746709702268.jpg', import.meta.url).href,
  new URL('../../assets/images/1746709711779.jpg', import.meta.url).href
]

const getImageUrl = (image) => {
  if (!image) return DEFAULT_IMAGE
  if (image.startsWith('http')) return image
  return `http://localhost:8080${image}`
}

const formatPrice = (price) => {
  if (price == null) return '0.00'
  return Number(price).toFixed(2)
}

const loadRecommendations = async () => {
  loading.value = true
  try {
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
    if (!userInfo.id) {
      loading.value = false
      return
    }

    const recRes = await recommendationApi.getRecommendations(userInfo.id, 8)
    recommendations.value = recRes.data || []
  } catch (e) {
    console.error(e)
  }
  loading.value = false
}

onMounted(async () => {
  try {
    const prodRes = await productApi.getHot()
    hotProducts.value = prodRes.data?.slice(0, 8) || []
    
    // 加载推荐
    await loadRecommendations()
  } catch (e) {
    console.error(e)
  }
})
</script>

<style scoped>
.banner { margin-bottom: 30px; border-radius: 8px; overflow: hidden; }
.section { margin-top: 30px; }
.section h3 { margin-bottom: 20px; font-size: 18px; border-left: 4px solid #409eff; padding-left: 10px; }
.product-info { padding: 10px 0; }
.product-info .name { font-size: 14px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; margin-bottom: 5px; }
.product-info .rating { margin: 5px 0; min-height: 20px; }
.product-info .no-rating { color: #999; font-size: 12px; }
.product-info .price { color: #f56c6c; font-weight: bold; margin-top: 5px; }
.el-card { cursor: pointer; }
.el-col { margin-bottom: 20px; }
</style>
