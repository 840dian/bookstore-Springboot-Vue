<template>
  <div class="my-orders">
    <el-tabs v-model="activeTab" @tab-change="loadOrders">
      <el-tab-pane label="全部" name="all" />
      <el-tab-pane label="待支付" name="pending" />
      <el-tab-pane label="已支付" name="paid" />
      <el-tab-pane label="待收货" name="shipped" />
      <el-tab-pane label="已完成" name="completed" />
      <el-tab-pane label="已取消" name="cancelled" />
    </el-tabs>
    
    <div v-loading="loading" class="orders-container">
      <el-empty v-if="orders.length === 0" description="暂无订单" />
      <div v-else class="order-list">
        <el-card v-for="order in orders" :key="order.id" class="order-card" shadow="hover">
          <div class="order-header">
            <div class="order-info">
              <span class="order-no">订单号: {{ order.orderNo }}</span>
              <span class="order-time">{{ formatTime(order.createTime) }}</span>
            </div>
            <el-tag :type="statusType(order.status)">{{ statusText(order.status) }}</el-tag>
          </div>
          
          <el-divider style="margin: 12px 0;" />
          
          <div class="order-items">
            <div v-for="item in order.items" :key="item.productId" class="order-item">
              <el-image 
                :src="getImageUrl(item.productImage)" 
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
              <div class="item-info">
                <div class="product-name">{{ item.productName }}</div>
                <div class="product-price">¥{{ item.price }}</div>
              </div>
              <div class="item-quantity">x{{ item.quantity }}</div>
            </div>
          </div>
          
          <el-divider style="margin: 12px 0;" />
          
          <div class="order-footer">
            <div class="total-amount">
              <span>订单总额:</span>
              <span class="amount">¥{{ order.totalAmount }}</span>
            </div>
            <div class="order-actions">
              <el-button v-if="order.status === 0" type="primary" size="small" @click="handlePay(order)">支付</el-button>
              <el-button v-if="order.status === 0" size="small" @click="handleCancel(order)">取消订单</el-button>
              <el-button v-if="order.status === 2" type="success" size="small" @click="handleConfirm(order)">确认收货</el-button>
              <el-button 
                v-if="order.status === 3" 
                type="warning" 
                size="small" 
                :disabled="reviewedOrders.has(order.id)"
                @click="handleReview(order)"
              >
                {{ reviewedOrders.has(order.id) ? '已评价' : '评价' }}
              </el-button>
            </div>
          </div>
        </el-card>
      </div>
    </div>
    
    <el-pagination 
      v-if="total > 10" 
      v-model:current-page="page" 
      :page-size="10" 
      :total="total" 
      layout="prev, pager, next" 
      @current-change="loadOrders" 
      style="margin-top: 20px; justify-content: center;" 
    />
  </div>

  <!-- 评价对话框 -->
  <review-dialog v-model="showReviewDialog" :order="currentOrder" :order-item="currentOrderItem" @success="handleReviewSuccess" />
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { orderApi, reviewApi } from '../../api'
import ReviewDialog from '../../components/ReviewDialog.vue'
import DEFAULT_IMAGE from '../../assets/default_img.png'


const activeTab = ref('all')
const orders = ref([])
const loading = ref(false)
const page = ref(1)
const total = ref(0)
const showReviewDialog = ref(false)
const currentOrder = ref(null)
const currentOrderItem = ref(null)
const reviewedOrders = ref(new Set())

const statusMap = { 0: '待支付', 1: '已支付', 2: '已发货', 3: '已完成', 4: '已取消' }
const statusTypeMap = { 0: 'warning', 1: 'primary', 2: 'info', 3: 'success', 4: 'danger' }
const statusText = (s) => statusMap[s] || '未知'
const statusType = (s) => statusTypeMap[s] || 'info'
const formatTime = (t) => t ? new Date(t).toLocaleString() : ''

const getImageUrl = (image) => {
  if (!image) return DEFAULT_IMAGE
  if (image.startsWith('http')) return image
  return `http://localhost:8080${image}`
}

const loadOrders = async () => {
  loading.value = true
  try {
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
    const userId = userInfo.id
    if (!userId) {
      ElMessage.error('请先登录')
      return
    }
    const status = activeTab.value === 'all' ? undefined : { pending: 0, paid: 1, shipped: 2, completed: 3, cancelled: 4 }[activeTab.value]
    const res = await orderApi.getList({ userId, status, page: page.value - 1, size: 10 })
    orders.value = res.data?.content || res.data || []
    total.value = res.data?.totalElements || orders.value.length
    
    // 检查已完成订单的评价状态
    await checkReviewStatus()
  } catch (e) { console.error(e) }
  loading.value = false
}

const checkReviewStatus = async () => {
  reviewedOrders.value.clear()
  for (const order of orders.value) {
    if (order.status === 3) {
      try {
        const res = await reviewApi.getByOrderId(order.id)
        if (res.data) {
          reviewedOrders.value.add(order.id)
        }
      } catch (e) {
        // 未评价
      }
    }
  }
}

const handlePay = async (order) => {
  try {
    await ElMessageBox.confirm('确认支付该订单？', '支付确认')
    await orderApi.pay(order.id)
    ElMessage.success('支付成功')
    loadOrders()
  } catch (e) { if (e !== 'cancel') ElMessage.error('支付失败') }
}

const handleCancel = async (order) => {
  try {
    await ElMessageBox.confirm('确认取消该订单？', '取消确认')
    await orderApi.cancel(order.id)
    ElMessage.success('已取消')
    loadOrders()
  } catch (e) { if (e !== 'cancel') ElMessage.error('取消失败') }
}

const handleConfirm = async (order) => {
  try {
    await ElMessageBox.confirm('确认已收到书籍？', '确认收货')
    await orderApi.updateStatus(order.id, 3)
    ElMessage.success('确认收货成功')
    loadOrders()
  } catch (e) { if (e !== 'cancel') ElMessage.error('确认收货失败') }
}

const handleReview = async (order) => {
  // 检查是否已评价
  try {
    const res = await reviewApi.getByOrderId(order.id)
    if (res.data) {
      ElMessage.warning('该订单已评价过')
      return
    }
  } catch (e) {
    // 未评价，继续
  }

  // 如果订单有多个商品，选择第一个进行评价
  if (order.items && order.items.length > 0) {
    currentOrder.value = order
    currentOrderItem.value = order.items[0]
    showReviewDialog.value = true
  } else {
    ElMessage.error('订单信息异常')
  }
}

const handleReviewSuccess = () => {
  ElMessage.success('感谢您的评价！')
  loadOrders()
}

onMounted(loadOrders)
</script>

<style scoped>
.my-orders {
  padding: 20px;
}

.orders-container {
  min-height: 400px;
}

.order-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.order-card {
  border-radius: 8px;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.order-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.order-no {
  font-size: 14px;
  color: #333;
  font-weight: 500;
}

.order-time {
  font-size: 12px;
  color: #999;
}

.order-items {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.order-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.product-image {
  width: 80px;
  height: 80px;
  border-radius: 4px;
  flex-shrink: 0;
}

.item-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.product-name {
  font-size: 14px;
  color: #333;
  font-weight: 500;
}

.product-price {
  font-size: 14px;
  color: #f56c6c;
  font-weight: 500;
}

.item-quantity {
  font-size: 14px;
  color: #666;
  margin-right: 20px;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.total-amount {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
}

.total-amount .amount {
  font-size: 18px;
  color: #f56c6c;
  font-weight: bold;
}

.order-actions {
  display: flex;
  gap: 8px;
}
</style>
