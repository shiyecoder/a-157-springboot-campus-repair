<template>
  <div class="page-card">
    <el-form inline class="search-bar">
      <el-form-item><el-input v-model="q.kw" placeholder="工单号/标题" clearable class="search-input" /></el-form-item>
      <el-form-item>
        <el-select v-model="q.status" placeholder="状态" clearable>
          <el-option v-for="(t,i) in statusList" :key="i" :label="t" :value="i" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-select v-model="q.faultTypeId" placeholder="故障类型" clearable>
          <el-option v-for="t in faultTypes" :key="t.id" :label="t.name" :value="t.id" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="load"><el-icon><Search /></el-icon>查询</el-button>
        <el-button @click="reset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="rows" border stripe v-loading="loading" style="width:100%">
      <el-table-column prop="orderNo" label="工单号" min-width="160" />
      <el-table-column prop="title" label="标题" min-width="160" show-overflow-tooltip />
      <el-table-column label="位置" min-width="160">
        <template #default="{row}">{{ row.buildingName }} {{ row.room }}</template>
      </el-table-column>
      <el-table-column prop="faultTypeName" label="故障类型" min-width="120" />
      <el-table-column label="紧急度" min-width="90">
        <template #default="{row}">
          <el-tag :type="['','info','warning','danger'][row.urgency]">{{ ['','普通','紧急','非常紧急'][row.urgency] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="userName" label="报修人" min-width="100" />
      <el-table-column prop="workerName" label="维修员" min-width="100" />
      <el-table-column label="状态" min-width="100">
        <template #default="{row}"><el-tag :type="statusType(row.status)">{{ statusList[row.status] }}</el-tag></template>
      </el-table-column>
      <el-table-column label="提交时间" min-width="160">
        <template #default="{row}">{{ $formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" min-width="220" fixed="right">
        <template #default="{row}">
          <el-button link type="primary" @click="view(row)">详情</el-button>
          <el-button v-if="row.status===0" link type="success" @click="autoAssign(row)">智能派单</el-button>
          <el-button v-if="row.status===0" link type="primary" @click="manualAssign(row)">手动派单</el-button>
          <el-button v-if="row.status<3" link type="danger" @click="del(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <Pagination :total="total" v-model:page-num="q.pageNum" v-model:page-size="q.pageSize" @change="load" />

    <!-- 详情 -->
    <el-drawer v-model="drawer" title="工单详情" size="50%">
      <OrderDetail v-if="drawer" :id="curId" />
    </el-drawer>

    <!-- 手动派单 -->
    <el-dialog v-model="assignDlg" title="选择维修员" width="400px">
      <el-select v-model="assignWorkerId" placeholder="维修员" style="width:100%">
        <el-option v-for="w in workers" :key="w.id" :label="`${w.realName} (${w.area} - ${w.skills})`" :value="w.id" />
      </el-select>
      <template #footer><el-button @click="assignDlg=false">取消</el-button><el-button type="primary" @click="confirmAssign">确认</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import Pagination from '@/components/Pagination.vue'
import OrderDetail from './OrderDetail.vue'

const statusList = ['待派单','已派单','维修中','已完成','已评价','已取消']
function statusType(s){ return ['warning','primary','primary','success','success','info'][s] }

const q = ref({ pageNum:1, pageSize:10, kw:'', status:null, faultTypeId:null })
const rows = ref([]); const total = ref(0); const loading = ref(false)
const faultTypes = ref([])
const workers = ref([])
const drawer = ref(false); const curId = ref(null)
const assignDlg = ref(false); const assignWorkerId = ref(null); const assignOrderId = ref(null)

async function load() {
  loading.value = true
  try {
    const r = await request.get('/repair/page', { params: q.value })
    rows.value = r.data.rows; total.value = r.data.total
  } finally { loading.value = false }
}
function reset() { q.value = { pageNum:1, pageSize:10, kw:'', status:null, faultTypeId:null }; load() }
function view(row) { curId.value = row.id; drawer.value = true }
async function autoAssign(row) {
  await request.put('/repair/auto-assign/' + row.id)
  ElMessage.success('派单成功'); load()
}
function manualAssign(row) { assignOrderId.value = row.id; assignWorkerId.value = null; assignDlg.value = true }
async function confirmAssign() {
  if (!assignWorkerId.value) return ElMessage.warning('请选择维修员')
  await request.put(`/repair/assign/${assignOrderId.value}/${assignWorkerId.value}`)
  ElMessage.success('派单成功'); assignDlg.value=false; load()
}
async function del(row) {
  await ElMessageBox.confirm('确认删除该工单?','提示',{type:'warning'})
  await request.delete('/repair/'+row.id)
  ElMessage.success('删除成功'); load()
}

onMounted(async () => {
  load()
  const f = await request.get('/biz/fault/all'); faultTypes.value = f.data.filter(t => t.parentId !== 0)
  const w = await request.get('/biz/worker/list'); workers.value = w.data
})
</script>
