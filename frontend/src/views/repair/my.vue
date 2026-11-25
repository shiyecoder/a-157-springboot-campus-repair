<template>
  <div class="page-card">
    <el-form inline class="search-bar">
      <el-form-item>
        <el-select v-model="q.status" placeholder="状态" clearable>
          <el-option v-for="(t,i) in statusList" :key="i" :label="t" :value="i" />
        </el-select>
      </el-form-item>
      <el-form-item><el-button type="primary" @click="load">查询</el-button></el-form-item>
      <el-form-item style="margin-left:auto"><el-button type="primary" @click="$router.push('/repair/apply')"><el-icon><Plus /></el-icon>提交报修</el-button></el-form-item>
    </el-form>

    <el-table :data="rows" border stripe v-loading="loading" style="width:100%">
      <el-table-column prop="orderNo" label="工单号" min-width="160" />
      <el-table-column prop="title" label="标题" min-width="160" />
      <el-table-column label="位置" min-width="140">
        <template #default="{row}">{{ row.buildingName }} {{ row.room }}</template>
      </el-table-column>
      <el-table-column prop="faultTypeName" label="故障类型" min-width="120" />
      <el-table-column label="状态" min-width="100">
        <template #default="{row}"><el-tag :type="['warning','primary','primary','success','success','info'][row.status]">{{ statusList[row.status] }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="workerName" label="维修员" min-width="100" />
      <el-table-column label="提交时间" min-width="160">
        <template #default="{row}">{{ $formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" min-width="180" fixed="right">
        <template #default="{row}">
          <el-button link type="primary" @click="view(row)">详情</el-button>
          <el-button v-if="row.status===0" link type="danger" @click="cancel(row)">取消</el-button>
          <el-button v-if="row.status===3" link type="success" @click="evalDlg(row)">评价</el-button>
        </template>
      </el-table-column>
    </el-table>
    <Pagination :total="total" v-model:page-num="q.pageNum" v-model:page-size="q.pageSize" @change="load" />

    <el-drawer v-model="drawer" size="50%" title="工单详情"><OrderDetail v-if="drawer" :id="curId" /></el-drawer>

    <el-dialog v-model="evalShow" title="评价" width="500px">
      <el-form :model="ef" label-width="80px">
        <el-form-item label="评分"><el-rate v-model="ef.score" /></el-form-item>
        <el-form-item label="标签">
          <el-checkbox-group v-model="tagArr">
            <el-checkbox v-for="t in tagOptions" :key="t" :label="t" />
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="评价内容"><el-input v-model="ef.content" type="textarea" rows="3" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="evalShow=false">取消</el-button><el-button type="primary" @click="submitEval">提交</el-button></template>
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
const tagOptions = ['响应快','态度好','技术好','专业','认真']

const q = ref({ pageNum:1, pageSize:10, status:null, scope:'my' })
const rows = ref([]); const total = ref(0); const loading = ref(false)
const drawer = ref(false); const curId = ref()
const evalShow = ref(false); const ef = ref({ score:5, content:'', orderId:null }); const tagArr = ref([])

async function load() {
  loading.value = true
  try { const r = await request.get('/repair/page', { params: q.value }); rows.value = r.data.rows; total.value = r.data.total }
  finally { loading.value = false }
}
function view(row) { curId.value = row.id; drawer.value = true }
async function cancel(row) {
  await ElMessageBox.confirm('确认取消?','提示',{type:'warning'})
  await request.put('/repair/cancel/'+row.id); ElMessage.success('已取消'); load()
}
function evalDlg(row) { ef.value = { score:5, content:'', orderId: row.id }; tagArr.value = []; evalShow.value=true }
async function submitEval() {
  ef.value.tags = tagArr.value.join(',')
  await request.post('/eval', ef.value); ElMessage.success('评价成功'); evalShow.value=false; load()
}
onMounted(load)
</script>
