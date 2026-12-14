<template>
  <div class="user-layout">
    <el-header class="header">
      <div class="logo" @click="$router.push('/user/home')">图书商城</div>
      <el-menu mode="horizontal" :default-active="activeMenu" router>
        <el-menu-item index="/user/home">首页</el-menu-item>
        <el-menu-item index="/user/products">书籍</el-menu-item>
        <el-menu-item index="/user/orders">我的订单</el-menu-item>
        <el-menu-item index="/user/reviews">我的评价</el-menu-item>
      </el-menu>
      <div class="user-info">
        <el-dropdown @command="handleCommand">
          <span class="el-dropdown-link">
            {{ userInfo?.username || '用户' }}<el-icon><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">个人中心</el-dropdown-item>
              <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>
    <el-main class="main">
      <router-view />
    </el-main>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ArrowDown } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

const activeMenu = computed(() => route.path)
const userInfo = computed(() => {
  const info = localStorage.getItem('userInfo')
  return info ? JSON.parse(info) : null
})

const handleCommand = (command) => {
  if (command === 'logout') {
    localStorage.removeItem('userToken')
    localStorage.removeItem('userInfo')
    router.push('/login')
  } else if (command === 'profile') {
    router.push('/user/profile')
  }
}
</script>

<style scoped>
.user-layout { min-height: 100vh; display: flex; flex-direction: column; }
.header { display: flex; align-items: center; background: #fff; box-shadow: 0 2px 8px rgba(0,0,0,0.1); padding: 0 20px; }
.logo { font-size: 20px; font-weight: bold; color: #409eff; cursor: pointer; margin-right: 40px; }
.el-menu { flex: 1; border-bottom: none; }
.user-info { margin-left: auto; }
.el-dropdown-link { cursor: pointer; display: flex; align-items: center; }
.main { background: #f5f5f5; flex: 1; padding: 20px; }
</style>
