<template>
  <div class="role-container">
    <!-- 标题行 - 搜索框左，添加按钮右 -->
    <div class="header">
      <div style="display:flex;justify-content:space-between;width:100%;align-items:center;">
        <input 
          type="text" 
          class="search-input" 
          placeholder="搜索角色..." 
          v-model="searchKeyword" 
          @input="handleSearch"
        >
        <button class="add-btn" @click="openAddDialog">+ 新建角色</button>
      </div>
    </div>

    <!-- 表格 -->
    <div class="table-wrapper" v-loading="loading">
      <div class="table-scroll">
        <table class="data-table" v-if="filteredRoles.length > 0">
          <thead>
            <tr>
              <th>角色名称</th>
              <th>标识</th>
              <th>描述</th>
              <th>创建时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in filteredRoles" :key="item.id">
              <td>
                <span class="role-name" :class="getRoleNameClass(item.code)">
                  {{ item.name }}
                </span>
              </td>
              <td><code class="role-code">{{ item.code }}</code></td>
              <td>{{ item.description || '-' }}</td>
              <td>{{ item.createTime }}</td>
              <td class="actions">
                <button class="action-btn edit" @click="openEditDialog(item)">编辑</button>
                <button class="action-btn delete" @click="handleDelete(item.id)">删除</button>
              </td>
            </tr>
          </tbody>
        </table>
        <div v-else-if="!loading" class="empty-state">
          <div class="empty-icon">🔐</div>
          <div>暂无角色数据</div>
        </div>
      </div>
    </div>

    <!-- 分页 -->
    <div class="pagination" v-if="total > 0">
      <div class="page-buttons">
        <button class="page-btn" :disabled="currentPage === 1" @click="currentPage--; fetchRoleList()">‹</button>
        <span class="page-info">{{ currentPage }} / {{ totalPages }}</span>
        <button class="page-btn" :disabled="currentPage === totalPages" @click="currentPage++; fetchRoleList()">›</button>
      </div>
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog 
      v-model="dialogVisible" 
      :title="dialogTitle" 
      width="550px"
      class="glass-dialog"
      :append-to-body="true"
      @close="resetForm"
    >
      <el-form :model="formData" :rules="formRules" ref="formRef" label-width="80px">
        <el-form-item label="角色名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入角色名称，如：超级管理员" />
        </el-form-item>
        <el-form-item label="标识" prop="code">
          <el-input v-model="formData.code" placeholder="请输入角色标识，如：ADMIN" :disabled="isEdit" />
          <div class="form-tip">唯一标识，用于权限判断</div>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="formData.description" type="textarea" :rows="2" placeholder="请输入角色描述" />
        </el-form-item>
        <el-form-item label="权限分配">
          <div class="permission-tree">
            <el-tree
              ref="treeRef"
              :data="permissionTree"
              show-checkbox
              node-key="id"
              :default-checked-keys="checkedPermissions"
              :props="{ label: 'name', children: 'children' }"
              check-strictly
            />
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
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const submitting = ref(false)
const roleList = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(5)
const searchKeyword = ref('')

// 弹窗
const dialogVisible = ref(false)
const dialogTitle = ref('新增角色')
const isEdit = ref(false)
const editId = ref(null)
const formRef = ref(null)
const treeRef = ref(null)

const formData = ref({
  name: '',
  code: '',
  description: ''
})

const formRules = {
  name: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入角色标识', trigger: 'blur' }]
}

// 权限树数据
const permissionTree = ref([
  {
    id: 'material',
    name: '物料管理',
    children: [
      { id: 'material_view', name: '查看物料' },
      { id: 'material_add', name: '新增物料' },
      { id: 'material_edit', name: '编辑物料' },
      { id: 'material_delete', name: '删除物料' }
    ]
  },
  {
    id: 'supplier',
    name: '供应商管理',
    children: [
      { id: 'supplier_view', name: '查看供应商' },
      { id: 'supplier_add', name: '新增供应商' },
      { id: 'supplier_edit', name: '编辑供应商' },
      { id: 'supplier_delete', name: '删除供应商' }
    ]
  },
  {
    id: 'purchase',
    name: '采购管理',
    children: [
      { id: 'purchase_view', name: '查看采购单' },
      { id: 'purchase_add', name: '新建采购单' },
      { id: 'purchase_instock', name: '采购入库' },
      { id: 'purchase_cancel', name: '取消采购单' }
    ]
  },
  {
    id: 'stock',
    name: '库存管理',
    children: [
      { id: 'stock_view', name: '查看库存' },
      { id: 'stock_flow', name: '查看流水' }
    ]
  },
  {
    id: 'issue',
    name: '领用管理',
    children: [
      { id: 'issue_view', name: '查看领用记录' },
      { id: 'issue_create', name: '创建领用' }
    ]
  },
  {
    id: 'user',
    name: '用户管理',
    children: [
      { id: 'user_view', name: '查看用户' },
      { id: 'user_add', name: '新增用户' },
      { id: 'user_edit', name: '编辑用户' },
      { id: 'user_delete', name: '删除用户' },
      { id: 'user_resetpwd', name: '重置密码' }
    ]
  },
  {
    id: 'role',
    name: '角色管理',
    children: [
      { id: 'role_view', name: '查看角色' },
      { id: 'role_add', name: '新增角色' },
      { id: 'role_edit', name: '编辑角色' },
      { id: 'role_delete', name: '删除角色' }
    ]
  }
])

const checkedPermissions = ref([])

// 实时搜索
const handleSearch = () => {
  currentPage.value = 1
}

const filteredRoles = computed(() => {
  if (!searchKeyword.value) return roleList.value
  const kw = searchKeyword.value.toLowerCase()
  return roleList.value.filter(item =>
    item.name.toLowerCase().includes(kw) ||
    (item.code && item.code.toLowerCase().includes(kw))
  )
})

const totalPages = computed(() => Math.ceil(total.value / pageSize.value))

// 获取角色名称样式
const getRoleNameClass = (code) => {
  const map = {
    'ADMIN': 'role-admin',
    'WAREHOUSE_ADMIN': 'role-keeper',
    'USER': 'role-engineer'
  }
  return map[code] || ''
}

// 获取角色列表
const fetchRoleList = async () => {
  loading.value = true
  try {
    const res = await request.post('/api/role/page', {
      current: currentPage.value,
      size: pageSize.value
    })
    if (res.code === 200) {
      roleList.value = res.data.records || []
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
    name: '',
    code: '',
    description: ''
  }
  checkedPermissions.value = []
  isEdit.value = false
  editId.value = null
}

// 打开新增弹窗
const openAddDialog = () => {
  resetForm()
  dialogTitle.value = '新增角色'
  dialogVisible.value = true
}

// 打开编辑弹窗
const openEditDialog = (item) => {
  isEdit.value = true
  editId.value = item.id
  dialogTitle.value = '编辑角色'
  formData.value = {
    name: item.name,
    code: item.code,
    description: item.description || ''
  }
  checkedPermissions.value = []
  dialogVisible.value = true
}

// 提交表单
const submitForm = async () => {
  try {
    await formRef.value?.validate()
    submitting.value = true
    
    if (isEdit.value) {
      await request.put('/api/role/update', {
        id: editId.value,
        name: formData.value.name,
        description: formData.value.description
      })
      ElMessage.success('修改成功')
    } else {
      await request.post('/api/role/add', {
        name: formData.value.name,
        code: formData.value.code.toUpperCase(),
        description: formData.value.description
      })
      ElMessage.success('新增成功')
    }
    
    dialogVisible.value = false
    fetchRoleList()
  } catch (error) {
    if (error !== 'validate failed') {
      ElMessage.warning(error.response?.data?.message || '操作失败')
    }
  } finally {
    submitting.value = false
  }
}

// 删除角色
const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除该角色吗？此操作不可恢复。', '删除确认', {
    confirmButtonText: '确定删除',
    cancelButtonText: '取消',
    type: 'warning',
    customClass: 'glass-message-box'
  }).then(async () => {
    try {
      await request.delete(`/api/role/delete/${id}`)
      ElMessage.success('删除成功')
      fetchRoleList()
    } catch (error) {
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

onMounted(() => {
  fetchRoleList()
})
</script>

<style scoped>
/* ===== 父容器 ===== */
.role-container {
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
  min-width: 600px;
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

.role-name {
  display: inline-block;
  padding: 3px 12px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 500;
}

.role-name.role-admin {
  background: #D45A7A;
  color: white;
}

.role-name.role-keeper {
  background: #2E5A7F;
  color: white;
}

.role-name.role-engineer {
  background: #E67E22;
  color: white;
}

.role-code {
  font-family: monospace;
  font-size: 12px;
  background: rgba(200, 180, 160, 0.15);
  padding: 2px 8px;
  border-radius: 12px;
  color: #5C4E3D;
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

.empty-state {
  text-align: center;
  padding: 40px;
  color: #B8A990;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 8px;
}

.permission-tree {
  max-height: 300px;
  overflow-y: auto;
  border: 1px solid rgba(200, 180, 160, 0.2);
  border-radius: 12px;
  padding: 12px;
  background: rgba(255, 252, 248, 0.3);
}

.form-tip {
  font-size: 11px;
  color: #B8A990;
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
  .role-container {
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