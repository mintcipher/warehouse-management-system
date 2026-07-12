import { createApp } from 'vue'
import './style.css'
import App from './App.vue'

// 路由导入（现在路径完全正确）
import router from './router'

// Element Plus 正确导入
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'

// Pinia状态管理
import { createPinia } from 'pinia'

// 权限指令
import permission from './directives/permission'

// 创建实例 + 全局注册插件
const app = createApp(App)
const pinia = createPinia()

// 全局注册 Element Plus 图标组件
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.use(pinia)
app.use(router)
app.use(ElementPlus)
app.directive('permission', permission)

app.mount('#app')