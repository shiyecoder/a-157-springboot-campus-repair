<template>
  <div class="page-card">
    <el-form inline class="search-bar">
      <el-form-item style="margin-left:auto"><el-button type="primary" @click="add()"><el-icon><Plus /></el-icon>新增菜单</el-button></el-form-item>
    </el-form>
    <el-table :data="tree" row-key="id" :tree-props="{children:'children'}" border default-expand-all style="width:100%">
      <el-table-column prop="menuName" label="名称" min-width="200" />
      <el-table-column label="类型" min-width="80">
        <template #default="{row}">
          <el-tag :type="{M:'primary',C:'success',F:'info'}[row.menuType]">{{ {M:'目录',C:'菜单',F:'按钮'}[row.menuType] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="path" label="路径" min-width="160" />
      <el-table-column prop="component" label="组件" min-width="160" />
      <el-table-column prop="perms" label="权限" min-width="160" />
      <el-table-column prop="icon" label="图标" min-width="120" />
      <el-table-column prop="sort" label="排序" min-width="80" />
      <el-table-column label="可见" min-width="80">
        <template #default="{row}"><el-tag :type="row.visible===1?'success':'info'">{{ row.visible===1?'显示':'隐藏' }}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" min-width="180" fixed="right">
        <template #default="{row}">
          <el-button link type="primary" @click="add(row)">新增子项</el-button>
          <el-button link type="primary" @click="edit(row)">编辑</el-button>
          <el-button link type="danger" @click="del(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="show" :title="form.id?'编辑菜单':'新增菜单'" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="父菜单ID"><el-input-number v-model="form.parentId" :min="0" /></el-form-item>
        <el-form-item label="名称"><el-input v-model="form.menuName" /></el-form-item>
        <el-form-item label="类型">
          <el-radio-group v-model="form.menuType">
            <el-radio label="M">目录</el-radio><el-radio label="C">菜单</el-radio><el-radio label="F">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="路径"><el-input v-model="form.path" /></el-form-item>
        <el-form-item label="组件"><el-input v-model="form.component" /></el-form-item>
        <el-form-item label="权限标识"><el-input v-model="form.perms" /></el-form-item>
        <el-form-item label="图标"><el-input v-model="form.icon" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
        <el-form-item label="可见">
          <el-radio-group v-model="form.visible"><el-radio :label="1">显示</el-radio><el-radio :label="0">隐藏</el-radio></el-radio-group>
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

const tree = ref([])
const show = ref(false); const form = ref({})

async function load() { const r = await request.get('/sys/menu/tree'); tree.value = r.data }
function add(row) { form.value = { parentId: row?.id || 0, menuType:'C', sort:0, visible:1 }; show.value=true }
function edit(row) { form.value = { ...row }; show.value=true }
async function save() {
  if (form.value.id) await request.put('/sys/menu', form.value)
  else await request.post('/sys/menu', form.value)
  ElMessage.success('保存成功'); show.value=false; load()
}
async function del(row) {
  await ElMessageBox.confirm('确认删除?','提示',{type:'warning'})
  await request.delete('/sys/menu/'+row.id); ElMessage.success('已删除'); load()
}
onMounted(load)
</script>
