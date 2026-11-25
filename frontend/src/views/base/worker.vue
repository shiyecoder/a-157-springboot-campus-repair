<template>
  <div class="page-card">
    <el-form inline class="search-bar">
      <el-form-item><el-input v-model="q.name" placeholder="姓名" clearable /></el-form-item>
      <el-form-item><el-input v-model="q.area" placeholder="负责区域" clearable /></el-form-item>
      <el-form-item><el-button type="primary" @click="load">查询</el-button></el-form-item>
      <el-form-item style="margin-left:auto"><el-button type="primary" @click="add"><el-icon><Plus /></el-icon>新增维修员</el-button></el-form-item>
    </el-form>
    <el-table :data="rows" border stripe v-loading="loading" style="width:100%">
      <el-table-column label="头像" min-width="80">
        <template #default="{row}"><el-avatar :size="36" :src="row.avatar?('/api'+row.avatar):''">{{ (row.realName||row.username||'?').charAt(0) }}</el-avatar></template>
      </el-table-column>
      <el-table-column prop="realName" label="姓名" min-width="100" />
      <el-table-column prop="username" label="账号" min-width="120" />
      <el-table-column prop="phone" label="电话" min-width="120" />
      <el-table-column prop="skills" label="技能" min-width="160" show-overflow-tooltip />
      <el-table-column prop="area" label="负责区域" min-width="140" />
      <el-table-column prop="rating" label="评分" min-width="80" />
      <el-table-column label="负载" min-width="100">
        <template #default="{row}">{{ row.curLoad }}/{{ row.maxLoad }}</template>
      </el-table-column>
      <el-table-column prop="finishCount" label="完成数" min-width="80" />
      <el-table-column label="状态" min-width="80">
        <template #default="{row}"><el-tag :type="row.status===1?'success':'info'">{{ row.status===1?'在岗':'休息' }}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" min-width="140" fixed="right">
        <template #default="{row}">
          <el-button link type="primary" @click="edit(row)">编辑</el-button>
          <el-button link type="danger" @click="del(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <Pagination :total="total" v-model:page-num="q.pageNum" v-model:page-size="q.pageSize" @change="load" />

    <el-dialog v-model="show" :title="form.id?'编辑':'新增'" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="头像"><FileUpload v-model="form.avatar" :limit="1" :multiple="false" /></el-form-item>
        <el-form-item label="关联用户ID"><el-input-number v-model="form.userId" :min="1" /></el-form-item>
        <el-form-item label="技能"><el-input v-model="form.skills" placeholder="多个用逗号分隔" /></el-form-item>
        <el-form-item label="负责区域"><el-input v-model="form.area" /></el-form-item>
        <el-form-item label="最大负载"><el-input-number v-model="form.maxLoad" :min="1" /></el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status"><el-radio :label="1">在岗</el-radio><el-radio :label="0">休息</el-radio></el-radio-group>
        </el-form-item>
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
import FileUpload from '@/components/FileUpload.vue'

const q = ref({ pageNum:1, pageSize:10, name:'', area:'' })
const rows = ref([]); const total = ref(0); const loading = ref(false)
const show = ref(false); const form = ref({})
async function load() {
  loading.value = true
  try { const r = await request.get('/biz/worker/page', { params: q.value }); rows.value = r.data.rows; total.value = r.data.total }
  finally { loading.value = false }
}
function add() { form.value = { maxLoad:5, status:1 }; show.value=true }
function edit(row) { form.value = { ...row }; show.value=true }
async function save() {
  if (form.value.id) await request.put('/biz/worker', form.value)
  else await request.post('/biz/worker', form.value)
  ElMessage.success('保存成功'); show.value=false; load()
}
async function del(row) {
  await ElMessageBox.confirm('确认删除?','提示',{type:'warning'})
  await request.delete('/biz/worker/'+row.id); ElMessage.success('已删除'); load()
}
onMounted(load)
</script>
