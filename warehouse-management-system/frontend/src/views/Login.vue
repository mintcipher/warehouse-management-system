<template>
  <div class="login-container">
    <!-- 顶部导航栏 -->
    <nav class="navbar">
      <!-- Logo -->
      <div class="nav-brand">
        <img src="@/assets/logo.png" alt="Logo" class="brand-logo">
        <span class="brand-text">WMS</span>
      </div>

      <!-- 中间导航 -->
      <ul class="nav-menu">
        <!-- 产品功能 -->
        <li class="nav-item" @mouseenter="activeNav = 'product'" @mouseleave="activeNav = null">
          <a href="#" @click.prevent>产品功能</a>
          <div class="nav-dropdown" v-show="activeNav === 'product'">
            <div class="dropdown-content">
              <div class="feature-item">智能库存追踪</div>
              <div class="feature-item">出入库管理</div>
              <div class="feature-item">多角色权限管理</div>
              <div class="feature-item">实时数据看板</div>
            </div>
          </div>
        </li>

        <!-- 帮助中心 -->
        <li class="nav-item" @mouseenter="activeNav = 'help'" @mouseleave="activeNav = null">
          <a href="#" @click.prevent>帮助中心</a>
          <div class="nav-dropdown" v-show="activeNav === 'help'">
            <div class="dropdown-content">
              <div class="feature-item">使用文档</div>
              <div class="feature-item">常见问题</div>
              <div class="feature-item">联系我们</div>
            </div>
          </div>
        </li>

        <!-- 关于我们 -->
        <li class="nav-item" @mouseenter="activeNav = 'about'" @mouseleave="activeNav = null">
          <a href="#" @click.prevent>关于我们</a>
          <div class="nav-dropdown" v-show="activeNav === 'about'">
            <div class="dropdown-content">
              <div class="feature-item">第四小组 · 仓库管理系统</div>
              <div class="feature-item" style="font-size:0.75rem;color:#8B7A66;padding-top:0;">用心做好每一个细节</div>
            </div>
          </div>
        </li>
      </ul>

      <!-- 右上角：登录 + 注册 -->
      <div class="nav-actions">
        <button class="nav-login" @click="openLoginModal">登录</button>
        <button class="nav-register" @click="openRegisterModal">注册</button>
      </div>
    </nav>

    <!-- 中心内容区 -->
    <div class="center-content">
      <h1 class="main-title">WMS · 仓库管理系统</h1>
      <div class="divider"></div>
      <p class="slogan">让仓储管理更简单</p>
      <p class="subtitle">高效管理 · 智能仓储</p>
      <p class="description">智能材料追踪 · 便捷库存管理 · 多角色协作</p>
      <div class="action-buttons">
        <button class="btn-start" @click="openLoginModal">
          立即使用
          <svg class="arrow-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
            <line x1="5" y1="12" x2="19" y2="12"></line>
            <polyline points="12 5 19 12 12 19"></polyline>
          </svg>
        </button>
      </div>
    </div>

    <!-- 登录弹窗 -->
    <div v-if="loginModalVisible" class="modal-overlay" @click="closeLoginModal">
      <div class="glass-modal" @click.stop>
        <div class="modal-header">
          <h3>用户登录</h3>
          <button class="close-modal" @click="closeLoginModal">&times;</button>
        </div>
        <form @submit.prevent="handleLogin">
          <input type="text" v-model="loginForm.username" placeholder="请输入用户名" required>
          <input type="password" v-model="loginForm.password" placeholder="请输入密码" required>
          <button type="submit" class="modal-btn">登 录</button>
        </form>
        <p>没有账号？<a href="#" @click.prevent="switchToRegister">立即注册</a></p>
      </div>
    </div>

    <!-- 注册弹窗 -->
    <div v-if="registerModalVisible" class="modal-overlay" @click="closeRegisterModal">
      <div class="glass-modal" @click.stop>
        <div class="modal-header">
          <h3>用户注册</h3>
          <button class="close-modal" @click="closeRegisterModal">&times;</button>
        </div>
        <form @submit.prevent="handleRegister">
          <input type="text" v-model="registerForm.username" placeholder="请输入用户名" required>
          <input type="tel" v-model="registerForm.phone" placeholder="请输入手机号" required>
          <input type="password" v-model="registerForm.password" placeholder="请输入密码" required>
          <select v-model="registerForm.role">
            <option value="USER">普通用户</option>
            <option value="WAREHOUSE_ADMIN">仓库管理员</option>
          </select>
          <button type="submit" class="modal-btn">立即注册</button>
        </form>
        <p>已有账号？<a href="#" @click.prevent="switchToLogin">立即登录</a></p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import { usePermissionStore } from '@/stores/permission'

const router = useRouter()
const permissionStore = usePermissionStore()
const activeNav = ref(null)
const loginModalVisible = ref(false)
const registerModalVisible = ref(false)

const loginForm = ref({ username: '', password: '' })
const registerForm = ref({ username: '', phone: '', password: '', role: 'USER' })

const openLoginModal = () => {
  registerModalVisible.value = false
  loginModalVisible.value = true
}

const closeLoginModal = () => {
  loginModalVisible.value = false
  loginForm.value = { username: '', password: '' }
}

const openRegisterModal = () => {
  loginModalVisible.value = false
  registerModalVisible.value = true
}

const closeRegisterModal = () => {
  registerModalVisible.value = false
  registerForm.value = { username: '', phone: '', password: '', role: 'USER' }
}

const switchToRegister = () => {
  closeLoginModal()
  setTimeout(openRegisterModal, 100)
}

const switchToLogin = () => {
  closeRegisterModal()
  setTimeout(openLoginModal, 100)
}

const handleLogin = async () => {
  const { username, password } = loginForm.value
  if (!username || !password) {
    ElMessage.warning('请填写完整信息')
    return
  }

  try {
    const res = await request.post('/api/auth/login', {
      username,
      password
    })

    if (res.code === 200 && res.data) {
      localStorage.clear()
      localStorage.setItem('token', res.data.token)
      localStorage.setItem('role', res.data.role)
      localStorage.setItem('username', res.data.username)
      localStorage.setItem('userId', res.data.userId || '')

      ElMessage.success(`欢迎，${res.data.username}`)
      closeLoginModal()

      await permissionStore.fetchPermissions()

      setTimeout(() => {
        router.push('/dashboard/home')
      }, 100)
    }
  } catch (error) {
    ElMessage.error(error.message || '登录失败，请检查用户名和密码')
  }
}

const handleRegister = async () => {
  const { username, phone, password, role } = registerForm.value
  if (!username || !phone || !password) {
    ElMessage.warning('请填写完整信息')
    return
  }
  if (!/^1[3-9]\d{9}$/.test(phone)) {
    ElMessage.warning('请输入正确的手机号码')
    return
  }
  if (password.length < 4) {
    ElMessage.warning('密码至少4位')
    return
  }

  try {
    await request.post('/api/auth/register', {
      username,
      password,
      role,
      phone,
      nickname: username
    })

    ElMessage.success(`注册成功，欢迎 ${username}`)
    closeRegisterModal()
    setTimeout(() => {
      loginForm.value = { username, password: '' }
      openLoginModal()
    }, 300)
  } catch (error) {
    ElMessage.error(error.message || '注册失败')
  }
}
</script>

<style scoped>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

/* ===== 背景容器 ===== */
.login-container {
  min-height: 100vh;
  width: 100%;
  background: url('@/assets/7.png') center/cover no-repeat;
  position: relative;
}

.login-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(245, 240, 232, 0.4);
  pointer-events: none;
}

/* ===== 顶部导航栏 ===== */
.navbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 100;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 60px;
  height: 70px;
  background: rgba(255, 252, 248, 0.7);
  backdrop-filter: blur(12px);
  border-bottom: 2px solid rgba(200, 70, 90, 0.3);
  box-shadow: 0 2px 20px rgba(0, 0, 0, 0.04);
}

/* Logo */
.nav-brand {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
  margin-left: 60px;
}

.brand-logo {
  height: 55px;
  width: auto;
  display: block;
  object-fit: contain;
}

.brand-text {
  font-size: 1.1rem;
  font-weight: 700;
  color: #2D2B26;
  font-family: 'Playfair Display', serif;
  letter-spacing: 0.5px;
}

/* 中间导航 */
.nav-menu {
  display: flex;
  gap: 32px;
  list-style: none;
  margin: 0;
  padding: 0;
  align-items: center;
}

.nav-item {
  position: relative;
  padding: 6px 0;
}

.nav-item a {
  text-decoration: none;
  color: #5B442A;
  font-size: 0.95rem;
  font-weight: 500;
  padding: 6px 0;
  font-family: 'Quicksand', sans-serif;
  transition: color 0.3s;
  position: relative;
}

.nav-item a::after {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 0;
  width: 0;
  height: 2px;
  background: rgba(200, 70, 90, 0.9);
  transition: width 0.3s;
}

.nav-item a:hover {
  color: rgba(200, 70, 90, 0.9);
}

.nav-item a:hover::after {
  width: 100%;
}

/* ===== 下拉菜单 ===== */
.nav-dropdown {
  position: absolute;
  top: calc(100% + 12px);
  left: 0;
  z-index: 200;
}

.dropdown-content {
  width: 200px;
  background: rgba(255, 252, 248, 0.98);
  backdrop-filter: blur(16px);
  border: 1px solid rgba(200, 180, 160, 0.25);
  border-radius: 12px;
  padding: 10px 0;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.08);
}

.dropdown-content::before {
  content: '';
  position: absolute;
  top: -6px;
  left: 20px;
  border-left: 6px solid transparent;
  border-right: 6px solid transparent;
  border-bottom: 6px solid rgba(200, 180, 160, 0.25);
}

.dropdown-content::after {
  content: '';
  position: absolute;
  top: -4px;
  left: 20px;
  border-left: 6px solid transparent;
  border-right: 6px solid transparent;
  border-bottom: 6px solid rgba(255, 252, 248, 0.98);
}

.feature-item {
  font-size: 0.85rem;
  line-height: 1.8;
  color: #5A4A3A;
  padding: 4px 20px;
  cursor: pointer;
  transition: all 0.2s;
}

.feature-item:hover {
  color: rgba(200, 70, 90, 0.9);
  background: rgba(200, 70, 90, 0.06);
}

/* 右上角：登录 + 注册 */
.nav-actions {
  display: flex;
  gap: 12px;
  flex-shrink: 0;
  align-items: center;
}

.nav-login {
  padding: 8px 20px;
  border: 1px solid rgba(200, 70, 90, 0.9);
  border-radius: 50px;
  background: transparent;
  color: rgba(200, 70, 90, 0.9);
  font-size: 0.9rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
  font-family: 'Quicksand', sans-serif;
}

.nav-login:hover {
  color: rgba(200, 70, 90, 0.9);
  background: rgba(200, 70, 90, 0.08);
}

.nav-register {
  padding: 8px 20px;
  border: none;
  border-radius: 50px;
  background: rgba(200, 70, 90, 0.9);
  color: white;
  font-size: 0.9rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
  font-family: 'Quicksand', sans-serif;
}

.nav-register:hover {
  background: rgba(180, 50, 70, 0.9);
  transform: translateY(-1px);
  box-shadow: 0 4px 16px rgba(200, 70, 90, 0.35);
}

/* ===== 中心内容区 ===== */
.center-content {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  text-align: center;
  width: 100%;
  z-index: 1;
  padding: 0 20px;
  margin-top: 15px;
}

/* ===== 主标题 ===== */
.main-title {
  font-family: 'Cormorant Garamond', serif;
  font-weight: 600;
  font-size: clamp(2.8rem, 6vw, 4.2rem);
  color: #2D2B26;
  letter-spacing: -0.5px;
  margin-bottom: 4px;
  line-height: 1.2;
}

/* ===== 口号 ===== */
.slogan {
  font-family: 'Cormorant Garamond', serif;
  font-style: italic;
  font-weight: 400;
  font-size: clamp(1.2rem, 2.5vw, 1.8rem);
  color: #8B7A66;
  margin-bottom: 20px;
}

/* ===== 分割线 ===== */
.divider {
  width: 300px;
  height: 2px;
  background: linear-gradient(90deg, transparent, rgba(181, 145, 125, 0.5), transparent);
  margin: 12px auto;
  border-radius: 2px;
}

/* ===== 副标题 ===== */
.subtitle {
  font-family: 'Cormorant Garamond', serif;
  font-weight: 400;
  font-size: 1.1rem;
  color: #8B7A66;
  letter-spacing: 4px;
  margin-bottom: 8px;
}

/* ===== 描述文字 ===== */
.description {
  font-family: 'Montserrat', sans-serif;
  font-weight: 300;
  font-size: 0.9rem;
  color: #A09080;
  letter-spacing: 0.5px;
  margin-bottom: 40px;
}

/* ===== 中间大按钮 ===== */
.action-buttons {
  display: flex;
  gap: 20px;
  justify-content: center;
  flex-wrap: wrap;
}

.btn-start {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 14px 58px;
  font-size: 1.1rem;
  font-weight: 600;
  border: none;
  border-radius: 20px;
  background: rgba(200, 70, 90, 0.9);
  color: white;
  cursor: pointer;
  transition: all 0.3s ease;
  font-family: 'Playfair Display', serif;
  letter-spacing: 0.5px;
  box-shadow: 0 4px 20px rgba(200, 70, 90, 0.35);
}

.btn-start:hover {
  background: rgba(180, 50, 70, 0.9);
  transform: translateY(-2px);
  box-shadow: 0 8px 30px rgba(200, 70, 90, 0.45);
}

.btn-start .arrow-icon {
  width: 20px;
  height: 20px;
  transition: transform 0.4s ease;
}

.btn-start:hover .arrow-icon {
  transform: translateX(4px);
}

/* ===== 弹窗 ===== */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(180, 160, 145, 0.25);
  backdrop-filter: blur(8px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 300;
}

.glass-modal {
  background: rgba(255, 252, 248, 0.96);
  backdrop-filter: blur(20px);
  border-radius: 28px;
  width: 380px;
  padding: 32px;
  border: 1px solid rgba(200, 180, 160, 0.25);
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.08);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  border-bottom: 1px solid rgba(200, 180, 160, 0.2);
  padding-bottom: 14px;
}

.modal-header h3 {
  color: #2D2B26;
  font-size: 1.2rem;
  font-weight: 600;
  font-family: 'Playfair Display', serif;
}

.close-modal {
  background: rgba(200, 180, 160, 0.2);
  border: none;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  font-size: 1.2rem;
  cursor: pointer;
  color: #8B7A66;
  transition: all 0.3s;
}

.close-modal:hover {
  background: rgba(200, 70, 90, 0.9);
  color: white;
}

.glass-modal input,
.glass-modal select {
  width: 100%;
  padding: 12px 18px;
  margin-bottom: 14px;
  background: rgba(245, 240, 235, 0.6);
  border: 1px solid rgba(200, 180, 160, 0.25);
  border-radius: 50px;
  font-size: 0.9rem;
  color: #2D2B26;
  outline: none;
  transition: all 0.3s;
  font-family: 'Quicksand', sans-serif;
}

.glass-modal input:focus,
.glass-modal select:focus {
  border-color: rgba(200, 70, 90, 0.9);
  background: rgba(245, 240, 235, 0.9);
  box-shadow: 0 0 0 3px rgba(200, 70, 90, 0.1);
}

.modal-btn {
  width: 100%;
  background: rgba(200, 70, 90, 0.9);
  border: none;
  padding: 13px;
  border-radius: 50px;
  font-weight: 600;
  color: white;
  cursor: pointer;
  margin-top: 8px;
  font-size: 1rem;
  font-family: 'Playfair Display', serif;
  transition: all 0.3s;
  box-shadow: 0 4px 16px rgba(200, 70, 90, 0.2);
}

.modal-btn:hover {
  background: rgba(180, 50, 70, 0.9);
  transform: translateY(-2px);
  box-shadow: 0 6px 24px rgba(200, 70, 90, 0.3);
}

.glass-modal p {
  text-align: center;
  margin-top: 16px;
  font-size: 0.85rem;
  color: #8B7A66;
}

.glass-modal a {
  color: rgba(200, 70, 90, 0.9);
  text-decoration: none;
  font-weight: 500;
  transition: color 0.3s;
}

.glass-modal a:hover {
  color: rgba(180, 50, 70, 0.9);
  text-decoration: underline;
}

/* ===== 响应式 ===== */
@media (max-width: 1024px) {
  .navbar {
    padding: 0 30px;
  }
  .nav-menu {
    gap: 20px;
  }
}

@media (max-width: 900px) {
  .navbar {
    padding: 0 20px;
  }
  .nav-menu {
    gap: 14px;
  }
  .nav-item a {
    font-size: 0.85rem;
  }
}

@media (max-width: 768px) {
  .nav-menu {
    display: none;
  }
  .brand-text {
    display: none;
  }
  .nav-login,
  .nav-register {
    padding: 6px 14px;
    font-size: 0.8rem;
  }
  .main-title {
    font-size: 2rem;
  }
  .btn-start {
    padding: 12px 32px;
    font-size: 1rem;
  }
  .glass-modal {
    width: 95%;
    padding: 20px;
  }
}

@media (max-width: 600px) {
  .navbar {
    padding: 0 16px;
    height: 56px;
  }
  .brand-logo {
    height: 32px;
  }
  .nav-login,
  .nav-register {
    padding: 4px 12px;
    font-size: 0.75rem;
  }
  .main-title {
    font-size: 1.6rem;
  }
  .subtitle {
    font-size: 0.85rem;
  }
  .description {
    font-size: 0.7rem;
    margin-bottom: 30px;
  }
  .btn-start {
    padding: 10px 24px;
    font-size: 0.9rem;
  }
  .btn-start .arrow-icon {
    width: 16px;
    height: 16px;
  }
  .action-buttons {
    gap: 12px;
  }
  .dropdown-content {
    width: 170px;
  }
  .dropdown-content::before,
  .dropdown-content::after {
    left: 16px;
  }
}
</style>