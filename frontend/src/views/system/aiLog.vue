<template>
  <div class="page-card">
    <el-form inline class="search-bar">
      <el-form-item>
        <el-select v-model="q.apiType" placeholder="接口类型" clearable style="width:160px">
          <el-option label="图像识别" value="image" />
          <el-option label="文本分类" value="text" />
        </el-select>
      </el-form-item>
      <el-form-item><el-button type="primary" @click="load">查询</el-button></el-form-item>
    </el-form>
    <el-table :data="rows" border stripe v-loading="loading" style="width:100%">
      <el-table-column prop="userName" label="调用人" min-width="100" />
      <el-table-column label="接口类型" min-width="100">
        <template #default="{row}">
          <el-tag :type="row.apiType==='image'?'primary':'success'" size="small">
            {{ row.apiType==='image'?'图像识别':'文本分类' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="requestMsg" label="请求内容" min-width="260" show-overflow-tooltip />
      <el-table-column prop="responseMsg" label="识别结果" min-width="260" show-overflow-tooltip />
      <el-table-column label="状态" min-width="80">
        <template #default="{row}">
          <el-tag :type="row.success===1?'success':'danger'">{{ row.success===1?'成功':'失败' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="耗时" min-width="80"><template #default="{row}">{{ row.costMs }}ms</template></el-table-column>
      <el-table-column label="时间" min-width="160"><template #default="{row}">{{ $formatTime(row.createTime) }}</template></el-table-column>
    </el-table>
    <Pagination :total="total" v-model:page-num="q.pageNum" v-model:page-size="q.pageSize" @change="load" />
  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'
import Pagination from '@/components/Pagination.vue'
const q = ref({ pageNum:1, pageSize:10, apiType:null })
const rows = ref([]); const total = ref(0); const loading = ref(false)
async function load() {
  loading.value = true
  try { const r = await request.get('/dashboard/ai-log', { params: q.value }); rows.value = r.data.rows; total.value = r.data.total }
  finally { loading.value = false }
}
onMounted(load)
</script>
