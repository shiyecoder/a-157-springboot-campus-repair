<template>
  <div class="page-card">
    <el-form inline class="search-bar">
      <el-form-item style="margin-left:auto"><el-button type="primary" @click="add()"><el-icon><Plus /></el-icon>新增故障类型</el-button></el-form-item>
    </el-form>
    <el-table :data="tree" row-key="id" :tree-props="{children:'children'}" border default-expand-all style="width:100%">
      <el-table-column prop="name" label="名称" min-width="180" />
      <el-table-column prop="code" label="编号" min-width="110" />
      <el-table-column prop="parentName" label="父分类" min-width="100" />
      <el-table-column prop="description" label="描述" min-width="220" show-overflow-tooltip />
      <el-table-column prop="sort" label="排序" width="70" align="center" />
      <el-table-column label="操作" width="200">
        <template #default="{row}">
          <el-button link type="primary" @click="add(row)">新增子项</el-button>
          <el-button link type="primary" @click="edit(row)">编辑</el-button>
          <el-button link type="danger" @click="del(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="show" :title="form.id?'编辑':'新增'" width="500px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="父分类">
          <el-cascader v-model="parentArr" :options="tree" :props="{value:'id',label:'name',children:'children',checkStrictly:true,emitPath:true}" clearable @change="parentChange" />
        </el-form-item>
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="编号"><el-input v-model="form.code" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="show=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'

const tree = ref([])
const show = ref(false); const form = ref({}); const parentArr = ref([])

async function load() {
  const r = await request.get('/biz/fault/list'); tree.value = r.data
}
function add(row) { form.value = { parentId: row?.id || 0, sort:0 }; parentArr.value = row ? [row.id] : []; show.value=true }
function edit(row) { form.value = { ...row }; parentArr.value = row.parentId ? [row.parentId] : []; show.value=true }
function parentChange(v) { form.value.parentId = v && v.length ? v[v.length-1] : 0 }
async function save() {
  if (form.value.id) await request.put('/biz/fault', form.value)
  else await request.post('/biz/fault', form.value)
  ElMessage.success('保存成功'); show.value=false; load()
}
async function del(row) {
  await ElMessageBox.confirm('确认删除?','提示',{type:'warning'})
  await request.delete('/biz/fault/'+row.id); ElMessage.success('已删除'); load()
}
onMounted(load)
</script>
