<template>
  <div class="profile-container">
    <div class="profile-content">
      <!-- 左侧：个人信息卡片 -->
      <div class="profile-card">
        <div class="card-header">
          <h3>📋 个人信息</h3>
        </div>
        <div class="card-body">
          <div class="info-item">
            <span class="info-label">用户名</span>
            <span class="info-value">{{ userInfo.username }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">昵称</span>
            <span class="info-value">{{ userInfo.nickname || '-' }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">角色</span>
            <span class="role-badge" :class="getRoleClass(userInfo.role)">
              {{ getRoleName(userInfo.role) }}
            </span>
          </div>
          <div class="info-item">
            <span class="info-label">手机号</span>
            <span class="info-value">{{ userInfo.phone || '-' }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">账号状态</span>
            <span class="status-badge" :class="userInfo.status === 'ACTIVE' ? 'status-active' : 'status-disabled'">
              {{ userInfo.status === 'ACTIVE' ? '启用' : '禁用' }}
            </span>
          </div>
          <div class="info-item">
            <span class="info-label">创建时间</span>
            <span class="info-value time">{{ userInfo.createTime }}</span>
          </div>
          <button class="edit-profile-btn" @click="openProfileDialog">
            ✏️ 修改信息
          </button>
        </div>
      </div>

      <!-- 右侧：安全设置 -->
      <div class="security-card">
        <div class="card-header">
          <h3>🔐 安全设置</h3>
        </div>
        <div class="card-body">
          <div class="security-item">
            <div class="security-info">
              <h4>登录密码</h4>
              <p>定期更换密码可以提高账号安全性</p>
            </div>
            <button class="change-pwd-btn" @click="openPwdDialog">
              修改密码
            </button>
          </div>
          
          <div class="tips-section">
            <h4>💡 安全建议</h4>
            <ul class="tips-list">
              <li>密码长度至少6位，建议包含字母和数字</li>
              <li>不要使用与其他网站相同的密码</li>
              <li>定期更换密码，建议每3个月更换一次</li>
              <li>不要在公共电脑上保存密码</li>
            </ul>
          </div>
        </div>
      </div>
    </div>

    <!-- 修改个人信息弹窗 -->
    <el-dialog 
      v-model="profileDialogVisible" 
      title="修改个人信息" 
      width="450px"
      class="glass-dialog"
      :append-to-body="true"
    >
      <el-form :model="profileForm" label-width="80px">
        <el-form-item label="昵称">
          <el-input v-model="profileForm.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="profileForm.phone" placeholder="请输入手机号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="profileDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitProfile" :loading="profileLoading">
            保存
          </el-button>
        </div>
      </template>
    </el-dialog>

    <!-- 修改密码弹窗 -->
    <el-dialog 
      v-model="pwdDialogVisible" 
      title="修改密码" 
      width="450px"
      class="glass-dialog"
      :append-to-body="true"
      @close="resetPwdForm"
    >
      <el-form :model="pwdForm" :rules="pwdRules" ref="pwdFormRef" label-width="100px">
        <el-form-item label="旧密码" prop="oldPassword">
          <el-input 
            v-model="pwdForm.oldPassword" 
            type="password" 
            placeholder="请输入旧密码"
            show-password
          />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input 
            v-model="pwdForm.newPassword" 
            type="password" 
            placeholder="请输入新密码（至少6位）"
            show-password
          />
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input 
            v-model="pwdForm.confirmPassword" 
            type="password" 
            placeholder="请再次输入新密码"
            show-password
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="pwdDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitPwd" :loading="pwdLoading">
            确认修改
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

// 用户信息
const userInfo = ref({})
const loading = ref(false)

// 修改信息弹窗
const profileDialogVisible = ref(false)
const profileForm = ref({
  nickname: '',
  phone: ''
})
const profileLoading = ref(false)

// 修改密码弹窗
const pwdDialogVisible = ref(false)
const pwdForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})
const pwdLoading = ref(false)
const pwdFormRef = ref(null)

// 密码表单验证规则
const validateConfirmPwd = (rule, value, callback) => {
  if (value !== pwdForm.value.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const pwdRules = {
  oldPassword: [
    { required: true, message: '请输入旧密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPwd, trigger: 'blur' }
  ]
}

// 获取当前用户信息
const fetchUserInfo = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/user/current')
    if (res.code === 200) {
      userInfo.value = res.data
      profileForm.value = {
        nickname: res.data.nickname || '',
        phone: res.data.phone || ''
      }
    } else {
      ElMessage.error(res.message || '获取用户信息失败')
    }
  } catch (error) {
    ElMessage.error('获取用户信息失败')
  } finally {
    loading.value = false
  }
}

// 获取角色名称
const getRoleName = (role) => {
  const map = {
    'ADMIN': '超级管理员',
    'WAREHOUSE_ADMIN': '仓库管理员',
    'USER': '普通用户'
  }
  return map[role] || role
}

// 获取角色样式类
const getRoleClass = (role) => {
  const map = {
    'ADMIN': 'role-admin',
    'WAREHOUSE_ADMIN': 'role-keeper',
    'USER': 'role-engineer'
  }
  return map[role] || 'role-default'
}

// 打开修改信息弹窗
const openProfileDialog = () => {
  profileForm.value = {
    nickname: userInfo.value.nickname || '',
    phone: userInfo.value.phone || ''
  }
  profileDialogVisible.value = true
}

// 提交修改信息
const submitProfile = async () => {
  profileLoading.value = true
  try {
    const res = await request.put('/api/user/updateProfile', profileForm.value)
    if (res.code === 200) {
      ElMessage.success('修改成功')
      profileDialogVisible.value = false
      await fetchUserInfo()
    } else {
      ElMessage.error(res.message || '修改失败')
    }
  } catch (error) {
    ElMessage.error('修改失败')
  } finally {
    profileLoading.value = false
  }
}

// 打开修改密码弹窗
const openPwdDialog = () => {
  pwdDialogVisible.value = true
}

// 重置密码表单
const resetPwdForm = () => {
  pwdForm.value = {
    oldPassword: '',
    newPassword: '',
    confirmPassword: ''
  }
  pwdFormRef.value?.resetFields()
}

// 提交修改密码
const submitPwd = async () => {
  try {
    await pwdFormRef.value?.validate()
    
    pwdLoading.value = true
    const res = await request.put('/api/user/changePwd', {
      oldPassword: pwdForm.value.oldPassword,
      newPassword: pwdForm.value.newPassword
    })
    
    if (res.code === 200) {
      ElMessage.success('密码修改成功')
      pwdDialogVisible.value = false
      resetPwdForm()
    } else {
      ElMessage.error(res.message || '密码修改失败')
    }
  } catch (error) {
    if (error !== 'validate failed') {
      ElMessage.error(error.response?.data?.message || '密码修改失败')
    }
  } finally {
    pwdLoading.value = false
  }
}

onMounted(() => {
  fetchUserInfo()
})
</script>

<style scoped>
/* ===== 父容器 ===== */
.profile-container {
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
  justify-content: flex-start;
  align-items: center;
  flex-shrink: 0;
  padding-bottom: 8px;
}

.page-title {
  font-size: 24px;
  font-weight: 500;
  color: #2D2B26;
  margin: 0;
}

/* ===== 内容区域 ===== */
.profile-content {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  flex: 1;
  min-height: 0;
}

.profile-card,
.security-card {
  background: rgba(255, 252, 248, 0.7);
  backdrop-filter: blur(8px);
  border-radius: 20px;
  border: 1px solid rgba(200, 180, 160, 0.15);
  box-shadow: 
    inset 0 6px 18px rgba(160, 140, 120, 0.4),
    inset 0 -2px 8px rgba(255, 255, 255, 0.6);
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.card-header {
  padding: 14px 20px;
  border-bottom: 1px solid rgba(200, 180, 160, 0.15);
  background: rgba(245, 240, 232, 0.2);
  flex-shrink: 0;
}

.card-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: #2D2B26;
  margin: 0;
}

.card-body {
  padding: 16px 20px;
  flex: 1;
  overflow-y: auto;
}

/* ===== 信息项 ===== */
.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid rgba(200, 180, 160, 0.1);
}

.info-item:last-of-type {
  border-bottom: none;
}

.info-label {
  font-size: 14px;
  color: #8B7A66;
}

.info-value {
  font-size: 14px;
  color: #2D2B26;
  font-weight: 500;
}

.info-value.time {
  font-size: 13px;
  color: #B8A990;
}

.role-badge,
.status-badge {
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

.status-active {
  background: rgba(39, 174, 96, 0.15);
  color: #27AE60;
}

.status-disabled {
  background: rgba(200, 180, 160, 0.2);
  color: #8B7A66;
}

/* ===== 按钮 ===== */
.edit-profile-btn {
  width: 100%;
  background: rgba(200, 180, 160, 0.2);
  color: #5C4E3D;
  border: none;
  padding: 10px 20px;
  border-radius: 40px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  margin-top: 12px;
}

.edit-profile-btn:hover {
  background: #D45A7A;
  color: white;
}

.security-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 16px;
  background: rgba(255, 252, 248, 0.4);
  border-radius: 12px;
  margin-bottom: 16px;
}

.security-info h4 {
  font-size: 14px;
  color: #2D2B26;
  margin: 0 0 2px 0;
}

.security-info p {
  font-size: 12px;
  color: #8B7A66;
  margin: 0;
}

.change-pwd-btn {
  background: #D45A7A;
  color: white;
  border: none;
  padding: 6px 18px;
  border-radius: 40px;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
  flex-shrink: 0;
}

.change-pwd-btn:hover {
  background: #B83A5E;
}

.tips-section {
  background: rgba(255, 252, 248, 0.3);
  border-radius: 12px;
  padding: 14px 16px;
}

.tips-section h4 {
  font-size: 14px;
  color: #2D2B26;
  margin: 0 0 10px 0;
}

.tips-list {
  margin: 0;
  padding-left: 18px;
  color: #5C4E3D;
  font-size: 13px;
  line-height: 1.8;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

/* ===== 滚动条 ===== */
.card-body::-webkit-scrollbar {
  width: 4px;
}

.card-body::-webkit-scrollbar-track {
  background: rgba(200, 180, 160, 0.1);
  border-radius: 3px;
}

.card-body::-webkit-scrollbar-thumb {
  background: rgba(200, 180, 160, 0.3);
  border-radius: 3px;
}

@media (max-width: 900px) {
  .profile-container {
    padding: 16px;
    height: calc(100vh - 120px);
  }
  .profile-content {
    grid-template-columns: 1fr;
    gap: 12px;
  }
}

@media (max-width: 600px) {
  .profile-container {
    padding: 12px;
  }
  .card-body {
    padding: 12px 14px;
  }
  .security-item {
    flex-direction: column;
    gap: 10px;
    align-items: flex-start;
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
</style>