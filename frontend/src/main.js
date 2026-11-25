import { createApp } from 'vue'
import { createPinia } from 'pinia'
import piniaPersist from 'pinia-plugin-persistedstate'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import App from './App.vue'
import router from './router'
import './styles/global.scss'
import { formatTime } from './utils/format'

const app = createApp(App)
const pinia = createPinia()
pinia.use(piniaPersist)

// 注册所有 Element Plus 图标
for (const [k, v] of Object.entries(ElementPlusIconsVue)) {
  app.component(k, v)
}

// 全局时间格式化
app.config.globalProperties.$formatTime = formatTime

app.use(pinia).use(router).use(ElementPlus, { locale: zhCn }).mount('#app')
