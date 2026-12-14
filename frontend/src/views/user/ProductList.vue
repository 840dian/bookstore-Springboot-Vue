<template>
  <div class="product-list">
    <el-row :gutter="20">
      <el-col :span="4">
        <el-card>
          <template #header>书籍分类</template>
          <el-menu @select="handleCategorySelect">
            <el-menu-item index="">全部书籍</el-menu-item>
            <el-menu-item v-for="cat in categories" :key="cat.id" :index="cat.id">{{ cat.name }}</el-menu-item>
          </el-menu>
        </el-card>
      </el-col>
      <el-col :span="20">
        <el-card>
          <div class="toolbar">
            <el-input v-model="keyword" placeholder="搜索书籍" style="width: 300px" @keyup.enter="loadProducts">
              <template #append><el-button @click="loadProducts">搜索</el-button></template>
            </el-input>
            <div class="sort-buttons">
              <el-button 
                type="text" 
                @click="handleSort('price')"
                :class="{ active: sortBy === 'price' }"
              >
                价格
                <ArrowUp v-if="sortBy === 'price' && sortOrder === 'asc'" class="sort-icon" />
                <ArrowDown v-else-if="sortBy === 'price' && sortOrder === 'desc'" class="sort-icon" />
              </el-button>
              <el-button 
                type="text" 
                @click="handleSort('rating')"
                :class="{ active: sortBy === 'rating' }"
              >
                评分
                <ArrowUp v-if="sortBy === 'rating' && sortOrder === 'asc'" class="sort-icon" />
                <ArrowDown v-else-if="sortBy === 'rating' && sortOrder === 'desc'" class="sort-icon" />
              </el-button>
              <el-button 
                type="text" 
                @click="resetSort"
                v-if="sortBy"
              >
                重置排序
              </el-button>
            </div>
          </div>
          <el-row :gutter="20">
            <el-col :span="6" v-for="item in products" :key="item.id">
              <el-card shadow="hover" class="product-card" @click="$router.push('/user/products/' + item.id)">
                <el-image :src="getImageUrl(item.image)" fit="cover" style="height: 180px; width: 100%;" />
                <div class="info">
                  <div class="name">{{ item.name }}</div>
                  <div class="desc">{{ item.description }}</div>
                  <div class="rating">
                    <el-rate v-if="item.rating && item.rating > 0" :model-value="Number(item.rating)" disabled show-score text-color="#ff9900" score-template="{value}分" />
                    <span v-else class="no-rating">暂无评分</span>
                  </div>
                  <div class="bottom">
                    <span class="price">¥{{ item.price }}</span>
                    <span class="stock">库存: {{ item.stock }}</span>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>
          <el-pagination v-model:current-page="page" :page-size="12" :total="total" layout="prev, pager, next" @current-change="loadProducts" style="margin-top: 20px; justify-content: center;" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { productApi, categoryApi } from '../../api'
import DEFAULT_IMAGE from '../../assets/default_img.png'
import { ArrowUp, ArrowDown } from '@element-plus/icons-vue'


const products = ref([])
const categories = ref([])
const keyword = ref('')
const categoryId = ref('')
const page = ref(1)
const total = ref(0)
const sortBy = ref('')
const sortOrder = ref('')

const getImageUrl = (image) => {
  if (!image) return DEFAULT_IMAGE
  if (image.startsWith('http')) return image
  return `http://localhost:8080${image}`
}

const loadProducts = async () => {
  try {
    const params = { 
      keyword: keyword.value, 
      categoryId: categoryId.value, 
      status: 1, 
      page: page.value - 1, 
      size: 12 
    }
    // 添加排序参数
    if (sortBy.value) {
      params.sortBy = sortBy.value
      params.sortOrder = sortOrder.value
    }
    const res = await productApi.getList(params)
    products.value = res.data?.content || res.data || []
    total.value = res.data?.totalElements || products.value.length
  } catch (e) { console.error(e) }
}

const loadCategories = async () => {
  try {
    const res = await categoryApi.getList()
    categories.value = res.data || []
  } catch (e) { console.error(e) }
}

const handleCategorySelect = (id) => {
  categoryId.value = id
  page.value = 1
  loadProducts()
}

const handleSort = (field) => {
  if (sortBy.value === field) {
    // 如果当前已经按该字段排序，则切换排序方向
    sortOrder.value = sortOrder.value === 'asc' ? 'desc' : 'asc'
  } else {
    // 否则按该字段升序排序
    sortBy.value = field
    sortOrder.value = 'asc'
  }
  page.value = 1
  loadProducts()
}

const resetSort = () => {
  sortBy.value = ''
  sortOrder.value = ''
  page.value = 1
  loadProducts()
}

onMounted(() => { loadProducts(); loadCategories() })
</script>

<style scoped>
.toolbar { margin-bottom: 20px; display: flex; align-items: center; gap: 20px; }
.sort-buttons { display: flex; align-items: center; gap: 10px; }
.sort-buttons .el-button { margin-left: 10px; }
.sort-buttons .el-button.active { color: #409EFF; }
.sort-icon { margin-left: 4px; font-size: 12px; }
.product-card { cursor: pointer; margin-bottom: 20px; }
.info { padding: 10px 0; }
.info .name { font-weight: bold; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.info .desc { color: #999; font-size: 12px; margin: 5px 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.info .rating { margin: 5px 0; min-height: 20px; }
.info .no-rating { color: #999; font-size: 12px; }
.info .bottom { display: flex; justify-content: space-between; align-items: center; }
.info .price { color: #f56c6c; font-size: 18px; font-weight: bold; }
.info .stock { color: #999; font-size: 12px; }
</style>
