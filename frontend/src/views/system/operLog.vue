<template>
  <div class="page-card">
    <el-form inline class="search-bar">
      <el-form-item><el-input v-model="q.username" placeholder="账号" clearable /></el-form-item>
      <el-form-item><el-input v-model="q.module" placeholder="模块" clearable /></el-form-item>
      <el-form-item><el-button type="primary" @click="load">查询</el-button></el-form-item>
    </el-form>
    <el-table :data="rows" border stripe v-loading="loading" style="width:100%">
      <el-table-column prop="username" label="账号" min-width="120" />
      <el-table-column prop="module" label="模块" min-width="120" />
      <el-table-column prop="action" label="操作" min-width="120" />
      <el-table-column prop="method" label="方法" min-width="80" />
      <el-table-column prop="url" label="URL" min-width="240" show-overflow-tooltip />
      <el-table-column prop="ip" label="IP" min-width="140" />
      <el-table-column label="状态" min-width="80"><template #default="{row}"><el-tag :type="row.status===1?'success':'danger'">{{ row.status===1?'成功':'失败' }}</el-tag></template></el-table-column>
      <el-table-column label="耗时" min-width="80"><template #default="{row}">{{ row.costMs }}ms</template></el-table-column>
      <el-table-column label="时间" min-width="160"><template #default="{row}">{{ $formatTime(row.operTime) }}</template></el-table-column>
    </el-table>
    <Pagination :total="total" v-model:page-num="q.pageNum" v-model:page-size="q.pageSize" @change="load" />
  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'
import Pagination from '@/components/Pagination.vue'
const q = ref({ pageNum:1, pageSize:10, username:'', module:'' })
const rows = ref([]); const total = ref(0); const loading = ref(false)
async function load() {
  loading.value = true
  try { const r = await request.get('/sys/log/oper', { params: q.value }); rows.value = r.data.rows; total.value = r.data.total }
  finally { loading.value = false }
}
onMounted(load)
</script>
