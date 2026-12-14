import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/user/home'
  },
  // 用户端路由
  {
    path: '/user',
    component: () => import('../views/user/Layout.vue'),
    children: [
      { path: 'home', name: 'Home', component: () => import('../views/user/Home.vue') },
      { path: 'products', name: 'Products', component: () => import('../views/user/ProductList.vue') },
      { path: 'products/:id', name: 'ProductDetail', component: () => import('../views/user/ProductDetail.vue') },
      { path: 'seckills', name: 'Seckills', component: () => import('../views/user/SeckillList.vue') },
      { path: 'orders', name: 'MyOrders', component: () => import('../views/user/MyOrders.vue') },
      { path: 'reviews', name: 'MyReviews', component: () => import('../views/user/MyReviews.vue') },
      { path: 'profile', name: 'Profile', component: () => import('../views/user/Profile.vue') }
    ]
  },
  // 用户登录
  { path: '/login', name: 'Login', component: () => import('../views/Login.vue') },
  // 管理后台路由
  {
    path: '/admin',
    component: () => import('../views/admin/Layout.vue'),
    children: [
      { path: '', redirect: '/admin/dashboard' },
      { path: 'dashboard', name: 'Dashboard', component: () => import('../views/admin/Dashboard.vue') },
      { path: 'users', name: 'UserManage', component: () => import('../views/admin/UserManage.vue') },
      { path: 'products', name: 'ProductManage', component: () => import('../views/admin/ProductManage.vue') },
      { path: 'orders', name: 'OrderManage', component: () => import('../views/admin/OrderManage.vue') }
    ]
  },
  // 管理员登录
  { path: '/admin/login', name: 'AdminLogin', component: () => import('../views/admin/Login.vue') }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 管理员路由守卫
  if (to.path.startsWith('/admin') && to.path !== '/admin/login') {
    const token = localStorage.getItem('adminToken')
    if (!token) {
      next('/admin/login')
      return
    }
  }

  // 用户端路由守卫
  if (to.path.startsWith('/user') && to.path !== '/login') {
    const token = localStorage.getItem('userToken')
    if (!token) {
      next('/login')
      return
    }
  }

  next()
})

export default router
