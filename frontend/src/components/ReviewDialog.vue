<template>
  <el-dialog v-model="visible" title="评价书籍" width="600px" @close="handleClose">
    <div class="book-info">
      <el-image 
        :src="getImageUrl(orderItem.productImage)" 
        fit="cover" 
        class="book-image"
      >
        <template #error>
          <el-image 
            src="https://img95.699pic.com/element/40074/2067.png_300.png" 
            fit="cover" 
            class="book-image"
          />
        </template>
      </el-image>
      <div class="book-details">
        <div class="book-name">{{ orderItem.productName }}</div>
        <div class="book-price">¥{{ orderItem.price }}</div>
      </div>
    </div>
    
    <el-divider />
    
    <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
      <el-form-item label="评分" prop="rating">
        <el-rate v-model="form.rating" :colors="['#99A9BF', '#F7BA2A', '#FF9900']" show-text />
      </el-form-item>
      <el-form-item label="评价内容" prop="content">
        <el-input v-model="form.content" type="textarea" :rows="6" placeholder="请分享您的购书体验，您的评价将帮助其他读者做出选择..." maxlength="500" show-word-limit />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="handleSubmit" :loading="submitting">提交评价</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { reviewApi } from '../api'

const getImageUrl = (image) => {
  if (!image) return 'https://img95.699pic.com/element/40074/2067.png_300.png'
  if (image.startsWith('http')) return image
  return `http://localhost:8080${image}`
}

const props = defineProps({
  modelValue: Boolean,
  order: Object,
  orderItem: Object
})

const emit = defineEmits(['update:modelValue', 'success'])

const visible = ref(false)
const formRef = ref(null)
const submitting = ref(false)

const form = reactive({
  rating: 5,
  content: ''
})

const rules = {
  rating: [{ required: true, message: '请选择评分', trigger: 'change' }],
  content: [
    { required: true, message: '请输入评价内容', trigger: 'blur' },
    { min: 10, message: '评价内容至少10个字', trigger: 'blur' }
  ]
}

watch(() => props.modelValue, (val) => {
  visible.value = val
  if (val) {
    resetForm()
  }
})

watch(visible, (val) => {
  emit('update:modelValue', val)
})

const resetForm = () => {
  form.rating = 5
  form.content = ''
  formRef.value?.clearValidate()
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    submitting.value = true

    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
    const reviewData = {
      orderId: props.order.id,
      userId: userInfo.id,
      userName: userInfo.username || userInfo.nickname || userInfo.mobile,
      productId: props.orderItem.productId,
      productName: props.orderItem.productName,
      productImage: props.orderItem.productImage,
      rating: form.rating,
      content: form.content
    }

    await reviewApi.create(reviewData)
    ElMessage.success('评价成功')
    visible.value = false
    emit('success')
  } catch (e) {
    if (e !== false) {
      console.error(e)
    }
  } finally {
    submitting.value = false
  }
}

const handleClose = () => {
  resetForm()
}
</script>

<style scoped>
.book-info {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: #f9f9f9;
  border-radius: 8px;
}

.book-image {
  width: 100px;
  height: 100px;
  border-radius: 4px;
  flex-shrink: 0;
}

.book-details {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.book-name {
  font-size: 16px;
  font-weight: 500;
  color: #333;
}

.book-price {
  font-size: 18px;
  color: #f56c6c;
  font-weight: bold;
}

:deep(.el-rate__text) {
  margin-left: 10px;
}
</style>

