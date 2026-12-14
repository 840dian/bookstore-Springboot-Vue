<template>
  <div class="order-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>订单管理</span>
          <div class="filter-group">
            <el-input 
              v-model="searchKeyword" 
              placeholder="订单号/用户名" 
              style="width: 200px; margin-right: 10px"
              @keyup.enter="loadOrders"
            />
            <el-button type="primary" @click="loadOrders">查询</el-button>
            <el-select v-model="statusFilter" placeholder="订单状态" clearable @change="loadOrders" style="width: 120px; margin-left: 10px">
              <el-option label="待支付" :value="0" />
              <el-option label="已支付" :value="1" />
              <el-option label="已发货" :value="2" />
              <el-option label="已完成" :value="3" />
              <el-option label="已取消" :value="4" />
            </el-select>
          </div>
        </div>
      </template>

      <el-table :data="orders" v-loading="loading">
        <el-table-column prop="orderNo" label="订单号" width="200" />
        <el-table-column prop="userName" label="用户" width="100" />
        <el-table-column prop="totalAmount" label="金额" width="80" />
        <el-table-column prop="orderType" label="类型" width="80">
          <template #default="{ row }">
            <el-tag :type="row.orderType === 1 ? 'danger' : ''">
              {{ row.orderType === 1 ? '抢购' : '普通' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" width="180">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="text" @click="showDetail(row)">详情</el-button>
            <el-button v-if="row.status === 1" type="text" @click="handleShip(row)">发货</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="page"
        v-model:page-size="size"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="loadOrders"
        style="margin-top: 20px"
      />
    </el-card>

    <!-- 订单详情对话框 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单号">{{ currentOrder.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="用户">{{ currentOrder.userName }}</el-descriptions-item>
        <el-descriptions-item label="总金额">¥{{ currentOrder.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ getStatusText(currentOrder.status) }}</el-descriptions-item>
        <el-descriptions-item label="下单时间">{{ formatDate(currentOrder.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="支付时间">{{ formatDate(currentOrder.payTime) }}</el-descriptions-item>
      </el-descriptions>
      <h4 style="margin: 20px 0 10px">书籍列表</h4>
      <el-table :data="currentOrder.items || []" size="small">
        <el-table-column prop="productName" label="书籍" />
        <el-table-column prop="price" label="单价" width="80" />
        <el-table-column prop="quantity" label="数量" width="60" />
        <el-table-column prop="subtotal" label="小计" width="80" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { orderApi } from '../../api'

const orders = ref([])
const loading = ref(false)
const searchKeyword = ref('')
const statusFilter = ref(null)
const page = ref(1)
const size = ref(10)
const total = ref(0)
const detailVisible = ref(false)
const currentOrder = ref({})

const getStatusType = (status) => {
  const types = { 0: 'warning', 1: 'primary', 2: 'info', 3: 'success', 4: 'danger' }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = { 0: '待支付', 1: '已支付', 2: '已发货', 3: '已完成', 4: '已取消' }
  return texts[status] || '未知'
}

const formatDate = (date) => {
  if (!date) return '-'
  return new Date(date).toLocaleString('zh-CN')
}

const loadOrders = async () => {
  loading.value = true
  try {
    const params = { page: page.value - 1, size: size.value }
    if (searchKeyword.value) params.keyword = searchKeyword.value
    if (statusFilter.value !== null) params.status = statusFilter.value
    const res = await orderApi.getList(params)
    orders.value = res.data?.content || res.data || []
    total.value = res.data?.totalElements || orders.value.length
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const showDetail = (row) => {
  currentOrder.value = row
  detailVisible.value = true
}

const handleShip = async (row) => {
  try {
    await orderApi.updateStatus(row.id, 2)
    ElMessage.success('发货成功')
    loadOrders()
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => loadOrders())
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
