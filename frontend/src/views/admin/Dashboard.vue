<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <el-icon class="icon" style="color: #409EFF"><User /></el-icon>
            <div class="info">
              <div class="value">{{ stats.totalUsers || 0 }}</div>
              <div class="label">用户总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <el-icon class="icon" style="color: #67C23A"><Goods /></el-icon>
            <div class="info">
              <div class="value">{{ stats.totalProducts || 0 }}</div>
              <div class="label">书籍总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <el-icon class="icon" style="color: #E6A23C"><List /></el-icon>
            <div class="info">
              <div class="value">{{ stats.totalOrders || 0 }}</div>
              <div class="label">订单总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <el-icon class="icon" style="color: #F56C6C"><Warning /></el-icon>
            <div class="info">
              <div class="value">{{ stats.restockingProducts || 0 }}</div>
              <div class="label">待补货书籍</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <el-icon class="icon" style="color: #909399"><Box /></el-icon>
            <div class="info">
              <div class="value">{{ stats.activeProducts || 0 }}</div>
              <div class="label">上架书籍</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <el-icon class="icon" style="color: #909399"><Box /></el-icon>
            <div class="info">
              <div class="value">{{ stats.offShelfProducts || 0 }}</div>
              <div class="label">下架书籍</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <el-icon class="icon" style="color: #67C23A"><SuccessFilled /></el-icon>
            <div class="info">
              <div class="value">{{ stats.completedOrders || 0 }}</div>
              <div class="label">已完成订单</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <el-icon class="icon" style="color: #F56C6C"><Money /></el-icon>
            <div class="info">
              <div class="value">¥{{ formatPrice(stats.totalSales) }}</div>
              <div class="label">销售总额</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- ECharts 图表区域 -->
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>书籍销量排行榜</span>
              <el-tag type="info" size="small">Top 10</el-tag>
            </div>
          </template>
          <div ref="salesChartRef" style="width: 100%; height: 400px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>订单状态分布</span>
              <el-tag type="info" size="small">实时数据</el-tag>
            </div>
          </template>
          <div ref="orderStatusChartRef" style="width: 100%; height: 400px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>书籍分类销售占比</span>
              <el-tag type="info" size="small">按分类统计</el-tag>
            </div>
          </template>
          <div ref="categoryChartRef" style="width: 100%; height: 400px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>销售额趋势</span>
              <el-tag type="info" size="small">近7天</el-tag>
            </div>
          </template>
          <div ref="trendChartRef" style="width: 100%; height: 400px;"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { User, Goods, List, Money, Warning, Box, SuccessFilled } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { statisticsApi, orderApi, productApi } from '../../api'

const stats = ref({})
const salesChartRef = ref(null)
const orderStatusChartRef = ref(null)
const categoryChartRef = ref(null)
const trendChartRef = ref(null)

let salesChart = null
let orderStatusChart = null
let categoryChart = null
let trendChart = null

const formatPrice = (price) => {
  if (price == null) return '0.00'
  return Number(price).toFixed(2)
}

// 初始化销量排行榜图表
const initSalesChart = (products) => {
  if (!salesChartRef.value) return
  
  salesChart = echarts.init(salesChartRef.value)
  
  const sortedProducts = [...products].sort((a, b) => (b.sales || 0) - (a.sales || 0)).slice(0, 10)
  
  const option = {
    title: {
      text: '销量分析',
      left: 'center',
      textStyle: {
        fontSize: 14,
        color: '#666'
      }
    },
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      },
      formatter: '{b}<br/>销量: {c} 本'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'value',
      name: '销量',
      axisLabel: {
        formatter: '{value} 本'
      }
    },
    yAxis: {
      type: 'category',
      data: sortedProducts.map(p => p.name.length > 10 ? p.name.substring(0, 10) + '...' : p.name),
      axisLabel: {
        interval: 0
      }
    },
    series: [{
      name: '销量',
      type: 'bar',
      data: sortedProducts.map(p => p.sales || 0),
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#83bff6' },
          { offset: 1, color: '#188df0' }
        ])
      },
      label: {
        show: true,
        position: 'right',
        formatter: '{c}'
      }
    }]
  }
  
  salesChart.setOption(option)
}

// 初始化订单状态分布图表
const initOrderStatusChart = (orders) => {
  if (!orderStatusChartRef.value) return
  
  orderStatusChart = echarts.init(orderStatusChartRef.value)
  
  const statusCount = {
    '待支付': 0,
    '已支付': 0,
    '已发货': 0,
    '已完成': 0,
    '已取消': 0
  }
  
  const statusMap = { 0: '待支付', 1: '已支付', 2: '已发货', 3: '已完成', 4: '已取消' }
  
  orders.forEach(order => {
    const statusText = statusMap[order.status]
    if (statusText) {
      statusCount[statusText]++
    }
  })
  
  const option = {
    title: {
      text: '订单状态统计',
      left: 'center',
      textStyle: {
        fontSize: 14,
        color: '#666'
      }
    },
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left',
      top: 'middle'
    },
    series: [{
      name: '订单状态',
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 10,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: {
        show: true,
        formatter: '{b}: {c}'
      },
      emphasis: {
        label: {
          show: true,
          fontSize: 16,
          fontWeight: 'bold'
        }
      },
      data: Object.entries(statusCount).map(([name, value]) => ({ name, value })),
      color: ['#fac858', '#5470c6', '#91cc75', '#73c0de', '#ee6666']
    }]
  }
  
  orderStatusChart.setOption(option)
}

// 初始化分类销售占比图表
const initCategoryChart = (products) => {
  if (!categoryChartRef.value) return
  
  categoryChart = echarts.init(categoryChartRef.value)
  
  const categoryStats = {}
  
  products.forEach(product => {
    const category = product.categoryName || '未分类'
    const sales = product.sales || 0
    if (!categoryStats[category]) {
      categoryStats[category] = 0
    }
    categoryStats[category] += sales
  })
  
  const option = {
    title: {
      text: '分类销售统计',
      left: 'center',
      textStyle: {
        fontSize: 14,
        color: '#666'
      }
    },
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} 本 ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: 'right',
      top: 'middle'
    },
    series: [{
      name: '销量',
      type: 'pie',
      radius: '60%',
      center: ['40%', '50%'],
      data: Object.entries(categoryStats).map(([name, value]) => ({ name, value })),
      emphasis: {
        itemStyle: {
          shadowBlur: 10,
          shadowOffsetX: 0,
          shadowColor: 'rgba(0, 0, 0, 0.5)'
        }
      },
      label: {
        formatter: '{b}\n{c} 本'
      },
      color: ['#5470c6', '#91cc75', '#fac858', '#ee6666', '#73c0de', '#3ba272', '#fc8452', '#9a60b4']
    }]
  }
  
  categoryChart.setOption(option)
}

// 初始化销售趋势图表
const initTrendChart = (orders) => {
  if (!trendChartRef.value) return
  
  trendChart = echarts.init(trendChartRef.value)
  
  // 计算近7天的真实数据
  const dates = []
  const salesData = []
  const ordersData = []
  
  // 创建日期映射
  const dateMap = {}
  
  for (let i = 6; i >= 0; i--) {
    const date = new Date()
    date.setDate(date.getDate() - i)
    date.setHours(0, 0, 0, 0)
    const dateKey = `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
    const displayDate = `${date.getMonth() + 1}/${date.getDate()}`
    
    dates.push(displayDate)
    dateMap[dateKey] = {
      sales: 0,
      count: 0
    }
  }
  
  // 统计每天的订单数和销售额（只统计已支付、已发货、已完成的订单）
  orders.forEach(order => {
    if (order.status >= 1 && order.status <= 3 && order.payTime) {
      const payDate = new Date(order.payTime)
      const dateKey = `${payDate.getFullYear()}-${String(payDate.getMonth() + 1).padStart(2, '0')}-${String(payDate.getDate()).padStart(2, '0')}`
      
      if (dateMap[dateKey] !== undefined) {
        dateMap[dateKey].sales += Number(order.totalAmount || 0)
        dateMap[dateKey].count += 1
      }
    }
  })
  
  // 填充数据数组
  Object.keys(dateMap).sort().forEach(key => {
    salesData.push(Math.round(dateMap[key].sales * 100) / 100)
    ordersData.push(dateMap[key].count)
  })
  
  const option = {
    title: {
      text: '销售趋势分析',
      left: 'center',
      textStyle: {
        fontSize: 14,
        color: '#666'
      }
    },
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross'
      },
      formatter: (params) => {
        let result = params[0].axisValue + '<br/>'
        params.forEach(item => {
          if (item.seriesName === '销售额') {
            result += `${item.marker}${item.seriesName}: ¥${item.value.toFixed(2)}<br/>`
          } else {
            result += `${item.marker}${item.seriesName}: ${item.value} 单<br/>`
          }
        })
        return result
      }
    },
    legend: {
      data: ['销售额', '订单数'],
      top: 30
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: dates
    },
    yAxis: [
      {
        type: 'value',
        name: '销售额(元)',
        position: 'left',
        axisLabel: {
          formatter: '¥{value}'
        }
      },
      {
        type: 'value',
        name: '订单数',
        position: 'right',
        axisLabel: {
          formatter: '{value} 单'
        }
      }
    ],
    series: [
      {
        name: '销售额',
        type: 'line',
        smooth: true,
        data: salesData,
        itemStyle: {
          color: '#5470c6'
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(84, 112, 198, 0.3)' },
            { offset: 1, color: 'rgba(84, 112, 198, 0.1)' }
          ])
        }
      },
      {
        name: '订单数',
        type: 'line',
        smooth: true,
        yAxisIndex: 1,
        data: ordersData,
        itemStyle: {
          color: '#91cc75'
        }
      }
    ]
  }
  
  trendChart.setOption(option)
}

// 窗口大小改变时重新渲染图表
const handleResize = () => {
  salesChart?.resize()
  orderStatusChart?.resize()
  categoryChart?.resize()
  trendChart?.resize()
}

onMounted(async () => {
  try {
    const [statsRes, productStatsRes, ordersRes, productsRes] = await Promise.all([
      statisticsApi.getStatistics(),
      statisticsApi.getProductStatistics(),
      orderApi.getList({ page: 0, size: 1000 }),
      productApi.getList({ page: 0, size: 1000 })
    ])
    
    stats.value = {
      ...statsRes.data,
      ...productStatsRes.data
    }
    
    const orders = ordersRes.data?.content || ordersRes.data || []
    const products = productsRes.data?.content || productsRes.data || []
    
    // 初始化所有图表
    initSalesChart(products)
    initOrderStatusChart(orders)
    initCategoryChart(products)
    initTrendChart(orders)
    
    // 监听窗口大小变化
    window.addEventListener('resize', handleResize)
  } catch (e) {
    console.error(e)
  }
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  salesChart?.dispose()
  orderStatusChart?.dispose()
  categoryChart?.dispose()
  trendChart?.dispose()
})
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 10px;
}

.stat-card .icon {
  font-size: 48px;
  margin-right: 20px;
}

.stat-card .info .value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
}

.stat-card .info .label {
  color: #999;
  margin-top: 5px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
