<template>
  <div class="dashboard">
    <!-- 顶部导航栏 -->
    <header class="navbar">
      <!-- 左侧：Logo -->
      <div class="nav-left" @click="goTo('/dashboard/home')">
        <img src="@/assets/logo.png" alt="Logo" class="brand-logo">
        <span class="brand-text">WMS</span>
      </div>

      <!-- 中间：导航菜单 -->
      <ul class="nav-center">
        <li 
          v-for="menu in visibleMenus" 
          :key="menu.code"
          class="nav-item" 
          :class="{ active: isActive(menu.path) }" 
          @click="goTo(menu.path)"
        >
          <i :class="menu.icon"></i>
          <span>{{ menu.name }}</span>
        </li>
      </ul>

      <!-- 右侧：三横线下拉菜单 -->
      <div class="nav-right" @click.stop="toggleDropdown" ref="dropdownRef">
        <i class="fas fa-bars"></i>
        <!-- 下拉菜单 -->
        <div class="dropdown-menu" v-show="dropdownOpen">
          <div class="dropdown-item" @click.stop="goTo('/dashboard/profile')">
            <i class="fas fa-user-circle"></i>
            <span>个人中心</span>
          </div>
          <div class="dropdown-divider"></div>
          <div class="dropdown-item logout-item" @click.stop="handleLogout">
            <i class="fas fa-sign-out-alt"></i>
            <span>退出</span>
          </div>
        </div>
      </div>
    </header>

    <main class="content">
      <router-view v-slot="{ Component }">
        <component 
          :is="Component" 
          ref="stockBoardRef"
          v-if="route.path === '/dashboard/stock'"
        />
        <component 
          :is="Component" 
          v-else
        />
      </router-view>
    </main>
  </div>
</template>

<script setup>
import { useRouter, useRoute } from 'vue-router'
import { computed, ref, watch, onMounted, onUnmounted } from 'vue'
import { usePermissionStore } from '@/stores/permission'

const router = useRouter()
const route = useRoute()
const permissionStore = usePermissionStore()

const stockBoardRef = ref(null)
const dropdownOpen = ref(false)
const dropdownRef = ref(null)

// 根据权限过滤可见菜单
const visibleMenus = computed(() => {
  const allMenus = [
    { name: '首页', code: 'menu:home', path: '/dashboard/home', icon: 'fas fa-home' },
    { name: '物料管理', code: 'menu:material', path: '/dashboard/material', icon: 'fas fa-box' },
    { name: '供应商管理', code: 'menu:supplier', path: '/dashboard/supplier', icon: 'fas fa-truck' },
    { name: '采购管理', code: 'menu:purchase', path: '/dashboard/purchase', icon: 'fas fa-file-invoice' },
    { name: '库存看板', code: 'menu:stock', path: '/dashboard/stock', icon: 'fas fa-chart-line' },
    { name: '物料出入库申请', code: 'menu:apply', path: '/dashboard/issue', icon: 'fas fa-hand-peace' },
    { name: '用户管理', code: 'menu:user', path: '/dashboard/user', icon: 'fas fa-users' },
    { name: '角色管理', code: 'menu:role', path: '/dashboard/role', icon: 'fas fa-key' }
  ]
  
  return allMenus.filter(menu => {
    return permissionStore.hasPermission(menu.code)
  })
})

const isActive = (path) => {
  const prefixMatchPaths = [
    '/dashboard/home',
    '/dashboard/material', 
    '/dashboard/purchase'
  ]
  
  if (prefixMatchPaths.includes(path)) {
    return route.path.startsWith(path)
  }
  
  return route.path === path
}

const goTo = (path) => {
  router.push(path)
  dropdownOpen.value = false
}

const toggleDropdown = () => {
  dropdownOpen.value = !dropdownOpen.value
}

// 点击外部关闭下拉菜单
const handleClickOutside = (event) => {
  if (dropdownRef.value && !dropdownRef.value.contains(event.target)) {
    dropdownOpen.value = false
  }
}

const handleLogout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('role')
  localStorage.removeItem('username')
  localStorage.removeItem('permissionCodes')
  localStorage.removeItem('menus')
  permissionStore.clearPermissions()
  router.push('/login')
}

watch(() => route.path, (newPath) => {
  if (newPath === '/dashboard/stock' && stockBoardRef.value) {
    stockBoardRef.value.refreshMaterialMap()
    stockBoardRef.value.fetchStockList()
  }
})

onMounted(() => {
  window.addEventListener('stockUpdated', () => {
    if (route.path === '/dashboard/stock' && stockBoardRef.value) {
      stockBoardRef.value.refreshMaterialMap()
      stockBoardRef.value.fetchStockList()
    }
  })
  document.addEventListener('click', handleClickOutside)
})

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside)
})
</script>

<style scoped>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html {
  overflow-y: scroll;
}

.dashboard {
  min-height: 100vh;
  background: rgb(255, 240, 235);
  font-family: 'Inter', 'Space Grotesk', system-ui, -apple-system, sans-serif;
}

/* ===== 导航栏 ===== */
.navbar {
  position: sticky;
  top: 0;
  z-index: 100;
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 70px;
  padding: 0 60px;
  background: rgba(255, 252, 248, 0.7);
  backdrop-filter: blur(12px);
  border-bottom: 2px solid #E8839A;
  box-shadow: 0 2px 20px rgba(0, 0, 0, 0.04);
  flex-shrink: 0;
}

/* ---- 左侧：Logo ---- */
.nav-left {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  flex-shrink: 0;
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
  white-space: nowrap;
}

/* ---- 中间：导航菜单 ---- */
.nav-center {
  display: flex;
  align-items: center;
  gap: 8px;
  list-style: none;
  margin: 0;
  padding: 0;
}

.nav-item {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 8px 18px;
  font-size: 0.95rem;
  font-weight: 500;
  color: #5B442A;
  cursor: pointer;
  transition: all 0.3s ease;
  background: rgba(255, 252, 248, 0.5);
  font-family: 'Quicksand', sans-serif;
  border: 1px solid rgba(212, 90, 122, 0.25);
  border-radius: 12px;
  box-shadow: 
    0 4px 8px rgba(180, 160, 140, 0.2),
    0 -2px 4px rgba(255, 255, 255, 0.7),
    inset 0 1px 2px rgba(255, 255, 255, 0.3);
  position: relative;
}

.nav-item i {
  font-size: 0.85rem;
  color: #8B7A66;
  transition: color 0.2s ease;
}

.nav-item:hover {
  color: #D45A7A;
  box-shadow: 
    inset 0 3px 15px rgba(200, 180, 160, 0.3),
    inset 0 -1px 3px rgba(255, 255, 255, 0.6),
    0 1px 2px rgba(200, 180, 160, 0.05);
  transform: translateY(1px);
}

.nav-item:hover i {
  color: #D45A7A;
}

.nav-item.active {
  color: #D45A7A;
  background: rgba(212, 90, 122, 0.08);
  box-shadow: 
    inset 0 4px 8px rgba(200, 180, 160, 0.35),
    inset 0 -1px 3px rgba(255, 255, 255, 0.4),
    0 1px 2px rgba(200, 180, 160, 0.05);
  transform: translateY(2px);
}

.nav-item.active i {
  color: #D45A7A;
}

.nav-item::after {
  display: none;
}

/* ---- 右侧：三横线下拉 ---- */
.nav-right {
  position: relative;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  flex-shrink: 0;
  padding: 8px 18px;
  border-radius: 12px;
  font-size: 0.9rem;
  font-weight: 500;
  color: #5B442A;
  cursor: pointer;
  transition: all 0.3s ease;
  background: rgba(255, 252, 248, 0.5);
  border: 1px solid rgba(212, 90, 122, 0.25);
  font-family: 'Quicksand', sans-serif;
  box-shadow: 
    0 4px 8px rgba(180, 160, 140, 0.2),
    0 -2px 4px rgba(255, 255, 255, 0.7),
    inset 0 1px 2px rgba(255, 255, 255, 0.3);
}

.nav-right:hover {
  background: rgba(212, 90, 122, 0.08);
  border-color: #D45A7A;
  box-shadow: 
    inset 0 3px 15px rgba(200, 180, 160, 0.3),
    inset 0 -1px 3px rgba(255, 255, 255, 0.6),
    0 1px 2px rgba(200, 180, 160, 0.05);
  transform: translateY(1px);
}

.nav-right i {
  font-size: 1.1rem;
  color: #5B442A;
}

.nav-right:hover i {
  color: #D45A7A;
}

/* ---- 下拉菜单 ---- */
.dropdown-menu {
  position: absolute;
  top: calc(100% + 10px);
  right: 0;
  min-width: 160px;
  background: rgba(255, 252, 248, 0.95);
  backdrop-filter: blur(16px);
  border-radius: 16px;
  border: 1px solid rgba(200, 180, 160, 0.2);
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.1);
  padding: 8px 0;
  z-index: 200;
  animation: dropdownFade 0.2s ease;
}

@keyframes dropdownFade {
  from {
    opacity: 0;
    transform: translateY(-8px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.dropdown-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 18px;
  font-size: 0.9rem;
  color: #5B442A;
  cursor: pointer;
  transition: all 0.2s ease;
  font-family: 'Quicksand', sans-serif;
}

.dropdown-item i {
  font-size: 1rem;
  color: #8B7A66;
  width: 20px;
  text-align: center;
}

.dropdown-item:hover {
  background: rgba(212, 90, 122, 0.08);
  color: #D45A7A;
}

.dropdown-item:hover i {
  color: #D45A7A;
}

.dropdown-divider {
  height: 1px;
  margin: 4px 12px;
  background: rgba(200, 180, 160, 0.2);
}

.logout-item {
  color: #D45A7A;
}

.logout-item i {
  color: #D45A7A;
}

.logout-item:hover {
  background: rgba(212, 90, 122, 0.12);
}

/* ===== 内容区域 ===== */
.content {
  padding: 24px 32px;
  min-height: calc(100vh - 70px);
  overflow-y: auto;
  scrollbar-gutter: stable;
}

/* ===== 响应式 ===== */
@media (max-width: 1024px) {
  .navbar {
    padding: 0 30px;
  }
  .nav-center {
    gap: 4px;
  }
  .nav-item {
    font-size: 0.85rem;
    padding: 6px 14px;
  }
}

@media (max-width: 900px) {
  .navbar {
    padding: 0 20px;
  }
  .nav-center {
    gap: 4px;
  }
  .nav-item {
    font-size: 0.8rem;
    padding: 6px 12px;
  }
}

@media (max-width: 768px) {
  .navbar {
    flex-wrap: wrap;
    height: auto;
    padding: 10px 16px;
    gap: 8px;
  }
  .nav-left {
    margin-left: 0;
  }
  .brand-logo {
    height: 40px;
  }
  .brand-text {
    display: none;
  }
  .nav-center {
    order: 3;
    flex: 1 1 100%;
    flex-wrap: wrap;
    justify-content: center;
    gap: 4px;
  }
  .nav-item {
    font-size: 0.75rem;
    padding: 4px 10px;
  }
  .nav-right {
    padding: 6px 14px;
    font-size: 0.8rem;
  }
  .content {
    padding: 16px;
    min-height: calc(100vh - 120px);
  }
}

@media (max-width: 600px) {
  .navbar {
    padding: 8px 12px;
  }
  .brand-logo {
    height: 32px;
  }
  .nav-item {
    font-size: 0.7rem;
    padding: 4px 8px;
  }
  .nav-item i {
    font-size: 0.7rem;
  }
  .nav-right {
    padding: 4px 12px;
    font-size: 0.75rem;
  }
  .nav-right i {
    font-size: 0.9rem;
  }
  .dropdown-menu {
    min-width: 140px;
    right: -10px;
  }
  .content {
    padding: 12px;
  }
}
</style>