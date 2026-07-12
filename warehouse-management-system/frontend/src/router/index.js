// router/index.js
import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Dashboard from '../views/Dashboard.vue'
import MaterialList from '../views/material/MaterialList.vue'
import MaterialDetail from '../views/material/MaterialDetail.vue'
import SupplierManage from '../views/supplier/SupplierManage.vue'
import PurchaseList from '../views/purchase/PurchaseList.vue'
import StockBoard from '../views/stock/StockBoard.vue'
import IssueManage from '../views/issue/IssueManage.vue'
import UserManage from '../views/user/UserManage.vue'
import RoleManage from '../views/role/RoleManage.vue'
import Profile from '../views/profile/Profile.vue'
import HomePage from '../views/HomePage.vue'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/dashboard',
    component: Dashboard,
    redirect: '/dashboard/home',
    children: [
      {
        path: 'home',
        name: 'HomePage',
        component: HomePage,
        meta: { permission: 'menu:home' }
      },
      {
        path: 'material',
        name: 'MaterialList',
        component: MaterialList,
        meta: { permission: 'menu:material' }
      },
      {
        path: 'material/detail/:id',
        name: 'MaterialDetail',
        component: MaterialDetail,
        meta: { permission: 'menu:material' }
      },
      {
        path: 'supplier',
        name: 'SupplierManage',
        component: SupplierManage,
        meta: { permission: 'menu:supplier' }
      },
      {
        path: 'purchase',
        name: 'PurchaseList',
        component: PurchaseList,
        meta: { permission: 'menu:purchase' }
      },
      {
        path: 'purchase/detail/:id',
        name: 'PurchaseDetail',
        component: () => import('../views/purchase/PurchaseDetail.vue'),
        meta: { permission: 'menu:purchase' }
      },
      {
        path: 'stock',
        name: 'StockBoard',
        component: StockBoard,
        meta: { permission: 'menu:stock' }
      },
      {
        path: 'issue',
        name: 'IssueManage',
        component: IssueManage,
        meta: { permission: 'menu:apply' }
      },
      {
        path: 'user',
        name: 'UserManage',
        component: UserManage,
        meta: { permission: 'menu:user' }
      },
      {
        path: 'role',
        name: 'RoleManage',
        component: RoleManage,
        meta: { permission: 'menu:role' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: Profile,
        meta: { permission: 'menu:profile' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫 - 修复版（不使用 next() 回调）
let permissionStore = null

router.beforeEach(async (to, from) => {
  const token = localStorage.getItem('token')
  
  console.log('[路由守卫]', { path: to.path, hasToken: !!token })
  
  // 未登录访问非登录页，跳转登录
  if (to.path !== '/login' && !token) {
    console.log('[路由守卫] 未登录，跳转登录页')
    return '/login'
  }
  
  // 已登录访问登录页，跳转首页
  if (token && to.path === '/login') {
    console.log('[路由守卫] 已登录，跳转首页')
    return '/dashboard/home'
  }
  
  // 已登录且访问 dashboard
  if (token && to.path.startsWith('/dashboard')) {
    // 延迟导入 permission store（避免循环依赖）
    if (!permissionStore) {
      const { usePermissionStore } = await import('@/stores/permission')
      permissionStore = usePermissionStore()
    }
    
    // 如果还没有加载权限，先加载
    if (permissionStore.permissionCodes.length === 0) {
      console.log('[路由守卫] 加载用户权限...')
      await permissionStore.fetchPermissions()
      console.log('[路由守卫] 权限加载完成:', permissionStore.permissionCodes.value)
    }
    
    // 检查路由是否需要特定权限
    if (to.meta.permission) {
      // 个人中心对所有登录用户开放，无需权限检查
      if (to.meta.permission === 'menu:profile') {
        console.log('[路由守卫] 个人中心页面，所有用户可访问')
        return true
      }
      
      const hasPerm = permissionStore.hasPermission(to.meta.permission)
      console.log('[路由守卫] 权限检查:', { 
        path: to.path, 
        required: to.meta.permission, 
        hasPermission: hasPerm 
      })
      if (!hasPerm) {
        console.warn('[路由守卫] 无权限访问:', to.path, '需要权限:', to.meta.permission)
        return '/dashboard/home'
      }
    }
  }
  
  return true
})

export default router