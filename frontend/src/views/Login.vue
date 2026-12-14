<template>
  <div class="login-page">
    <div class="login-box">
      <h2>图书商城</h2>
      <el-tabs v-model="activeTab">
        <el-tab-pane label="用户登录" name="user">
          <el-form :model="userForm">
            <el-form-item>
              <el-input v-model="userForm.mobile" placeholder="手机号" prefix-icon="Phone" />
            </el-form-item>
            <el-form-item>
              <el-input v-model="userForm.password" type="password" placeholder="密码" prefix-icon="Lock" @keyup.enter="handleUserLogin" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleUserLogin" :loading="loading" style="width: 100%">登录</el-button>
            </el-form-item>
            <el-form-item>
              <el-button type="text" @click="showRegister = true" style="width: 100%">没有账号？立即注册</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="管理员登录" name="admin">
          <el-form :model="adminForm">
            <el-form-item>
              <el-input v-model="adminForm.username" placeholder="用户名" prefix-icon="User" />
            </el-form-item>
            <el-form-item>
              <el-input v-model="adminForm.password" type="password" placeholder="密码" prefix-icon="Lock" @keyup.enter="handleAdminLogin" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleAdminLogin" :loading="loading" style="width: 100%">登录</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 注册对话框 -->
    <el-dialog v-model="showRegister" title="用户注册" width="400px">
      <el-form :model="registerForm" :rules="registerRules" ref="registerFormRef">
        <el-form-item prop="mobile">
          <el-input v-model="registerForm.mobile" placeholder="手机号" prefix-icon="Phone" />
        </el-form-item>
        <el-form-item prop="username">
          <el-input v-model="registerForm.username" placeholder="用户名（选填）" prefix-icon="User" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="registerForm.password" type="password" placeholder="密码" prefix-icon="Lock" />
        </el-form-item>
        <el-form-item prop="confirmPassword">
          <el-input v-model="registerForm.confirmPassword" type="password" placeholder="确认密码" prefix-icon="Lock" @keyup.enter="handleRegister" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRegister = false">取消</el-button>
        <el-button type="primary" @click="handleRegister" :loading="loading">注册</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { userApi, adminApi } from '../api'

const router = useRouter()
const activeTab = ref('user')
const loading = ref(false)
const showRegister = ref(false)
const registerFormRef = ref(null)

const userForm = reactive({ mobile: '13800000001', password: '123456' })
const adminForm = reactive({ username: 'admin', password: '123456' })
const registerForm = reactive({ mobile: '', username: '', password: '', confirmPassword: '' })

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const registerRules = {
  mobile: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const handleUserLogin = async () => {
  loading.value = true
  try {
    const res = await userApi.login(userForm.mobile, userForm.password)
    localStorage.setItem('userToken', res.data.token)
    localStorage.setItem('userInfo', JSON.stringify(res.data.user))
    ElMessage.success('登录成功')
    router.push('/user/home')
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleAdminLogin = async () => {
  loading.value = true
  try {
    const res = await adminApi.login(adminForm.username, adminForm.password)
    localStorage.setItem('adminToken', res.data.token)
    localStorage.setItem('adminInfo', JSON.stringify(res.data.admin))
    ElMessage.success('登录成功')
    router.push('/admin/dashboard')
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleRegister = async () => {
  if (!registerFormRef.value) return
  await registerFormRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const res = await userApi.register(registerForm.mobile, registerForm.password, registerForm.username || undefined)
      localStorage.setItem('userToken', res.data.token)
      localStorage.setItem('userInfo', JSON.stringify(res.data.user))
      ElMessage.success('注册成功')
      showRegister.value = false
      router.push('/user/home')
    } catch (e) {
      console.error(e)
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.login-page {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}
.login-box {
  width: 400px;
  padding: 40px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.1);
}
.login-box h2 {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
}
</style>
