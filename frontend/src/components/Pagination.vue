<template>
  <div class="pagination-wrap">
    <el-pagination
      background
      layout="total, sizes, prev, pager, next, jumper"
      :total="total"
      v-model:current-page="curPage"
      v-model:page-size="curSize"
      :page-sizes="[10,20,30,50]"
      @size-change="emit('change')"
      @current-change="emit('change')"
    />
  </div>
</template>

<script setup>
import { computed } from 'vue'
const props = defineProps({
  total: Number,
  pageNum: Number,
  pageSize: Number
})
const emit = defineEmits(['update:pageNum','update:pageSize','change'])
const curPage = computed({ get: () => props.pageNum, set: v => emit('update:pageNum', v) })
const curSize = computed({ get: () => props.pageSize, set: v => emit('update:pageSize', v) })
</script>
