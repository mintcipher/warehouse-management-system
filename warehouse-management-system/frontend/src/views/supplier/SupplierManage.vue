<template>
  <div class="supplier-container">
    <!-- 标题行 - 搜索框左，添加按钮右 -->
    <div class="header">
      <div style="display:flex;justify-content:space-between;width:100%;align-items:center;">
        <input 
          type="text" 
          class="search-input" 
          placeholder="搜索供应商..." 
          v-model="searchKeyword" 
          @input="handleSearch"
        >
        <button class="add-btn" @click="openAddDialog">+ 新建供应商</button>
      </div>
    </div>

    <!-- 表格 -->
    <div class="supplier-table-wrapper">
      <div class="table-scroll">
        <table class="supplier-table">
          <thead>
            <tr>
              <th>名称</th>
              <th>联系人</th>
              <th>电话</th>
              <th>地址</th>
              <th>创建时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in filteredSuppliers" :key="item.id">
              <td>{{ item.name }}</td>
              <td>{{ item.contact }}</td>
              <td>{{ item.phone }}</td>
              <td>{{ item.address || '-' }}</td>
              <td>{{ formatTime(item.createTime) }}</td>
              <td>
                <button class="edit-btn" @click="openEditDialog(item)">编辑</button>
                <button class="delete-btn" @click="handleDelete(item.id)">删除</button>
              </td>
            </tr>
          </tbody>
        </table>
        <div v-if="filteredSuppliers.length === 0" class="empty-state">
          <div style="font-size:64px">📭</div>
          <div>暂无供应商</div>
        </div>
      </div>
    </div>

    <!-- 弹窗 -->
    <el-dialog 
      v-model="dialogVisible" 
      :title="dialogTitle" 
      width="500px"
      class="glass-dialog"
      :append-to-body="true"
    >
      <el-form :model="formData" label-width="80px">
        <el-form-item label="供应商名称">
          <el-input v-model="formData.name" placeholder="请输入供应商名称" />
        </el-form-item>
        <el-form-item label="联系人">
          <el-input v-model="formData.contact" placeholder="请输入联系人" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="formData.phone" placeholder="请输入电话" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="formData.address" placeholder="请输入地址" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="formData.remark" type="textarea" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">确定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const suppliers = ref([])
const loading = ref(false)
const searchKeyword = ref('')

const dialogVisible = ref(false)
const dialogTitle = ref('新增供应商')
const isEdit = ref(false)
const editId = ref(null)

const formData = ref({
  name: '',
  contact: '',
  phone: '',
  address: '',
  remark: ''
})

// 实时搜索
const handleSearch = () => {
  // computed 自动响应
}

const filteredSuppliers = computed(() => {
  if (!searchKeyword.value) return suppliers.value
  const kw = searchKeyword.value.toLowerCase()
  return suppliers.value.filter(item =>
    item.name.toLowerCase().includes(kw) ||
    item.contact.toLowerCase().includes(kw) ||
    item.phone.includes(kw)
  )
})

// 获取供应商列表
const fetchSuppliers = async () => {
  loading.value = true
  try {
    const res = await request.post('/api/supplier/page', {
      current: 1,
      size: 100
    })
    if (res.code === 200) {
      suppliers.value = res.data.records || []
    }
  } catch (error) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  formData.value = {
    name: '',
    contact: '',
    phone: '',
    address: '',
    remark: ''
  }
  isEdit.value = false
  editId.value = null
}

const openAddDialog = () => {
  resetForm()
  dialogTitle.value = '新增供应商'
  dialogVisible.value = true
}

const openEditDialog = (item) => {
  isEdit.value = true
  editId.value = item.id
  dialogTitle.value = '编辑供应商'
  formData.value = {
    name: item.name,
    contact: item.contact,
    phone: item.phone,
    address: item.address || '',
    remark: item.remark || ''
  }
  dialogVisible.value = true
}

const submitForm = async () => {
  if (!formData.value.name) {
    ElMessage.warning('请填写供应商名称')
    return
  }
  if (!formData.value.contact) {
    ElMessage.warning('请填写联系人')
    return
  }
  if (!formData.value.phone) {
    ElMessage.warning('请填写电话')
    return
  }
  if (!/^1[3-9]\d{9}$/.test(formData.value.phone)) {
    ElMessage.warning('请输入正确的手机号码')
    return
  }

  try {
    if (isEdit.value) {
      await request.put('/api/supplier/update', {
        id: editId.value,
        ...formData.value
      })
      ElMessage.success('修改成功')
    } else {
      await request.post('/api/supplier/add', formData.value)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    resetForm()
    fetchSuppliers()
  } catch (error) {
    ElMessage.error(isEdit.value ? '修改失败' : '新增失败')
  }
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除该供应商吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
    customClass: 'glass-message-box'
  }).then(async () => {
    try {
      await request.delete(`/api/supplier/delete/${id}`)
      ElMessage.success('删除成功')
      fetchSuppliers()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

const formatTime = (timeStr) => {
  if (!timeStr) return '-'
  return timeStr.replace('T', ' ').substring(0, 19)
}

onMounted(() => {
  fetchSuppliers()
})
</script>

<style scoped>
/* ===== 父容器 ===== */
.supplier-container {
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

/* ===== 表格容器 ===== */
.supplier-table-wrapper {
  flex: 1;
  min-height: 0;
  background: rgba(255, 252, 248, 0.7);
  border-radius: 20px;
  padding: 12px;
  box-shadow: 
    inset 0 6px 18px rgba(160, 140, 120, 0.4),
    inset 0 -2px 8px rgba(255, 255, 255, 0.6);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.table-scroll {
  flex: 1;
  overflow-y: auto;
  overflow-x: auto;
}

/* ===== 表格 ===== */
.supplier-table {
  width: 100%;
  border-collapse: collapse;
  min-width: 700px;
}

.supplier-table th,
.supplier-table td {
  padding: 12px 16px;
  text-align: left;
  border-bottom: 2px solid rgba(200, 180, 160, 0.3);
}

.supplier-table th {
  background: rgba(245, 240, 232, 0.3);
  color: #5C4E3D;
  font-weight: 600;
  font-size: 13px;
  position: sticky;
  top: 0;
  z-index: 2;
}

.supplier-table tr:hover {
  background: rgba(200, 180, 160, 0.05);
}

.supplier-table tr:last-child td {
  border-bottom: none;
}

/* ===== 按钮 ===== */
.edit-btn {
  background: #D45A7A;
  border: none;
  padding: 4px 14px;
  border-radius: 20px;
  cursor: pointer;
  margin-right: 8px;
  color: white;
  transition: 0.2s;
  font-size: 12px;
}

.edit-btn:hover {
  background: #B83A5E;
  transform: scale(1.05);
}

.delete-btn {
  background: rgba(200, 180, 160, 0.3);
  border: none;
  padding: 4px 14px;
  border-radius: 20px;
  cursor: pointer;
  transition: 0.2s;
  font-size: 12px;
  color: #5C4E3D;
}

.delete-btn:hover {
  background: #C23B22;
  color: white;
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

/* ===== 滚动条 ===== */
.table-scroll::-webkit-scrollbar {
  width: 5px;
  height: 5px;
}

.table-scroll::-webkit-scrollbar-track {
  background: rgba(200, 180, 160, 0.1);
  border-radius: 3px;
}

.table-scroll::-webkit-scrollbar-thumb {
  background: rgba(200, 180, 160, 0.3);
  border-radius: 3px;
}

.table-scroll::-webkit-scrollbar-thumb:hover {
  background: rgba(200, 180, 160, 0.5);
}

@media (max-width: 768px) {
  .supplier-container {
    padding: 16px;
    height: calc(100vh - 120px);
  }
  .search-input {
    width: 160px;
  }
  .add-btn {
    padding: 8px 14px;
    font-size: 13px;
  }
}
</style>

<style>
/* ===== 供应商弹窗 - 毛玻璃暖白风格 ===== */
.glass-dialog .el-overlay-dialog {
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
}

.glass-dialog.el-dialog {
  background: rgba(255, 248, 245, 0.92) !important;
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: 28px !important;
  border: 1px solid rgba(200, 180, 160, 0.4);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
}

.glass-dialog .el-dialog__header {
  border-bottom: 1px solid rgba(200, 180, 160, 0.3);
  padding: 18px 24px;
}

.glass-dialog .el-dialog__title {
  color: #5a4a3a;
  font-weight: 500;
  font-size: 18px;
}

.glass-dialog .el-dialog__headerbtn .el-dialog__close {
  color: #8b7a66;
}

.glass-dialog .el-dialog__body {
  padding: 24px;
}

.glass-dialog .el-form-item__label {
  color: #6a5a4a;
}

.glass-dialog .el-input__wrapper {
  background: rgba(245, 240, 235, 0.7);
  border-radius: 12px;
  box-shadow: none;
  border: 1px solid rgba(200, 180, 160, 0.3);
}

.glass-dialog .el-input__wrapper:hover {
  border-color: #D45A7A;
}

.glass-dialog .el-select .el-input__wrapper {
  background: rgba(245, 240, 235, 0.7);
}

.glass-dialog .el-textarea__inner {
  background: rgba(245, 240, 235, 0.7);
  border-radius: 12px;
  border: 1px solid rgba(200, 180, 160, 0.3);
}

.glass-dialog .el-textarea__inner:focus {
  border-color: #D45A7A;
}

.glass-dialog .el-button--primary {
  background: #D45A7A !important;
  border: none !important;
  border-radius: 40px !important;
  padding: 10px 24px !important;
}

.glass-dialog .el-button--primary:hover {
  background: #B83A5E !important;
}

.glass-dialog .el-button:not(.el-button--primary) {
  background: rgba(220, 200, 180, 0.4) !important;
  border: none !important;
  border-radius: 40px !important;
  padding: 10px 24px !important;
  color: #6a5a4a !important;
}

.glass-dialog .el-button:not(.el-button--primary):hover {
  background: rgba(200, 170, 140, 0.5) !important;
}

.glass-message-box {
  background: rgba(255, 248, 245, 0.96) !important;
  backdrop-filter: blur(20px);
  border-radius: 24px !important;
  border: 1px solid rgba(200, 180, 160, 0.4);
}

.glass-message-box .el-message-box__header {
  border-bottom: 1px solid rgba(200, 180, 160, 0.3);
}

.glass-message-box .el-message-box__content {
  color: #5a4a3a;
}

.glass-message-box .el-button--primary {
  background: #D45A7A !important;
  border: none !important;
  border-radius: 40px !important;
}

.glass-message-box .el-button--primary:hover {
  background: #B83A5E !important;
}
</style>