<template>
  <div class="user-container">
    <!-- 标题行 - 搜索框左，添加按钮右 -->
    <div class="header">
      <div style="display:flex;justify-content:space-between;width:100%;align-items:center;">
        <input 
          type="text" 
          class="search-input" 
          placeholder="搜索用户..." 
          v-model="searchKeyword" 
          @input="handleSearch"
        >
        <button class="add-btn" @click="openAddDialog">+ 新建用户</button>
      </div>
    </div>

    <!-- 表格 -->
    <div class="table-wrapper" v-loading="loading">
      <div class="table-scroll">
        <table class="data-table" v-if="filteredUsers.length > 0">
          <thead>
            <tr>
              <th>用户名</th>
              <th>昵称</th>
              <th>角色</th>
              <th>状态</th>
              <th>创建时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in filteredUsers" :key="item.id">
              <td>{{ item.username }}</td>
              <td>{{ item.nickname || '-' }}</td>
              <td>
                <span class="role-badge" :class="getRoleClass(item.role)">
                  {{ getRoleName(item.role) }}
                </span>
              </td>
              <td>
                <el-switch 
                  v-model="item.status" 
                  active-value="ACTIVE"
                  inactive-value="DISABLED"
                  @change="toggleStatus(item)"
                  :disabled="item.role === 'ADMIN'"
                />
              </td>
              <td>{{ item.createTime }}</td>
              <td class="actions">
                <button class="action-btn edit" @click="openEditDialog(item)">编辑</button>
                <button 
                  class="action-btn delete" 
                  @click="handleDelete(item)"
                  v-if="item.role !== 'ADMIN'"
                >删除</button>
                <span v-else class="no-action">不可删除</span>
              </td>
            </tr>
          </tbody>
        </table>
        <div v-else-if="!loading" class="empty-state">
          <div class="empty-icon">👤</div>
          <div>暂无用户数据</div>
        </div>
      </div>
    </div>

    <!-- 分页 -->
    <div class="pagination" v-if="total > 0">
      <div class="page-buttons">
        <button class="page-btn" :disabled="currentPage === 1" @click="currentPage--; fetchUserList()">‹</button>
        <span class="page-info">{{ currentPage }} / {{ totalPages }}</span>
        <button class="page-btn" :disabled="currentPage === totalPages" @click="currentPage++; fetchUserList()">›</button>
      </div>
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog 
      v-model="dialogVisible" 
      :title="dialogTitle" 
      width="500px"
      class="glass-dialog"
      :append-to-body="true"
      @close="resetForm"
    >
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="formData.username" placeholder="请输入用户名" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input 
            v-model="formData.password" 
            :type="showPassword ? 'text' : 'password'" 
            :placeholder="isEdit ? '不修改请留空' : '请输入密码'"
            show-password
          />
          <div v-if="isEdit" class="password-tip">留空表示不修改密码</div>
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="formData.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="formData.role" placeholder="请选择角色" style="width: 100%">
            <el-option label="超级管理员" value="ADMIN" />
            <el-option label="仓库管理员" value="WAREHOUSE_ADMIN" />
            <el-option label="普通用户" value="USER" />
          </el-select>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const submitting = ref(false)
const userList = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(5)
const searchKeyword = ref('')

// 弹窗
const dialogVisible = ref(false)
const dialogTitle = ref('新增用户')
const isEdit = ref(false)
const editId = ref(null)
const formRef = ref(null)

const formData = ref({
  username: '',
  password: '',
  nickname: '',
  role: 'USER'
})

const showPassword = ref(false)

const formRules = computed(() => {
  const rules = {
    username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
    nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
    role: [{ required: true, message: '请选择角色', trigger: 'change' }]
  }
  if (!isEdit.value) {
    rules.password = [{ required: true, message: '请输入密码', trigger: 'blur', min: 4 }]
  }
  return rules
})

// 实时搜索
const handleSearch = () => {
  currentPage.value = 1
  // computed 自动响应
}

const filteredUsers = computed(() => {
  if (!searchKeyword.value) return userList.value
  const kw = searchKeyword.value.toLowerCase()
  return userList.value.filter(item =>
    item.username.toLowerCase().includes(kw) ||
    (item.nickname && item.nickname.toLowerCase().includes(kw))
  )
})

const totalPages = computed(() => Math.ceil(total.value / pageSize.value))

// 获取角色名称
const getRoleName = (role) => {
  const map = {
    'ADMIN': '超级管理员',
    'WAREHOUSE_ADMIN': '仓库管理员',
    'USER': '普通用户'
  }
  return map[role] || role
}

// 获取角色样式
const getRoleClass = (role) => {
  const map = {
    'ADMIN': 'role-admin',
    'WAREHOUSE_ADMIN': 'role-keeper',
    'USER': 'role-engineer'
  }
  return map[role] || 'role-default'
}

// 获取用户列表
const fetchUserList = async () => {
  loading.value = true
  try {
    const res = await request.post('/api/user/page', {
      current: currentPage.value,
      size: pageSize.value
    })
    if (res.code === 200) {
      userList.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

// 重置表单
const resetForm = () => {
  formData.value = {
    username: '',
    password: '',
    nickname: '',
    role: 'USER'
  }
  isEdit.value = false
  editId.value = null
}

// 打开新增弹窗
const openAddDialog = () => {
  resetForm()
  dialogTitle.value = '新增用户'
  dialogVisible.value = true
}

// 打开编辑弹窗
const openEditDialog = (item) => {
  isEdit.value = true
  editId.value = item.id
  dialogTitle.value = '编辑用户'
  formData.value = {
    username: item.username,
    password: '',
    nickname: item.nickname,
    role: item.role
  }
  showPassword.value = false
  dialogVisible.value = true
}

// 提交表单
const submitForm = async () => {
  try {
    await formRef.value?.validate()
    submitting.value = true
    
    if (isEdit.value) {
      const updateData = {
        id: editId.value,
        nickname: formData.value.nickname,
        role: formData.value.role
      }
      if (formData.value.password) {
        updateData.password = formData.value.password
      }
      await request.put('/api/user/update', updateData)
      ElMessage.success('修改成功')
    } else {
      await request.post('/api/user/add', {
        username: formData.value.username,
        password: formData.value.password,
        nickname: formData.value.nickname,
        role: formData.value.role
      })
      ElMessage.success('新增成功')
    }
    
    dialogVisible.value = false
    fetchUserList()
  } catch (error) {
    if (error !== 'validate failed') {
      ElMessage.warning(error.response?.data?.message || '操作失败')
    }
  } finally {
    submitting.value = false
  }
}

// 切换状态
const toggleStatus = async (item) => {
  try {
    await request.put(`/api/user/toggleStatus/${item.id}`)
    const statusText = item.status === 'ACTIVE' ? '启用' : '禁用'
    ElMessage.success(`账号已${statusText}`)
    fetchUserList()
  } catch (error) {
    ElMessage.error('操作失败')
    item.status = item.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE'
  }
}

// 删除用户
const handleDelete = (item) => {
  if (item.username === 'admin') {
    ElMessage.warning('不能删除超级管理员账号')
    return
  }
  
  ElMessageBox.confirm(`确定删除用户 "${item.username}" 吗？此操作不可恢复。`, '删除确认', {
    confirmButtonText: '确定删除',
    cancelButtonText: '取消',
    type: 'warning',
    customClass: 'glass-message-box'
  }).then(async () => {
    try {
      await request.delete(`/api/user/delete/${item.id}`)
      ElMessage.success('删除成功')
      fetchUserList()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

onMounted(() => {
  fetchUserList()
})
</script>

<style scoped>
/* ===== 父容器 ===== */
.user-container {
  padding: 24px 32px;
  width: 100%;
  height: calc(100vh - 118px);
  display: flex;
  flex-direction: column;
  gap: 16px;
  overflow: hidden;
  box-sizing: border-box;
  border-radius: 20px;
  background: transparent;
}

/* ===== 标题行 ===== */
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
.table-wrapper {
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
.data-table {
  width: 100%;
  min-width: 700px;
  border-collapse: collapse;
}

.data-table th,
.data-table td {
  padding: 10px 14px;
  text-align: left;
  border-bottom: 2px solid rgba(200, 180, 160, 0.3);
}

.data-table th {
  background: rgba(245, 240, 232, 0.3);
  color: #5C4E3D;
  font-weight: 600;
  font-size: 12px;
  position: sticky;
  top: 0;
  z-index: 2;
}

.data-table tr:hover {
  background: rgba(200, 180, 160, 0.05);
}

.data-table tr:last-child td {
  border-bottom: none;
}

.role-badge {
  display: inline-block;
  padding: 3px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.role-admin {
  background: #D45A7A;
  color: white;
}

.role-keeper {
  background: #2E5A7F;
  color: white;
}

.role-engineer {
  background: #E67E22;
  color: white;
}

.actions {
  white-space: nowrap;
}

.action-btn {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  cursor: pointer;
  border: none;
  transition: 0.2s;
  margin-right: 4px;
}

.action-btn:last-child {
  margin-right: 0;
}

.action-btn.edit {
  background: rgba(200, 180, 160, 0.2);
  color: #5C4E3D;
}

.action-btn.edit:hover {
  background: #D45A7A;
  color: white;
}

.action-btn.delete {
  background: none;
  border: 1px solid #D45A7A;
  color: #D45A7A;
}

.action-btn.delete:hover {
  background: #D45A7A;
  color: white;
}

.no-action {
  color: #B8A990;
  font-size: 12px;
}

.empty-state {
  text-align: center;
  padding: 40px;
  color: #B8A990;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 8px;
}

.password-tip {
  font-size: 12px;
  color: #8B7A66;
  margin-top: 4px;
}

/* ===== 分页 ===== */
.pagination {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  flex-shrink: 0;
  padding-top: 10px;
}

.page-buttons {
  display: flex;
  align-items: center;
  gap: 10px;
}


.page-btn {
  padding: 4px 12px;
  border-radius: 8px;
  background:rgba(200, 180, 160, 0.3);
  cursor: pointer;
  font-size: 17px;
  transition: all 0.3s ease;
  font-family: 'Quicksand', sans-serif;
  color: black;  
}

.page-btn:hover:not(:disabled) {
  border-color: #D45A7A;
  color: #D45A7A;
}

.page-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.page-info {
  font-size: 13px;
  color: #5C4E3D;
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
  .user-container {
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

<!-- ===== 弹窗样式 ===== -->
<style>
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

.glass-message-box .el-button:not(.el-button--primary) {
  background: rgba(220, 200, 180, 0.4) !important;
  border: none !important;
  border-radius: 40px !important;
  color: #6a5a4a !important;
}

.glass-message-box .el-button:not(.el-button--primary):hover {
  background: rgba(200, 170, 140, 0.5) !important;
}
</style>