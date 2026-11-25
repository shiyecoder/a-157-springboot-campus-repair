<template>
  <div class="page-card">
    <el-form inline class="search-bar">
      <el-form-item><el-input v-model="q.roleName" placeholder="角色名称" clearable /></el-form-item>
      <el-form-item><el-button type="primary" @click="load">查询</el-button></el-form-item>
      <el-form-item style="margin-left:auto"><el-button type="primary" @click="add"><el-icon><Plus /></el-icon>新增角色</el-button></el-form-item>
    </el-form>
    <el-table :data="rows" border stripe v-loading="loading" style="width:100%">
      <el-table-column prop="roleName" label="角色名称" min-width="160" />
      <el-table-column prop="roleCode" label="角色编码" min-width="120" />
      <el-table-column prop="sort" label="排序" min-width="80" />
      <el-table-column prop="remark" label="备注" min-width="200" show-overflow-tooltip />
      <el-table-column label="操作" min-width="220" fixed="right">
        <template #default="{row}">
          <el-button link type="primary" @click="assignDlg(row)">分配菜单</el-button>
          <el-button link type="primary" @click="edit(row)">编辑</el-button>
          <el-button link type="danger" :disabled="row.id===1" @click="del(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <Pagination :total="total" v-model:page-num="q.pageNum" v-model:page-size="q.pageSize" @change="load" />

    <el-dialog v-model="show" :title="form.id?'编辑角色':'新增角色'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称"><el-input v-model="form.roleName" /></el-form-item>
        <el-form-item label="编码"><el-input v-model="form.roleCode" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="show=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>

    <el-dialog v-model="menuShow" title="分配菜单" width="500px">
      <el-tree ref="treeRef" :data="menuTree" show-checkbox node-key="id" :props="{label:'menuName',children:'children'}" default-expand-all />
      <template #footer><el-button @click="menuShow=false">取消</el-button><el-button type="primary" @click="saveMenus">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import Pagination from '@/components/Pagination.vue'

const q = ref({ pageNum:1, pageSize:10, roleName:'' })
const rows = ref([]); const total = ref(0); const loading = ref(false)
const show = ref(false); const form = ref({})
const menuShow = ref(false); const menuTree = ref([]); const treeRef = ref(); const curRoleId = ref(null)

async function load() {
  loading.value = true
  try { const r = await request.get('/sys/role/page', { params: q.value }); rows.value = r.data.rows; total.value = r.data.total }
  finally { loading.value = false }
}
function add() { form.value = { sort:0 }; show.value=true }
function edit(row) { form.value = { ...row }; show.value=true }
async function save() {
  if (form.value.id) await request.put('/sys/role', form.value)
  else await request.post('/sys/role', form.value)
  ElMessage.success('保存成功'); show.value=false; load()
}
async function del(row) {
  await ElMessageBox.confirm('确认删除?','提示',{type:'warning'})
  await request.delete('/sys/role/'+row.id); ElMessage.success('已删除'); load()
}
async function assignDlg(row) {
  curRoleId.value = row.id
  const t = await request.get('/sys/menu/tree'); menuTree.value = t.data
  const m = await request.get('/sys/role/menu/'+row.id)
  menuShow.value = true
  await nextTick()
  // 仅 leaf node setChecked
  const leafIds = []
  function walk(arr) { arr.forEach(n => { if (!n.children?.length) leafIds.push(n.id); else walk(n.children) }) }
  walk(menuTree.value)
  treeRef.value.setCheckedKeys(m.data.filter(id => leafIds.includes(id)))
}
async function saveMenus() {
  const ids = [...treeRef.value.getCheckedKeys(), ...treeRef.value.getHalfCheckedKeys()]
  await request.put('/sys/role/menu', { roleId: curRoleId.value, menuIds: ids })
  ElMessage.success('保存成功'); menuShow.value=false
}
onMounted(load)
</script>
