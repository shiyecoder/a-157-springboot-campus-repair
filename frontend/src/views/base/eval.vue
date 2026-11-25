<template>
  <div class="page-card">
    <el-form inline class="search-bar">
      <el-form-item>
        <el-select v-model="q.score" placeholder="评分" clearable>
          <el-option v-for="i in 5" :key="i" :label="i+'星'" :value="i" />
        </el-select>
      </el-form-item>
      <el-form-item><el-button type="primary" @click="load">查询</el-button></el-form-item>
    </el-form>
    <el-table :data="rows" border stripe v-loading="loading" style="width:100%">
      <el-table-column prop="orderNo" label="工单号" min-width="160" />
      <el-table-column prop="orderTitle" label="工单标题" min-width="160" show-overflow-tooltip />
      <el-table-column prop="userName" label="评价人" min-width="100" />
      <el-table-column prop="workerName" label="维修员" min-width="100" />
      <el-table-column label="评分" min-width="160">
        <template #default="{row}"><el-rate v-model="row.score" disabled /></template>
      </el-table-column>
      <el-table-column prop="tags" label="标签" min-width="160" />
      <el-table-column prop="content" label="内容" min-width="220" show-overflow-tooltip />
      <el-table-column label="时间" min-width="160">
        <template #default="{row}">{{ $formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="可见" min-width="120" fixed="right">
        <template #default="{row}">
          <el-switch :model-value="row.visible===1" @change="v => toggle(row, v?1:0)" />
        </template>
      </el-table-column>
    </el-table>
    <Pagination :total="total" v-model:page-num="q.pageNum" v-model:page-size="q.pageSize" @change="load" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import Pagination from '@/components/Pagination.vue'

const q = ref({ pageNum:1, pageSize:10, score:null })
const rows = ref([]); const total = ref(0); const loading = ref(false)
async function load() {
  loading.value = true
  try { const r = await request.get('/eval/page', { params: q.value }); rows.value = r.data.rows; total.value = r.data.total }
  finally { loading.value = false }
}
async function toggle(row, v) {
  await request.put(`/eval/visible/${row.id}/${v}`); ElMessage.success('已更新'); load()
}
onMounted(load)
</script>
