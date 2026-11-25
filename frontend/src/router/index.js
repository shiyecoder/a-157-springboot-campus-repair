import { createRouter, createWebHashHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

// 静态路由
const staticRoutes = [
  { path: '/login', component: () => import('@/views/login/Login.vue'), meta: { hidden: true } },
  { path: '/register', component: () => import('@/views/login/Register.vue'), meta: { hidden: true } },
  { path: '/', redirect: '/dashboard' }
]

// 视图组件映射 (根据后端 component 字段动态加载)
const modules = import.meta.glob('@/views/**/*.vue')

function loadView(component) {
  if (!component) return null
  const path = `/src/views/${component}.vue`
  const m = modules[path]
  if (!m) {
    console.warn('[router] 未找到视图组件:', path)
    return () => import('@/views/error/404.vue')
  }
  return m
}

const router = createRouter({
  history: createWebHashHistory(),
  routes: [
    ...staticRoutes,
    { path: '/:pathMatch(.*)*', component: () => import('@/views/error/404.vue'), meta: { hidden: true } }
  ]
})

let routesLoaded = false

function buildDynamicRoutes(menus) {
  const layout = () => import('@/layout/Index.vue')
  const root = { path: '/', component: layout, children: [] }
  const flat = (arr) => {
    arr.forEach(m => {
      if (m.menuType === 'C' && m.path && m.component) {
        root.children.push({
          path: m.path,
          name: m.path,
          component: loadView(m.component),
          meta: { title: m.menuName, icon: m.icon, perms: m.perms, hidden: m.visible === 0 }
        })
      }
      if (m.children && m.children.length) flat(m.children)
    })
  }
  flat(menus)
  return root
}

router.beforeEach(async (to, from, next) => {
  const us = useUserStore()
  if (to.path === '/login' || to.path === '/register') return next()
  if (!us.token) return next('/login')
  if (!routesLoaded) {
    try {
      if (!us.menus || us.menus.length === 0) await us.fetchInfo()
      const dyn = buildDynamicRoutes(us.menus)
      router.addRoute(dyn)
      routesLoaded = true
      return next({ ...to, replace: true })
    } catch (e) {
      us.clear()
      return next('/login')
    }
  }
  next()
})

// 暴露用于登出后清空
export function resetRoutes() { routesLoaded = false }

export default router
