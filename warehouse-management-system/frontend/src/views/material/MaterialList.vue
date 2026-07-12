<template>
  <div class="container">
    <!-- 标题行 - 搜索框左，添加按钮右 -->
    <div class="header">
      <div style="display:flex;justify-content:space-between;width:100%;align-items:center;">
        <input 
          type="text" 
          class="search-input" 
          placeholder="搜索物料..." 
          v-model="searchKeyword" 
          @input="handleSearch"
        >
        <button class="add-btn" @click="openAddDialog">+ 新建物料</button>
      </div>
    </div>

    <div id="app">
      <div v-if="filteredMaterials.length === 0" class="empty-state">
        <div style="font-size:64px">📭</div>
        <div>暂无此物</div>
      </div>
      <div v-else class="material-grid">
        <div v-for="item in filteredMaterials" :key="item.id" class="material-card" @click="viewDetail(item)">
          <div class="card-image">
            <img v-if="item.photoUrl" :src="getFullImageUrl(item.photoUrl)" :alt="item.name" class="card-img" @error="handleImageError($event)" />
            <span v-else class="card-emoji">📦</span>
          </div>
          <div class="card-content">
            <div class="card-title">{{ item.name }}</div>
            <div class="card-spec">{{ item.description || '暂无描述' }}</div>
            <div v-if="item.supplierName" class="card-supplier">🏢 {{ item.supplierName }}</div>
            <div class="card-footer">
              <div class="card-price">¥{{ item.price }}<small>/件</small></div>
              <div class="card-actions">
                <button class="edit-btn" @click.stop="editMaterial(item)">编</button>
                <button class="delete-btn" @click.stop="deleteMaterial(item)">删</button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 物料表单弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px" class="material-dialog">
      <el-form :model="formData" label-width="100px">
        <el-form-item label="物料名称">
          <el-input v-model="formData.name" placeholder="请输入物料名称" />
        </el-form-item>
        <el-form-item label="规格型号">
          <el-input v-model="formData.code" placeholder="请输入物料编码/型号" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="formData.description" type="textarea" placeholder="请输入物料描述" />
        </el-form-item>
        <el-form-item label="单价">
          <el-input-number v-model="formData.price" :min="0" />
        </el-form-item>
        <el-form-item label="物料图片">
          <div class="upload-container">
            <div v-if="imagePreview" class="image-preview">
              <img :src="imagePreview" alt="预览" />
              <div class="image-actions">
                <el-button size="small" type="danger" @click="removeImage">删除</el-button>
              </div>
            </div>
            <el-upload
              v-else
              class="upload-demo"
              action="#"
              :auto-upload="false"
              :show-file-list="false"
              :on-change="handleImageChange"
              accept="image/*"
            >
              <el-button type="primary" icon="el-icon-upload">
                <i class="fas fa-cloud-upload-alt"></i> 上传图片
              </el-button>
              <div class="upload-tip">支持 jpg、png 格式，大小不超过 5MB</div>
            </el-upload>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm" :loading="submitting">确定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()

const materials = ref([])
const searchKeyword = ref('')
const dialogVisible = ref(false)
const dialogTitle = ref('新增物料')
const isEdit = ref(false)
const editId = ref(null)
const submitting = ref(false)
const imageFile = ref(null)
const imagePreview = ref('')

const formData = ref({
  name: '',
  code: '',
  description: '',
  price: 0,
  stock: 0,
  supplierId: null,
  photoUrl: ''
})

// 获取物料列表
const fetchMaterials = async () => {
  try {
    const res = await request.post('/api/material/page', {
      current: 1,
      size: 100
    })
    if (res.code === 200) {
      materials.value = res.data.records || []
    }
  } catch (error) {
    ElMessage.error('加载失败')
  }
}

// 实时搜索
const handleSearch = () => {
  // 不需要额外操作，computed 会自动响应
}

const filteredMaterials = computed(() => {
  if (!searchKeyword.value) return materials.value
  return materials.value.filter(m =>
    m.name.includes(searchKeyword.value) || 
    m.name.toLowerCase().includes(searchKeyword.value.toLowerCase())
  )
})

const openAddDialog = () => {
  isEdit.value = false
  dialogTitle.value = '新增物料'
  formData.value = { name: '', code: '', description: '', price: 0, stock: 0, supplierId: null, photoUrl: '' }
  imageFile.value = null
  imagePreview.value = ''
  dialogVisible.value = true
}

const editMaterial = (item) => {
  isEdit.value = true
  editId.value = item.id
  dialogTitle.value = '编辑物料'
  formData.value = { ...item }
  imagePreview.value = item.photoUrl ? getFullImageUrl(item.photoUrl) : ''
  imageFile.value = null
  dialogVisible.value = true
}

const viewDetail = (item) => {
  router.push(`/dashboard/material/detail/${item.id}`)
}

// 删除物料
const deleteMaterial = async (item) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除物料「${item.name}」吗？此操作不可恢复！`,
      '警告',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    
    const res = await request.delete(`/api/material/delete/${item.id}`)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchMaterials()
    } else {
      ElMessage.error(res.msg || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

// 获取完整的图片URL
const getFullImageUrl = (url) => {
  if (!url) return ''
  if (url.startsWith('http://') || url.startsWith('https://')) {
    return url
  }
  const baseURL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'
  return baseURL + url
}

// 处理图片加载失败
const handleImageError = (event) => {
  event.target.style.display = 'none'
  const cardImage = event.target.parentElement
  const emoji = cardImage.querySelector('.card-emoji')
  if (emoji) {
    emoji.style.display = 'flex'
  }
}

// 处理图片选择
const handleImageChange = (file) => {
  const isLt5M = file.raw.size / 1024 / 1024 < 5
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB!')
    return
  }
  
  const isImage = file.raw.type.startsWith('image/')
  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return
  }
  
  imageFile.value = file.raw
  
  const reader = new FileReader()
  reader.onload = (e) => {
    imagePreview.value = e.target.result
  }
  reader.readAsDataURL(file.raw)
}

// 删除图片
const removeImage = () => {
  imageFile.value = null
  imagePreview.value = ''
  formData.value.photoUrl = ''
}

// 上传图片到服务器
const uploadImage = async () => {
  if (!imageFile.value) return null
  
  const formData = new FormData()
  formData.append('file', imageFile.value)
  
  try {
    const res = await request.post('/upload/photo', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
    return res.data
  } catch (error) {
    console.error('图片上传错误:', error)
    ElMessage.error('图片上传失败')
    throw error
  }
}

const submitForm = async () => {
  if (!formData.value.name) {
    ElMessage.warning('请填写物料名称')
    return
  }
  
  submitting.value = true
  
  try {
    if (imageFile.value) {
      console.log('开始上传图片...')
      const photoUrl = await uploadImage()
      console.log('图片上传成功，URL:', photoUrl)
      formData.value.photoUrl = photoUrl
    }
    
    console.log('提交物料数据:', formData.value)
    
    let res
    if (isEdit.value) {
      res = await request.put('/api/material/update', { id: editId.value, ...formData.value })
    } else {
      res = await request.post('/api/material/add', formData.value)
    }
    
    if (res.code === 200) {
      ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
      dialogVisible.value = false
      fetchMaterials()
    } else {
      ElMessage.error(res.msg || (isEdit.value ? '修改失败' : '新增失败'))
    }
  } catch (error) {
    console.error('提交失败:', error)
    const errorMsg = error.response?.data?.msg || error.msg || (isEdit.value ? '修改失败' : '新增失败')
    ElMessage.error(errorMsg)
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchMaterials()
})
</script>

<style scoped>
/* ===== 父容器===== */
.container {
  padding: 24px 32px;
  width: 100%;
  height: calc(100vh - 118px);
  display: flex;
  flex-direction: column;
  gap: 20px;
  overflow: hidden;
  box-sizing: border-box;
  border-radius: 20px;
  background: transparent;
}

/* ===== 标题行 - 搜索框左，添加按钮右 ===== */
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-shrink: 0;
  padding-bottom: 8px;
}

.search-input {
  padding: 10px 16px;
  border: 1px solid #E8839A;
  border-radius: 40px;
  width: 280px;
  font-size: 14px;
  background: rgba(255, 252, 248, 0.5);
  backdrop-filter: blur(8px);
  outline: none;
  transition: border-color 0.3s ease;
  box-shadow: 0 2px 8px rgba(232, 131, 154, 0.15);
}

.search-input:focus {
  border-color: #D45A7A;
  box-shadow: 0 2px 12px rgba(212, 90, 122, 0.25);
}

.add-btn {
  background: #D45A7A;
  color: #F5F0E8;
  border: none;
  padding: 10px 22px;
  border-radius: 40px;
  cursor: pointer;
  transition: 0.2s;
  white-space: nowrap;
}

.add-btn:hover {
  background: #B83A5E;
  transform: translateY(-2px);
}

/* ===== 卡片网格  ===== */
#app {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  padding-right: 4px;
  border-radius: 20px; 
  background: rgba(255, 252, 248, 0.7);
  padding: 12px;
 box-shadow: 
    inset 0 6px 18px rgba(160, 140, 120, 0.4),
    inset 0 -2px 8px rgba(255, 255, 255, 0.6);
}

.material-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 20px;
  padding-bottom: 8px;
}

/* ===== 物料卡片 ===== */
.material-card {
  backdrop-filter: blur(8px);
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 
    inset 0 6px 18px rgba(160, 140, 120, 0.5),
    inset 0 -2px 8px rgba(255, 255, 255, 0.7),
    0 2px 4px rgba(180, 160, 140, 0.06);
  transition: all 0.3s ease;
  cursor: pointer;
  border: 1px solid rgba(200, 180, 160, 0.12);
}

.material-card:hover {
  transform: translateY(-4px);
  box-shadow: 
    inset 0 8px 24px rgba(160, 140, 120, 0.6),
    inset 0 -2px 8px rgba(255, 255, 255, 0.7),
    0 8px 24px rgba(180, 160, 140, 0.12);
}

.card-image {
  height: 150px;
  background: rgba(200, 180, 160, 0.15);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 52px;
  color: #8a7a6a;
  position: relative;
  overflow: hidden;
}

.card-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.card-emoji {
  font-size: 52px;
  color: #8a7a6a;
}

.card-content {
  padding: 14px 16px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #2D2B26;
}

.card-spec {
  font-size: 12px;
  color: #8B7A66;
  margin: 4px 0;
}

.card-supplier {
  font-size: 12px;
  color: #D45A7A;
  margin-bottom: 8px;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-top: 1px dashed rgba(200, 180, 160, 0.3);
  padding-top: 10px;
}

.card-price {
  font-size: 20px;
  font-weight: 600;
  color: #D45A7A;
}

.card-price small {
  font-size: 12px;
  color: #B8A990;
}

.card-actions {
  display: flex;
  gap: 6px;
}

.edit-btn, .delete-btn {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  border: none;
  cursor: pointer;
  font-size: 13px;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  justify-content: center;
}

.edit-btn {
  background: #D45A7A;
  color: white;
}

.edit-btn:hover {
  background: #B83A5E;
  transform: scale(1.1);
}

.delete-btn {
  background: rgba(200, 180, 160, 0.3);
  color: #5C4E3D;
}

.delete-btn:hover {
  background: #C23B22;
  color: white;
  transform: scale(1.1);
}

.empty-state {
  text-align: center;
  padding: 60px;
  color: #B8A990;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.upload-container {
  width: 100%;
}

.image-preview {
  position: relative;
  width: 200px;
  height: 200px;
  border-radius: 12px;
  overflow: hidden;
  border: 2px solid rgba(200, 180, 160, 0.3);
}

.image-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-actions {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: rgba(0, 0, 0, 0.6);
  padding: 8px;
  display: flex;
  justify-content: center;
}

.upload-demo {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 8px;
}

.upload-tip {
  font-size: 12px;
  color: #8B7A66;
  margin-top: 4px;
}

/* ===== 滚动条 ===== */
#app::-webkit-scrollbar {
  width: 5px;
}

#app::-webkit-scrollbar-track {
  background: rgba(200, 180, 160, 0.1);
  border-radius: 3px;
}

#app::-webkit-scrollbar-thumb {
  background: rgba(200, 180, 160, 0.3);
  border-radius: 3px;
}

#app::-webkit-scrollbar-thumb:hover {
  background: rgba(200, 180, 160, 0.5);
}

@media (max-width: 768px) {
  .container {
    padding: 16px;
    height: calc(100vh - 120px);
  }
  .header {
    flex-wrap: wrap;
    gap: 10px;
  }
  .search-input {
    width: 160px;
  }
  .material-grid {
    grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
    gap: 12px;
  }
}

@media (max-width: 500px) {
  .container {
    padding: 12px;
  }
  .search-input {
    width: 120px;
    font-size: 12px;
    padding: 8px 12px;
  }
  .add-btn {
    padding: 8px 14px;
    font-size: 13px;
  }
  .material-grid {
    grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
    gap: 10px;
  }
  .card-image {
    height: 100px;
  }
  .card-content {
    padding: 10px 12px;
  }
  .card-title {
    font-size: 14px;
  }
  .card-price {
    font-size: 16px;
  }
}
</style>

<style>
/* ===== 物料弹窗 - 毛玻璃暖白风格 ===== */
.material-dialog .el-overlay-dialog {
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
}

.material-dialog.el-dialog {
  background: rgba(255, 248, 245, 0.92) !important;
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: 28px !important;
  border: 1px solid rgba(200, 180, 160, 0.4);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
}

.material-dialog .el-dialog__header {
  border-bottom: 1px solid rgba(200, 180, 160, 0.3);
  padding: 18px 24px;
}

.material-dialog .el-dialog__title {
  color: #5a4a3a;
  font-weight: 500;
  font-size: 18px;
}

.material-dialog .el-dialog__headerbtn .el-dialog__close {
  color: #8b7a66;
}

.material-dialog .el-dialog__body {
  padding: 24px;
}

.material-dialog .el-form-item__label {
  color: #6a5a4a;
}

.material-dialog .el-input__wrapper {
  background: rgba(245, 240, 235, 0.7);
  border-radius: 12px;
  box-shadow: none;
  border: 1px solid rgba(200, 180, 160, 0.3);
}

.material-dialog .el-input__wrapper:hover {
  border-color: #D45A7A;
}

.material-dialog .el-input-number .el-input__wrapper {
  background: rgba(245, 240, 235, 0.7);
}

.material-dialog .el-select .el-input__wrapper {
  background: rgba(245, 240, 235, 0.7);
}

.material-dialog .el-textarea__inner {
  background: rgba(245, 240, 235, 0.7);
  border-radius: 12px;
  border: 1px solid rgba(200, 180, 160, 0.3);
}

.material-dialog .el-textarea__inner:focus {
  border-color: #D45A7A;
}

.material-dialog .el-button--primary {
  background: #D45A7A !important;
  border: none !important;
  border-radius: 40px !important;
  padding: 10px 24px !important;
}

.material-dialog .el-button--primary:hover {
  background: #B83A5E !important;
}

.material-dialog .el-button:not(.el-button--primary) {
  background: rgba(220, 200, 180, 0.4) !important;
  border: none !important;
  border-radius: 40px !important;
  padding: 10px 24px !important;
  color: #6a5a4a !important;
}

.material-dialog .el-button:not(.el-button--primary):hover {
  background: rgba(200, 170, 140, 0.5) !important;
}
</style>