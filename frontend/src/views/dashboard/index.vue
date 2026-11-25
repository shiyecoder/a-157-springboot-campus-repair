<template>
  <component :is="dashComp" />
</template>

<script setup>
import { computed, defineAsyncComponent } from 'vue'
import { useUserStore } from '@/stores/user'

const us = useUserStore()
const role = computed(() => us.user?.roleCode || 'student')

const AdminDash = defineAsyncComponent(() => import('./AdminDash.vue'))
const WorkerDash = defineAsyncComponent(() => import('./WorkerDash.vue'))
const StudentDash = defineAsyncComponent(() => import('./StudentDash.vue'))
const TeacherDash = defineAsyncComponent(() => import('./TeacherDash.vue'))

const dashComp = computed(() => {
  switch (role.value) {
    case 'admin':   return AdminDash
    case 'worker':  return WorkerDash
    case 'teacher': return TeacherDash
    default:        return StudentDash
  }
})
</script>
