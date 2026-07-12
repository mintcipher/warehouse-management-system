<template>
  <div class="detail-container">
    <div class="back-bar">
      <button class="back-btn" @click="goBack">
        <i class="fas fa-arrow-left"></i> 返回
      </button>
      <button v-if="!isEditing" class="edit-btn" @click="startEdit">
        <i class="fas fa-edit"></i> 编辑物料
      </button>
      <button v-else class="save-btn" @click="saveEdit">
        <i class="fas fa-save"></i> 保存
      </button>
      <button v-if="isEditing" class="cancel-btn" @click="cancelEdit">
        <i class="fas fa-times"></i> 取消
      </button>
    </div>

    <div class="detail-card">
      <div class="photo-section">
        <div class="main-photo">
          <img :src="currentPhoto" alt="物料照片" v-if="currentPhoto" @error="handleImageError" />
          <div class="photo-placeholder" v-else>📦</div>
        </div>
      </div>

      <!-- 查看模式 -->
      <div class="info-section" v-if="!isEditing">
        <h1 class="material-name">{{ material.name }}</h1>
        <div class="material-code" v-if="material.code">{{ material.code }}</div>
        <div class="info-grid">
          <div class="info-item"><span class="info-label">物料ID</span><span class="info-value">{{ material.id }}</span></div>
          <div class="info-item"><span class="info-label">物料编码</span><span class="info-value">{{ material.code || '-' }}</span></div>
          <div class="info-item"><span class="info-label">当前库存</span><span class="info-value" :class="{ low: material.stock < 10 }">{{ material.stock }}</span></div>
          <div class="info-item"><span class="info-label">单价</span><span class="info-value price">¥{{ material.price }}</span></div>
          <div class="info-item"><span class="info-label">供应商ID</span><span class="info-value">{{ material.supplierId || '-' }}</span></div>
          <div class="info-item"><span class="info-label">创建时间</span><span class="info-value">{{ formatTime(material.createTime) }}</span></div>
        </div>
        <div class="description-section" v-if="material.description">
          <div class="info-label">描述</div>
          <div class="description-content">{{ material.description }}</div>
        </div>
      </div>

      <!-- 编辑模式 -->
      <div class="info-section" v-else>
        <el-form :model="editForm" label-width="100px">
          <el-form-item label="物料名称"><el-input v-model="editForm.name" placeholder="请输入物料名称" /></el-form-item>
          <el-form-item label="物料编码"><el-input v-model="editForm.code" placeholder="请输入物料编码" /></el-form-item>
          <el-form-item label="描述"><el-input v-model="editForm.description" type="textarea" placeholder="请输入物料描述" /></el-form-item>
          <el-form-item label="单价"><el-input-number v-model="editForm.price" :min="0" /></el-form-item>
          <el-form-item label="当前库存"><el-input-number v-model="editForm.stock" :min="0" /></el-form-item>
          <el-form-item label="供应商ID"><el-input-number v-model="editForm.supplierId" :min="0" placeholder="请输入供应商ID" /></el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()
const route = useRoute()

const isEditing = ref(false)
const originalMaterial = ref(null)
const loading = ref(false)

// 物料数据（与数据库字段对应）
const material = ref({
  id: null,
  name: '',
  code: '',
  description: '',
  price: 0,
  stock: 0,
  photoUrl: '',
  supplierId: null,
  createTime: ''
})

// 编辑表单（与数据库字段对应）
const editForm = reactive({
  name: '',
  code: '',
  description: '',
  price: 0,
  stock: 0,
  photoUrl: '',
  supplierId: null
})

const photos = ref([])
const currentPhoto = ref('')

const startEdit = () => {
  originalMaterial.value = JSON.parse(JSON.stringify(material.value))
  editForm.name = material.value.name
  editForm.code = material.value.code
  editForm.description = material.value.description
  editForm.price = material.value.price
  editForm.stock = material.value.stock
  editForm.photoUrl = material.value.photoUrl
  editForm.supplierId = material.value.supplierId
  isEditing.value = true
}

const cancelEdit = () => {
  material.value = originalMaterial.value
  isEditing.value = false
  ElMessage.info('已取消编辑')
}

const saveEdit = async () => {
  if (!editForm.name) {
    ElMessage.warning('请填写物料名称')
    return
  }
  
  try {
    await request.put('/api/material/update', { 
      id: material.value.id, 
      ...editForm 
    })
    // 更新本地数据
    material.value.name = editForm.name
    material.value.code = editForm.code
    material.value.description = editForm.description
    material.value.price = editForm.price
    material.value.stock = editForm.stock
    material.value.photoUrl = editForm.photoUrl
    material.value.supplierId = editForm.supplierId
    isEditing.value = false
    ElMessage.success('保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const goBack = () => {
  router.push('/dashboard/material')
}

// 从后端加载物料详情
const loadMaterial = async () => {
  const id = Number(route.params.id)
  if (!id) {
    ElMessage.error('无效的物料ID')
    goBack()
    return
  }
  
  loading.value = true
  try {
    const res = await request.get(`/api/material/detail/${id}`)
    if (res.code === 200 && res.data) {
      material.value = res.data
      // 设置图片
      if (material.value.photoUrl) {
        photos.value = [getFullImageUrl(material.value.photoUrl)]
        currentPhoto.value = getFullImageUrl(material.value.photoUrl)
      } else {
        photos.value = []
        currentPhoto.value = ''
      }
    } else {
      ElMessage.error('加载物料信息失败')
      goBack()
    }
  } catch (error) {
    console.error('加载物料详情失败:', error)
    ElMessage.error('加载失败，请检查网络连接')
    goBack()
  } finally {
    loading.value = false
  }
}

// 获取完整的图片URL
const getFullImageUrl = (url) => {
  if (!url) return ''
  // 如果已经是完整URL，直接返回
  if (url.startsWith('http://') || url.startsWith('https://')) {
    return url
  }
  // 否则拼接后端地址
  const baseURL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'
  return baseURL + url
}

// 处理图片加载失败
const handleImageError = (event) => {
  // 当图片加载失败时，隐藏图片并显示占位符
  event.target.style.display = 'none'
  const mainPhoto = event.target.parentElement
  const placeholder = mainPhoto.querySelector('.photo-placeholder')
  if (placeholder) {
    placeholder.style.display = 'flex'
  }
}

// 格式化时间
const formatTime = (timeStr) => {
  if (!timeStr) return '-'
  // LocalDateTime格式: 2024-01-15T10:30:00
  return timeStr.replace('T', ' ').substring(0, 19)
}

onMounted(() => {
  loadMaterial()
})
</script>

<style scoped>
.detail-container {
  padding: 20px;
  background: #F5F0E8;
  width: 100%;
}

.back-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  gap: 12px;
  flex-wrap: wrap;
}

.back-btn, .edit-btn, .save-btn, .cancel-btn {
  padding: 8px 20px;
  border-radius: 40px;
  cursor: pointer;
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 8px;
  transition: 0.2s;
  border: none;
}

.back-btn {
  background: #F0EBE0;
  color: #5C4E3D;
}
.back-btn:hover {
  background: #C23B22;
  color: #F5F0E8;
}

.edit-btn {
  background: #C23B22;
  color: #F5F0E8;
}
.edit-btn:hover {
  background: #A52A1A;
  transform: translateY(-2px);
}

.save-btn {
  background: #4A7C59;
  color: white;
}
.save-btn:hover {
  background: #3D6B4A;
  transform: translateY(-2px);
}

.cancel-btn {
  background: #F0EBE0;
  color: #5C4E3D;
}
.cancel-btn:hover {
  background: #C23B22;
  color: #F5F0E8;
}

.detail-card {
  background: #FFFCF8;
  border-radius: 24px;
  border: 1px solid #E8DFD1;
  overflow: hidden;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0;
  align-items: start; 
}

.photo-section {
  padding: 16px;
  background: #FDFBF7;
  border-right: 1px solid #E8DFD1;
}

.main-photo {
  width: 100%;
  aspect-ratio: 4/3;
  background: linear-gradient(135deg, #e8dfd1, #f0e8df);
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 80px;
  overflow: hidden;
}

.main-photo img {
  width: 100%;
  height: 100%;
  object-fit: contain;
  display: block;
}

.photo-placeholder {
  font-size: 80px;
}

.photo-thumbs {
  display: flex;
  gap: 12px;
  margin-top: 16px;
  flex-wrap: wrap;
}

.thumb-item {
  width: 60px;
  height: 60px;
  background: #F0EBE0;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 30px;
  cursor: pointer;
  border: 2px solid transparent;
  transition: 0.2s;
  overflow: hidden;
}
.thumb-item.active { border-color: #C23B22; }
.thumb-item:hover { border-color: #C23B22; }

.info-section {
  padding: 16px;
}

.material-name {
  font-size: 22px;
  font-weight: 600;
  color: #2D2B26;
  margin-bottom: 2px;
}

.material-code {
  font-size: 14px;
  color: #8B7A66;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid #E8DFD1;
}

.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px 16px;
  margin-bottom: 12px;
}
.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.info-label {
  font-size: 12px;
  color: #8B7A66;
}

.info-value {
  font-size: 13px;
  color: #2D2B26;
  font-weight: 500;
}

.info-value.price {
  color: #C23B22;
  font-size: 16px;
  font-weight: 700;
}

.info-value.low {
  color: #C23B22;
}

.description-section {
  margin-top: 16px;
  padding-top: 12px;
  border-top: 1px dashed #E8DFD1;
}

.description-content {
  font-size: 13px;
  color: #5C4E3D;
  line-height: 1.6;
  margin-top: 8px;
  white-space: pre-wrap;
}

@media (max-width: 800px) {
  .detail-card { grid-template-columns: 1fr; }
  .photo-section { border-right: none; border-bottom: 1px solid #E8DFD1; }
  .info-grid { grid-template-columns: 1fr; gap: 12px; }
}

@media (max-width: 600px) {
  .detail-container { padding: 16px; }
  .material-name { font-size: 22px; }
  .back-bar { margin-bottom: 16px; }
}
</style>