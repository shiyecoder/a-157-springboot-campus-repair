<template>
  <div class="page-card">
    <el-table :data="rows" border stripe v-loading="loading" style="width:100%">
      <el-table-column prop="orderNo" label="工单号" min-width="160" />
      <el-table-column prop="title" label="标题" min-width="160" />
      <el-table-column label="位置" min-width="140">
        <template #default="{row}">{{ row.buildingName }} {{ row.room }}</template>
      </el-table-column>
      <el-table-column prop="userName" label="报修人" min-width="100" />
      <el-table-column label="状态" min-width="100">
        <template #default="{row}"><el-tag :type="['warning','primary','primary','success','success','info'][row.status]">{{ statusList[row.status] }}</el-tag></template>
      </el-table-column>
      <el-table-column label="完成时间" min-width="160">
        <template #default="{row}">{{ $formatTime(row.finishTime) }}</template>
      </el-table-column>
    </el-table>
    <Pagination :total="total" v-model:page-num="q.pageNum" v-model:page-size="q.pageSize" @change="load" />
  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'
import Pagination from '@/components/Pagination.vue'
const statusList = ['待派单','已派单','维修中','已完成','已评价','已取消']
const q = ref({ pageNum:1, pageSize:10, status:3, scope:'worker' })
const rows = ref([]); const total = ref(0); const loading = ref(false)
async function load() {
  loading.value = true
  try { const r = await request.get('/repair/page', { params: q.value }); rows.value = r.data.rows; total.value = r.data.total }
  finally { loading.value = false }
}
onMounted(load)
</script>
