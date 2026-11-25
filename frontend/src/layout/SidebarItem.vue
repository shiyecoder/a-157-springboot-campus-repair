<template>
  <template v-if="hasVisibleChild">
    <el-sub-menu :index="menu.path || ('m' + menu.id)">
      <template #title>
        <el-icon v-if="menu.icon"><component :is="menu.icon" /></el-icon>
        <span>{{ menu.menuName }}</span>
      </template>
      <SidebarItem v-for="c in childList" :key="c.id" :menu="c" />
    </el-sub-menu>
  </template>
  <el-menu-item v-else-if="menu.menuType === 'C' && menu.path" :index="menu.path">
    <el-icon v-if="menu.icon"><component :is="menu.icon" /></el-icon>
    <template #title>{{ menu.menuName }}</template>
  </el-menu-item>
</template>

<script setup>
import { computed } from 'vue'
const props = defineProps({ menu: Object })
const childList = computed(() => (props.menu.children || []).filter(c => c.visible !== 0 && c.menuType !== 'F'))
const hasVisibleChild = computed(() => childList.value.length > 0)
</script>
