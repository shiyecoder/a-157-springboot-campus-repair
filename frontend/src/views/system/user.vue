<template>
  <div class="page-card">
    <el-form inline class="search-bar">
      <el-form-item><el-input v-model="q.username" placeholder="账号" clearable /></el-form-item>
      <el-form-item><el-input v-model="q.realName" placeholder="姓名" clearable /></el-form-item>
      <el-form-item>
        <el-select v-model="q.roleCode" placeholder="角色" clearable>
          <el-option v-for="r in roles" :key="r.id" :label="r.roleName" :value="r.roleCode" />
        </el-select>
      </el-form-item>
      <el-form-item><el-button type="primary" @click="load">查询</el-button></el-form-item>
      <el-form-item style="margin-left:auto"><el-button type="primary" @click="add"><el-icon><Plus /></el-icon>新增用户</el-button></el-form-item>
    </el-form>
    <el-table :data="rows" border stripe v-loading="loading" style="width:100%">
      <el-table-column label="头像" width="64">
        <template #default="{row}"><el-avatar :size="32" :src="row.avatar?('/api'+row.avatar):''">{{ (row.realName||row.username||'?').charAt(0) }}</el-avatar></template>
      </el-table-column>
      <el-table-column prop="username" label="账号" min-width="110" />
      <el-table-column prop="realName" label="姓名" min-width="90" />
      <el-table-column prop="roleName" label="角色" width="90" />
      <el-table-column prop="phone" label="电话" width="120" />
      <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
      <el-table-column prop="className" label="班级/部门" min-width="110" />
      <el-table-column label="状态" width="90" align="center">
        <template #default="{row}"><el-switch :model-value="row.status===1" @change="v=>changeStatus(row, v?1:0)" /></template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{row}">
          <el-button link type="primary" @click="edit(row)">编辑</el-button>
          <el-button link type="warning" @click="reset(row)">重置密码</el-button>
          <el-button link type="danger" @click="del(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <Pagination :total="total" v-model:page-num="q.pageNum" v-model:page-size="q.pageSize" @change="load" />

    <el-dialog v-model="show" :title="form.id?'编辑用户':'新增用户'" width="640px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="账号"><el-input v-model="form.username" :disabled="!!form.id" /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="form.realName" /></el-form-item>
        <el-form-item label="密码" v-if="!form.id"><el-input v-model="form.password" type="password" show-password placeholder="默认 123456" /></el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.roleId" placeholder="选择角色">
            <el-option v-for="r in roles" :key="r.id" :label="r.roleName" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender"><el-radio :label="1">男</el-radio><el-radio :label="2">女</el-radio></el-radio-group>
        </el-form-item>
        <el-form-item label="电话"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
        <el-form-item label="班级/部门"><el-input v-model="form.className" /></el-form-item>
        <el-form-item label="宿舍/办公室"><el-input v-model="form.dorm" /></el-form-item>
        <el-form-item label="头像"><FileUpload v-model="form.avatar" :limit="1" :multiple="false" /></el-form-item>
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

const q = ref({ pageNum:1, pageSize:10, username:'', realName:'', roleCode:null })
const rows = ref([]); const total = ref(0); const loading = ref(false)
const roles = ref([])
const show = ref(false); const form = ref({})

async function load() {
  loading.value = true
  try { const r = await request.get('/sys/user/page', { params: q.value }); rows.value = r.data.rows; total.value = r.data.total }
  finally { loading.value = false }
}
function add() { form.value = { gender:1, password:'123456', roleId:3 }; show.value=true }
async function edit(row) {
  const r = await request.get('/sys/user/'+row.id)
  form.value = { ...r.data.user, roleId: r.data.roles?.[0]?.id }
  show.value=true
}
async function save() {
  if (form.value.id) await request.put('/sys/user', form.value)
  else await request.post('/sys/user', form.value)
  ElMessage.success('保存成功'); show.value=false; load()
}
async function del(row) {
  await ElMessageBox.confirm('确认删除?','提示',{type:'warning'})
  await request.delete('/sys/user/'+row.id); ElMessage.success('已删除'); load()
}
async function changeStatus(row, s) { await request.put(`/sys/user/status/${row.id}/${s}`); load() }
async function reset(row) {
  await ElMessageBox.confirm('确认重置密码为 123456?','提示',{type:'warning'})
  await request.put('/sys/user/reset/'+row.id); ElMessage.success('已重置')
}
onMounted(async () => {
  load()
  const r = await request.get('/sys/role/list'); roles.value = r.data
})
</script>
