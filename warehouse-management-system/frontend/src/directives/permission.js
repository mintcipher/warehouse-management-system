import { usePermissionStore } from '@/stores/permission'

export default {
  mounted(el, binding) {
    const { value } = binding
    const permissionStore = usePermissionStore()
    
    if (value && Array.isArray(value)) {
      // 数组形式：v-permission="['material:add', 'material:edit']"
      const hasPermission = permissionStore.hasAnyPermission(value)
      
      if (!hasPermission) {
        el.parentNode && el.parentNode.removeChild(el)
      }
    } else if (value && typeof value === 'string') {
      // 字符串形式：v-permission="'material:add'"
      const hasPermission = permissionStore.hasPermission(value)
      
      if (!hasPermission) {
        el.parentNode && el.parentNode.removeChild(el)
      }
    } else {
      throw new Error('需要权限标识！使用方式：v-permission="[\'material:add\']" 或 v-permission="\'material:add\'"')
    }
  }
}
