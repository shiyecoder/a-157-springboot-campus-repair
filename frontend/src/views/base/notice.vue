<template>
  <div class="page-card">
    <el-form inline class="search-bar">
      <el-form-item><el-input v-model="q.title" placeholder="标题" clearable /></el-form-item>
      <el-form-item><el-button type="primary" @click="load">查询</el-button></el-form-item>
      <el-form-item style="margin-left:auto"><el-button type="primary" @click="add"><el-icon><Plus /></el-icon>发布公告</el-button></el-form-item>
    </el-form>
    <el-table :data="rows" border stripe v-loading="loading" style="width:100%">
      <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
      <el-table-column label="类型" width="80" align="center">
        <template #default="{row}">
          <el-tag size="small" :type="['','primary','warning','danger'][row.type]">{{ ['','通知','公告','警示'][row.type] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="publisher" label="发布人" width="100" />
      <el-table-column label="状态" width="90" align="center">
        <template #default="{row}"><el-tag size="small" :type="row.status===1?'success':'info'">{{ row.status===1?'已发布':'草稿' }}</el-tag></template>
      </el-table-column>
      <el-table-column label="发布时间" width="160">
        <template #default="{row}">{{ $formatTime(row.publishTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="140">
        <template #default="{row}">
          <el-button link type="primary" @click="edit(row)">编辑</el-button>
          <el-button link type="danger" @click="del(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <Pagination :total="total" v-model:page-num="q.pageNum" v-model:page-size="q.pageSize" @change="load" />

    <el-dialog v-model="show" :title="form.id?'编辑':'发布公告'" width="700px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="类型">
          <el-select v-model="form.type" style="width:200px">
            <el-option :value="1" label="通知" /><el-option :value="2" label="公告" /><el-option :value="3" label="警示" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status"><el-radio :label="1">发布</el-radio><el-radio :label="0">草稿</el-radio></el-radio-group>
        </el-form-item>
        <el-form-item label="内容"><el-input v-model="form.content" type="textarea" :rows="6" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="show=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import Pagination from '@/components/Pagination.vue'

const q = ref({ pageNum:1, pageSize:10, title:'' })
const rows = ref([]); const total = ref(0); const loading = ref(false)
const show = ref(false); const form = ref({})

async function load() {
  loading.value = true
  try { const r = await request.get('/biz/notice/page', { params: q.value }); rows.value = r.data.rows; total.value = r.data.total }
  finally { loading.value = false }
}
function add() { form.value = { type:1, status:1 }; show.value=true }
function edit(row) { form.value = { ...row }; show.value=true }
async function save() {
  if (form.value.id) await request.put('/biz/notice', form.value)
  else await request.post('/biz/notice', form.value)
  ElMessage.success('保存成功'); show.value=false; load()
}
async function del(row) {
  await ElMessageBox.confirm('确认删除?','提示',{type:'warning'})
  await request.delete('/biz/notice/'+row.id); ElMessage.success('已删除'); load()
}
onMounted(load)
</script>
