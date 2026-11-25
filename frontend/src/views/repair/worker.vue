<template>
  <div class="page-card">
    <el-form inline class="search-bar">
      <el-form-item>
        <el-select v-model="q.status" placeholder="状态" clearable>
          <el-option v-for="(t,i) in statusList" :key="i" :label="t" :value="i" />
        </el-select>
      </el-form-item>
      <el-form-item><el-button type="primary" @click="load">查询</el-button></el-form-item>
    </el-form>
    <el-table :data="rows" border stripe v-loading="loading" style="width:100%">
      <el-table-column prop="orderNo" label="工单号" min-width="160" />
      <el-table-column prop="title" label="标题" min-width="160" />
      <el-table-column label="位置" min-width="140">
        <template #default="{row}">{{ row.buildingName }} {{ row.room }}</template>
      </el-table-column>
      <el-table-column prop="faultTypeName" label="故障类型" min-width="120" />
      <el-table-column label="紧急度" min-width="100">
        <template #default="{row}"><el-tag :type="['','info','warning','danger'][row.urgency]">{{ ['','普通','紧急','非常紧急'][row.urgency] }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="userName" label="报修人" min-width="100" />
      <el-table-column label="状态" min-width="100">
        <template #default="{row}"><el-tag :type="['warning','primary','primary','success','success','info'][row.status]">{{ statusList[row.status] }}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" min-width="240" fixed="right">
        <template #default="{row}">
          <el-button link type="primary" @click="view(row)">详情</el-button>
          <el-button v-if="row.status===1" link type="success" @click="accept(row)">接单</el-button>
          <el-button v-if="row.status===1" link type="danger" @click="reject(row)">拒单</el-button>
          <el-button v-if="row.status===2" link type="primary" @click="finishDlg(row)">完成</el-button>
        </template>
      </el-table-column>
    </el-table>
    <Pagination :total="total" v-model:page-num="q.pageNum" v-model:page-size="q.pageSize" @change="load" />

    <el-drawer v-model="drawer" size="50%" title="工单详情"><OrderDetail v-if="drawer" :id="curId" /></el-drawer>

    <el-dialog v-model="finishShow" title="完成维修登记" width="640px">
      <el-form :model="ff" label-width="100px">
        <el-form-item label="维修过程"><el-input v-model="ff.process" type="textarea" rows="3" /></el-form-item>
        <el-form-item label="使用材料"><el-input v-model="ff.material" /></el-form-item>
        <el-form-item label="耗时(分钟)"><el-input-number v-model="ff.costMinutes" :min="0" /></el-form-item>
        <el-form-item label="维修前图片"><FileUpload v-model="ff.beforeImages" :limit="3" /></el-form-item>
        <el-form-item label="维修后图片"><FileUpload v-model="ff.afterImages" :limit="3" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="finishShow=false">取消</el-button><el-button type="primary" @click="submitFinish">提交</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import Pagination from '@/components/Pagination.vue'
import OrderDetail from './OrderDetail.vue'
import FileUpload from '@/components/FileUpload.vue'

const statusList = ['待派单','已派单','维修中','已完成','已评价','已取消']
const q = ref({ pageNum:1, pageSize:10, status:null, scope:'worker' })
const rows = ref([]); const total = ref(0); const loading = ref(false)
const drawer = ref(false); const curId = ref()
const finishShow = ref(false); const ff = ref({ process:'',material:'',costMinutes:30,beforeImages:[],afterImages:[],_id:null })

async function load() {
  loading.value = true
  try { const r = await request.get('/repair/page', { params: q.value }); rows.value = r.data.rows; total.value = r.data.total }
  finally { loading.value = false }
}
function view(row) { curId.value = row.id; drawer.value = true }
async function accept(row) { await request.put('/repair/accept/' + row.id); ElMessage.success('已接单'); load() }
async function reject(row) {
  await ElMessageBox.confirm('确认拒单?','提示',{type:'warning'})
  await request.put('/repair/reject/' + row.id); ElMessage.success('已拒单'); load()
}
function finishDlg(row) { ff.value = { process:'',material:'',costMinutes:30,beforeImages:[],afterImages:[],_id:row.id }; finishShow.value=true }
async function submitFinish() {
  await request.post('/repair/finish/' + ff.value._id, ff.value); ElMessage.success('已完成'); finishShow.value=false; load()
}
onMounted(load)
</script>
