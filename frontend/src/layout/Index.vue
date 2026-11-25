<template>
  <el-container class="layout">
    <el-aside :width="collapse ? '64px' : '220px'" class="aside">
      <div class="logo">
        <el-icon size="22" color="#fff"><Tools /></el-icon>
        <span v-show="!collapse">智能报修系统</span>
      </div>
      <el-scrollbar>
        <el-menu :default-active="$route.path" :collapse="collapse" router background-color="#1E5AA8"
                 text-color="#dde6f1" active-text-color="#ffffff" unique-opened class="side-menu">
          <SidebarItem v-for="m in visibleMenus" :key="m.id" :menu="m" />
        </el-menu>
      </el-scrollbar>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="left">
          <el-icon size="20" class="collapse-btn" @click="collapse = !collapse">
            <Fold v-if="!collapse" /><Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ $route.meta.title || '页面' }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="right">
          <el-dropdown @command="cmd">
            <span class="user-info">
              <el-avatar :size="32" :src="avatarUrl">{{ initial }}</el-avatar>
              <span class="name">{{ user.realName || user.username }}</span>
              <el-icon><CaretBottom /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile"><el-icon><User /></el-icon>个人中心</el-dropdown-item>
                <el-dropdown-item divided command="logout"><el-icon><SwitchButton /></el-icon>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="main">
        <router-view v-slot="{ Component }">
          <transition name="fade-slide" mode="out-in"><component :is="Component" /></transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessageBox } from 'element-plus'
import SidebarItem from './SidebarItem.vue'
import { resetRoutes } from '@/router'

const us = useUserStore()
const router = useRouter()
const collapse = ref(false)
const user = computed(() => us.user || {})
const avatarUrl = computed(() => user.value.avatar ? '/api' + user.value.avatar : '')
const initial = computed(() => (user.value.realName || user.value.username || '?').charAt(0))
const visibleMenus = computed(() => filterHidden(us.menus || []))

function filterHidden(arr) {
  return arr
    .filter(m => m.visible !== 0)
    .map(m => ({ ...m, children: m.children ? filterHidden(m.children) : [] }))
}

function cmd(c) {
  if (c === 'logout') {
    ElMessageBox.confirm('确认退出登录?', '提示', { type: 'warning' }).then(() => {
      us.clear(); resetRoutes(); router.push('/login')
    }).catch(()=>{})
  } else if (c === 'profile') router.push('/profile')
}
</script>

<style scoped lang="scss">
.layout { height: 100vh; }
.aside { background: #1E5AA8; transition: width .3s; overflow: hidden; }
.logo { height: 60px; display:flex; align-items:center; gap:10px; color:#fff;
  padding:0 20px; font-size:16px; font-weight:600; border-bottom:1px solid rgba(255,255,255,.1);
  white-space: nowrap;
}
.el-menu { border:none; }
/* 菜单整体配色 - 深蓝底白字 */
:deep(.side-menu) {
  background-color: #1E5AA8 !important;
}
:deep(.el-menu-item),
:deep(.el-sub-menu__title) {
  color: #DDE6F1 !important;
  background-color: transparent !important;
  border-left: 3px solid transparent;
  margin: 2px 8px;
  border-radius: 6px;
  height: 46px;
  line-height: 46px;
}
:deep(.el-menu-item .el-icon),
:deep(.el-sub-menu__title .el-icon) { color: #B6CEE9 !important; }

:deep(.el-menu-item:hover),
:deep(.el-sub-menu__title:hover) {
  background: rgba(255,255,255,.1) !important;
  color: #fff !important;
}
:deep(.el-menu-item:hover .el-icon),
:deep(.el-sub-menu__title:hover .el-icon) { color: #fff !important; }

/* 选中态 - 高亮渐变背景 + 白字 + 左侧亮条 */
:deep(.el-menu-item.is-active) {
  background: linear-gradient(90deg, #5BA8FF 0%, #2C7BC9 100%) !important;
  color: #fff !important;
  font-weight: 600;
  border-left-color: #FFD66B;
  box-shadow: 0 4px 14px rgba(91,168,255,.35);
}
:deep(.el-menu-item.is-active .el-icon) { color: #fff !important; }

/* 子菜单展开时的容器背景 */
:deep(.el-sub-menu.is-opened > .el-sub-menu__title) {
  color: #fff !important;
  background: rgba(255,255,255,.06) !important;
}
:deep(.el-sub-menu .el-menu) {
  background-color: #173F77 !important;
  border-radius: 6px;
  margin: 0 8px;
}
:deep(.el-sub-menu .el-menu .el-menu-item) {
  margin: 2px 6px;
  height: 40px;
  line-height: 40px;
  font-size: 13px;
}
.header { background:#fff; display:flex; align-items:center; justify-content:space-between;
  padding:0 20px; border-bottom:1px solid var(--border-light);
}
.left { display:flex; align-items:center; gap:14px; }
.collapse-btn { cursor:pointer; }
.user-info { display:flex; align-items:center; gap:8px; cursor:pointer; }
.user-info .name { font-size:14px; color:#1F2D3D; }
.main { background: var(--bg-page); padding:18px; }

.fade-slide-enter-active, .fade-slide-leave-active { transition: all .25s; }
.fade-slide-enter-from { opacity:0; transform: translateY(10px); }
.fade-slide-leave-to { opacity:0; transform: translateY(-10px); }
</style>
