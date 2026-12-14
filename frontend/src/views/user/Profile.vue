<template>
  <div class="profile">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card>
          <template #header>个人信息</template>
          <el-form :model="form" label-width="80px">
            <el-form-item label="用户名">
              <el-input v-model="form.username" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="form.mobile" disabled />
            </el-form-item>
            <!-- <el-form-item label="头像">
              <el-input v-model="form.avatar" placeholder="头像URL" />
            </el-form-item> -->
            <el-form-item>
              <el-button type="primary" @click="handleSave" :loading="saving">保存修改</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>修改密码</template>
          <el-form :model="pwdForm" label-width="80px">
            <el-form-item label="原密码">
              <el-input v-model="pwdForm.oldPassword" type="password" />
            </el-form-item>
            <el-form-item label="新密码">
              <el-input v-model="pwdForm.newPassword" type="password" />
            </el-form-item>
            <el-form-item label="确认密码">
              <el-input v-model="pwdForm.confirmPassword" type="password" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleChangePwd" :loading="changingPwd">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>我的收藏</template>
          <div v-if="favorites.length === 0" class="empty">暂无收藏</div>
          <div v-for="item in favorites" :key="item.id" class="favorite-item" @click="$router.push('/user/products/' + item.id)">
            <span>{{ item.name }}</span>
            <span class="price">¥{{ item.price }}</span>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { userApi, productApi } from '../../api'

const form = reactive({ username: '', mobile: '', avatar: '' })
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const favorites = ref([])
const saving = ref(false)
const changingPwd = ref(false)

const loadProfile = async () => {
  try {
    const res = await userApi.getInfo()
    Object.assign(form, res.data)
  } catch (e) {
    const info = localStorage.getItem('userInfo')
    if (info) Object.assign(form, JSON.parse(info))
  }
}

const loadFavorites = async () => {
  try {
    const res = await productApi.getFavorites()
    favorites.value = res.data || []
  } catch (e) { console.error(e) }
}

const handleSave = async () => {
  saving.value = true
  try {
    await userApi.updateInfo(form)
    localStorage.setItem('userInfo', JSON.stringify(form))
    ElMessage.success('保存成功')
  } catch (e) { ElMessage.error('保存失败') }
  saving.value = false
}

const handleChangePwd = async () => {
  if (pwdForm.newPassword !== pwdForm.confirmPassword) {
    return ElMessage.error('两次密码不一致')
  }
  changingPwd.value = true
  try {
    // 添加 mobile 字段到请求中
    const requestData = {
      mobile: form.mobile,
      oldPassword: pwdForm.oldPassword,
      newPassword: pwdForm.newPassword
    }
    await userApi.changePassword(requestData)
    ElMessage.success('密码修改成功')
    pwdForm.oldPassword = ''
    pwdForm.newPassword = ''
    pwdForm.confirmPassword = ''
  } catch (e) { ElMessage.error('修改失败') }
  changingPwd.value = false
}

onMounted(() => { loadProfile(); loadFavorites() })
</script>

<style scoped>
.empty { color: #999; text-align: center; padding: 20px; }
.favorite-item { display: flex; justify-content: space-between; padding: 10px 0; border-bottom: 1px solid #eee; cursor: pointer; }
.favorite-item:hover { background: #f5f5f5; }
.favorite-item .price { color: #f56c6c; }
</style>
