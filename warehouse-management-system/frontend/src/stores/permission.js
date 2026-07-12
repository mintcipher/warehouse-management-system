import { defineStore } from 'pinia'
import request from '@/utils/request'
import { ref } from 'vue'

export const usePermissionStore = defineStore('permission', () => {
  const permissions = ref([])
  const permissionCodes = ref([])
  const menus = ref([])
  
  // 获取用户权限
  const fetchPermissions = async () => {
    try {
      console.log('[权限管理] 开始获取权限...')
      const [permRes, codeRes, menuRes] = await Promise.all([
        request.get('/api/permission/my-permissions'),
        request.get('/api/permission/my-codes'),
        request.get('/api/permission/my-menus')
      ])
      
      permissions.value = permRes.data || []
      permissionCodes.value = codeRes.data || []
      menus.value = menuRes.data || []
      
      // 存储到localStorage
      localStorage.setItem('permissionCodes', JSON.stringify(permissionCodes.value))
      localStorage.setItem('menus', JSON.stringify(menus.value))
      
      console.log('[权限管理] 权限加载成功', {
        codes: permissionCodes.value,
        menus: menus.value.map(m => m.name)
      })
    } catch (error) {
      console.error('[权限管理] 获取权限失败', error)
      // 从localStorage恢复
      const cachedCodes = localStorage.getItem('permissionCodes')
      const cachedMenus = localStorage.getItem('menus')
      if (cachedCodes) {
        permissionCodes.value = JSON.parse(cachedCodes)
      }
      if (cachedMenus) {
        menus.value = JSON.parse(cachedMenus)
      }
      console.log('[权限管理] 从缓存恢复权限', permissionCodes.value)
    }
  }
  
  // 检查是否有权限
  const hasPermission = (code) => {
    return permissionCodes.value.includes(code)
  }
  
  // 检查是否有任一权限
  const hasAnyPermission = (codes) => {
    if (!codes || codes.length === 0) return true
    return codes.some(code => permissionCodes.value.includes(code))
  }
  
  // 检查是否有所有权限
  const hasAllPermissions = (codes) => {
    if (!codes || codes.length === 0) return true
    return codes.every(code => permissionCodes.value.includes(code))
  }
  
  // 清除权限
  const clearPermissions = () => {
    permissions.value = []
    permissionCodes.value = []
    menus.value = []
    localStorage.removeItem('permissionCodes')
    localStorage.removeItem('menus')
  }
  
  return {
    permissions,
    permissionCodes,
    menus,
    fetchPermissions,
    hasPermission,
    hasAnyPermission,
    hasAllPermissions,
    clearPermissions
  }
})
