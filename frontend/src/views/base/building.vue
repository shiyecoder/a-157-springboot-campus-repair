<template>
  <div class="page-card">
    <el-form inline class="search-bar">
      <el-form-item><el-input v-model="q.kw" placeholder="楼宇名称" clearable /></el-form-item>
      <el-form-item><el-button type="primary" @click="load">查询</el-button></el-form-item>
      <el-form-item style="margin-left:auto"><el-button type="primary" @click="add"><el-icon><Plus /></el-icon>新增楼宇</el-button></el-form-item>
    </el-form>
    <el-table :data="rows" border stripe v-loading="loading" style="width:100%">
      <el-table-column prop="name" label="名称" min-width="140" />
      <el-table-column prop="code" label="编号" width="90" />
      <el-table-column prop="area" label="区域" width="90" />
      <el-table-column prop="floors" label="楼层" width="70" align="center" />
      <el-table-column prop="contact" label="负责人" width="110" />
      <el-table-column prop="phone" label="联系电话" width="140" />
      <el-table-column label="操作" width="160">
        <template #default="{row}">
          <el-button link type="primary" @click="edit(row)">编辑</el-button>
          <el-button link type="danger" @click="del(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <Pagination :total="total" v-model:page-num="q.pageNum" v-model:page-size="q.pageSize" @change="load" />

    <el-dialog v-model="show" :title="form.id?'编辑楼宇':'新增楼宇'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="编号"><el-input v-model="form.code" /></el-form-item>
        <el-form-item label="区域"><el-input v-model="form.area" /></el-form-item>
        <el-form-item label="楼层"><el-input-number v-model="form.floors" :min="1" /></el-form-item>
        <el-form-item label="负责人"><el-input v-model="form.contact" /></el-form-item>
        <el-form-item label="电话"><el-input v-model="form.phone" /></el-form-item>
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

const q = ref({ pageNum:1, pageSize:10, kw:'' })
const rows = ref([]); const total = ref(0); const loading = ref(false)
const show = ref(false); const form = ref({})

async function load() {
  loading.value = true
  try { const r = await request.get('/biz/building/page', { params: q.value }); rows.value = r.data.rows; total.value = r.data.total }
  finally { loading.value = false }
}
function add() { form.value = { floors:1 }; show.value=true }
function edit(row) { form.value = { ...row }; show.value=true }
async function save() {
  if (form.value.id) await request.put('/biz/building', form.value)
  else await request.post('/biz/building', form.value)
  ElMessage.success('保存成功'); show.value=false; load()
}
async function del(row) {
  await ElMessageBox.confirm('确认删除?','提示',{type:'warning'})
  await request.delete('/biz/building/'+row.id); ElMessage.success('已删除'); load()
}
onMounted(load)
</script>
