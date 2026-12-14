import axios from 'axios'
import { ElMessage } from 'element-plus'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器
api.interceptors.request.use(config => {
  const token = localStorage.getItem('adminToken') || localStorage.getItem('userToken')
  if (token) {
    config.headers['Authorization'] = `Bearer ${token}`
  }
  return config
})

// 响应拦截器
api.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200 && res.code !== 1) {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(res)
    }
    return res
  },
  error => {
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

// 书籍API
export const productApi = {
  getList: (params) => api.get('/products', { params }),
  getDetail: (id) => api.get(`/products/${id}`),
  getHot: (limit = 10) => api.get('/products/hot', { params: { limit } }),
  createProduct: (data) => api.post('/products', data),
  updateProduct: (id, data) => api.put(`/products/${id}`, data),
  deleteProduct: (id) => api.delete(`/products/${id}`),
  addFavorite: (productId) => {
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
    return api.post('/products/favorite', null, { params: { userId: userInfo.id, productId } })
  },
  removeFavorite: (productId) => {
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
    return api.delete('/products/favorite', { params: { userId: userInfo.id, productId } })
  },
  getFavorites: () => {
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
    return api.get(`/products/favorite/${userInfo.id}`)
  },
  checkFavorite: (userId, productId) => {
    return api.get('/products/favorite/check', { params: { userId, productId } })
  }
}

// 分类API
export const categoryApi = {
  getList: () => api.get('/categories'),
  create: (data) => api.post('/categories', data),
  delete: (id) => api.delete(`/categories/${id}`)
}

// 抢购API
export const seckillApi = {
  getList: (params) => api.get('/seckills', { params }),
  getDetail: (id) => api.get(`/seckills/${id}`),
  createSeckill: (data) => api.post('/seckills', data),
  deleteSeckill: (id) => api.delete(`/seckills/${id}`),
  doSeckill: (seckillData) => {
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
    return api.post('/orders/seckill', null, {
      params: {
        userId: userInfo.id,
        userName: userInfo.username || userInfo.nickname || userInfo.mobile,
        seckillId: seckillData.id,
        productId: seckillData.productId,
        productName: seckillData.productName,
        productImage: seckillData.productImage,
        price: seckillData.seckillPrice
      }
    })
  }
}

// 订单API
export const orderApi = {
  getList: (params) => api.get('/orders', { params }),
  getDetail: (id) => api.get(`/orders/${id}`),
  create: (data) => api.post('/orders', data),
  pay: (id) => api.put(`/orders/${id}/pay`),
  cancel: (id) => api.put(`/orders/${id}/cancel`),
  updateStatus: (id, status) => api.put(`/orders/${id}/status`, null, { params: { status } }),
  delete: (id) => api.delete(`/orders/${id}`)
}

// 用户API
export const userApi = {
  login: (mobile, password) => api.post('/user/login', null, { params: { mobile, password } }),
  register: (mobile, password, username) => api.post('/user/register', null, { params: { mobile, password, username } }),
  logout: (token) => api.post('/user/logout', null, { params: { token } }),
  getInfo: () => {
    const token = localStorage.getItem('userToken')
    return api.get('/user/info', { params: { token } })
  },
  updateInfo: (data) => api.put('/user/info', data),
  changePassword: (data) => api.put('/user/password', data),
  getList: (params) => api.get('/users', { params }),
  getDetail: (id) => api.get(`/users/${id}`),
  create: (data) => api.post('/users', data),
  updateStatus: (id, status) => api.put(`/users/${id}/status`, null, { params: { status } })
}

// 管理员API
export const adminApi = {
  login: (username, password) => api.post('/admin/login', null, { params: { username, password } }),
  logout: (token) => api.post('/admin/logout', null, { params: { token } }),
  getAdminInfo: (token) => api.get('/admin/info', { params: { token } }),
  getLogs: (params) => api.get('/admin/logs', { params })
}

// 统计API
export const statisticsApi = {
  getStatistics: () => api.get('/statistics'),
  getProductStatistics: () => api.get('/products/statistics')
}

// 文件上传API
export const uploadApi = {
  uploadFile: (file) => {
    const formData = new FormData()
    formData.append('file', file)
    return api.post('/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  }
}

// 评论API
export const reviewApi = {
  create: (data) => api.post('/reviews', data),
  getById: (id) => api.get(`/reviews/${id}`),
  getByOrderId: (orderId) => api.get(`/reviews/order/${orderId}`),
  getUserReviews: (userId, params) => api.get(`/reviews/user/${userId}`, { params }),
  getProductReviews: (productId, params) => api.get(`/reviews/product/${productId}`, { params }),
  getList: (params) => api.get('/reviews', { params }),
  update: (id, data) => api.put(`/reviews/${id}`, data),
  delete: (id) => api.delete(`/reviews/${id}`),
  getProductStatistics: (productId) => api.get(`/reviews/product/${productId}/statistics`)
}

// 推荐API
export const recommendationApi = {
  getRecommendations: (userId, limit = 10) => api.get(`/recommendations/${userId}`, { params: { limit } }),
  getStats: (userId) => api.get(`/recommendations/${userId}/stats`)
}

export default api
