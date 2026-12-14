<template>
  <div class="product-manage">
    <el-row :gutter="20">
      <!-- 分类管理 -->
      <el-col :span="6">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>分类管理</span>
              <el-button type="primary" size="small" @click="showCategoryDialog()">添加</el-button>
            </div>
          </template>
          <el-table :data="categories" size="small">
            <el-table-column prop="name" label="分类名称" />
            <el-table-column label="操作" width="60">
              <template #default="{ row }">
                <el-button type="text" size="small" @click="deleteCategory(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <!-- 书籍管理 -->
      <el-col :span="18">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>书籍管理</span>
              <div>
                <el-select v-model="categoryFilter" placeholder="分类筛选" style="width: 120px; margin-right: 10px" clearable @change="loadProducts">
                  <el-option label="全部分类" :value="null" />
                  <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
                </el-select>
                <el-select v-model="statusFilter" placeholder="状态筛选" style="width: 120px; margin-right: 10px" clearable @change="loadProducts">
                  <el-option label="全部状态" :value="null" />
                  <el-option label="上架" :value="1" />
                  <el-option label="下架" :value="0" />
                  <el-option label="待补货" :value="2" />
                </el-select>
                <el-input v-model="keyword" placeholder="搜索书籍" style="width: 200px; margin-right: 10px" @keyup.enter="loadProducts" />
                <el-button type="primary" @click="showDialog()">添加书籍</el-button>
              </div>
            </div>
          </template>
          <el-table :data="products" v-loading="loading" @sort-change="handleSortChange">
            <el-table-column prop="name" label="书籍名称" width="180" />
            <el-table-column prop="categoryName" label="分类" width="100" />
            <el-table-column prop="price" label="价格" width="80" sortable="custom" />
            <el-table-column prop="stock" label="库存" width="80" sortable="custom" />
            <el-table-column prop="sales" label="销量" width="80" sortable="custom" />
            <el-table-column prop="rating" label="评分" width="80" sortable="custom">
              <template #default="{ row }">
                <span>{{ row.rating ? Number(row.rating).toFixed(1) : '暂无' }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }">
                <el-tag v-if="row.status === 1" type="success">上架</el-tag>
                <el-tag v-else-if="row.status === 2" type="warning">待补货</el-tag>
                <el-tag v-else type="info">下架</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180">
              <template #default="{ row }">
                <el-button type="text" @click="showDialog(row)">编辑</el-button>
                <el-button v-if="row.status !== 2" type="text" @click="toggleStatus(row)">{{ row.status === 1 ? '下架' : '上架' }}</el-button>
                <el-button type="text" @click="handleDelete(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination v-model:current-page="page" v-model:page-size="size" :total="total" layout="total, prev, pager, next" @current-change="loadProducts" style="margin-top: 20px" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 书籍编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑书籍' : '添加书籍'" width="500px">
      <el-form :model="form" :rules="formRules" ref="formRef" label-width="80px">
        <el-form-item label="书籍名称" prop="name"><el-input v-model="form.name" placeholder="请输入书籍名称" /></el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="选择分类">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="价格" prop="price"><el-input-number v-model="form.price" :precision="2" /></el-form-item>
        <el-form-item label="库存" prop="stock"><el-input-number v-model="form.stock" /></el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" placeholder="选择状态">
            <el-option label="上架" :value="1" />
            <el-option label="下架" :value="0" />
            <el-option label="待补货" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="书籍图片" prop="image">
          <el-upload
            class="upload-demo"
            action="http://localhost:8080/api/upload"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
            accept="image/*">
            <el-button type="primary">选择图片</el-button>
          </el-upload>
          <div v-if="form.image" style="margin-top: 10px;">
            <el-image :src="getImageUrl(form.image)" style="width: 150px; height: 150px;" fit="cover" />
          </div>
        </el-form-item>
        <el-form-item label="描述" prop="description"><el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入书籍描述" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <!-- 分类编辑对话框 -->
    <el-dialog v-model="categoryDialogVisible" title="添加分类" width="400px">
      <el-form :model="categoryForm" :rules="categoryFormRules" ref="categoryFormRef" label-width="80px">
        <el-form-item label="分类名称" prop="name"><el-input v-model="categoryForm.name" placeholder="请输入分类名称" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="categoryDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveCategory">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { productApi, categoryApi } from '../../api'
import DEFAULT_IMAGE from '../../assets/default_img.png'

const products = ref([])
const categories = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(10)
const total = ref(0)
const keyword = ref('')
const statusFilter = ref(null)
const categoryFilter = ref(null)
const sortBy = ref('')
const sortOrder = ref('')
const dialogVisible = ref(false)
const categoryDialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const categoryFormRef = ref(null)

const form = reactive({ id: '', name: '', categoryId: '', price: 0, stock: 0, sales: 0, status: 1, image: '', description: '' })
const categoryForm = reactive({ name: '' })

const formRules = {
  name: [
    { required: true, message: '请输入书籍名称', trigger: 'blur' },
    { min: 1, max: 100, message: '书籍名称长度在1到100个字符之间', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ],
  price: [
    { required: true, message: '请输入价格', trigger: 'blur' },
    { type: 'number', min: 0.01, message: '价格必须大于0', trigger: 'blur' }
  ],
  stock: [
    { required: true, message: '请输入库存', trigger: 'blur' },
    { type: 'integer', min: 1, message: '库存必须是大于0的整数', trigger: 'blur' }
  ],
  image: [
    { required: true, message: '请上传书籍图片', trigger: 'change' }
  ],
  description: [
    { required: true, message: '请输入书籍描述', trigger: 'blur' },
    { min: 1, max: 500, message: '描述长度在1到500个字符之间', trigger: 'blur' }
  ]
}

const categoryFormRules = {
  name: [
    { required: true, message: '请输入分类名称', trigger: 'blur' },
    { min: 1, max: 50, message: '分类名称长度在1到50个字符之间', trigger: 'blur' }
  ]
}

const getImageUrl = (image) => {
  if (!image) return DEFAULT_IMAGE
  if (image.startsWith('http')) return image
  return `http://localhost:8080${image}`
}

const handleUploadSuccess = (response) => {
  if (response.code === 200 && response.data) {
    form.image = response.data.url
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error('图片上传失败')
  }
}

const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB!')
    return false
  }
  return true
}

const loadProducts = async () => {
  loading.value = true
  try {
    const params = { 
      page: page.value - 1, 
      size: size.value, 
      keyword: keyword.value 
    }
    // 只有当statusFilter有值时才添加status参数
    if (statusFilter.value !== null && statusFilter.value !== undefined) {
      params.status = statusFilter.value
    }
    // 添加分类筛选
    if (categoryFilter.value !== null && categoryFilter.value !== undefined) {
      params.categoryId = categoryFilter.value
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
  loading.value = false
}

const handleSortChange = ({ prop, order }) => {
  if (order) {
    sortBy.value = prop
    sortOrder.value = order === 'ascending' ? 'asc' : 'desc'
  } else {
    sortBy.value = ''
    sortOrder.value = ''
  }
  loadProducts()
}

const loadCategories = async () => {
  try {
    const res = await categoryApi.getList()
    categories.value = res.data || []
  } catch (e) { console.error(e) }
}

const showDialog = (row = null) => {
  isEdit.value = !!row
  if (row) Object.assign(form, row)
  else Object.assign(form, { id: '', name: '', categoryId: '', price: 0, stock: 0, sales: 0, image: '', description: '' })
  dialogVisible.value = true
}

const handleSave = async () => {
  try {
    await formRef.value.validate()
    const category = categories.value.find(c => c.id === form.categoryId)
    const data = { ...form, categoryName: category?.name || '' }
    if (isEdit.value) await productApi.updateProduct(form.id, data)
    else await productApi.createProduct(data)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadProducts()
  } catch (e) { console.error(e) }
}

const toggleStatus = async (row) => {
  try {
    await productApi.updateProduct(row.id, { ...row, status: row.status === 1 ? 0 : 1 })
    ElMessage.success('操作成功')
    loadProducts()
  } catch (e) { console.error(e) }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确定要删除该书籍吗？', '提示')
  try {
    await productApi.deleteProduct(row.id)
    ElMessage.success('删除成功')
    loadProducts()
  } catch (e) { console.error(e) }
}

const showCategoryDialog = () => {
  categoryForm.name = ''
  categoryDialogVisible.value = true
}

const handleSaveCategory = async () => {
  try {
    await categoryFormRef.value.validate()
    await categoryApi.create({ name: categoryForm.name, sort: categories.value.length, status: 1 })
    ElMessage.success('添加成功')
    categoryDialogVisible.value = false
    loadCategories()
  } catch (e) { console.error(e) }
}

const deleteCategory = async (row) => {
  await ElMessageBox.confirm('确定要删除该分类吗？', '提示')
  try {
    await categoryApi.delete(row.id)
    ElMessage.success('删除成功')
    loadCategories()
  } catch (e) { console.error(e) }
}

onMounted(() => { loadProducts(); loadCategories() })
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
