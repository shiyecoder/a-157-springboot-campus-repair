<template>
  <div v-loading="loading">
    <template v-if="data.order">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="工单号">{{ data.order.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="标题">{{ data.order.title }}</el-descriptions-item>
        <el-descriptions-item label="位置">{{ data.order.buildingName }} {{ data.order.room }}</el-descriptions-item>
        <el-descriptions-item label="故障类型">{{ data.order.faultTypeName }}</el-descriptions-item>
        <el-descriptions-item label="紧急度">{{ ['','普通','紧急','非常紧急'][data.order.urgency] }}</el-descriptions-item>
        <el-descriptions-item label="状态"><el-tag>{{ statusList[data.order.status] }}</el-tag></el-descriptions-item>
        <el-descriptions-item label="报修人">{{ data.order.userName }}</el-descriptions-item>
        <el-descriptions-item label="维修员">{{ data.order.workerName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="AI识别">{{ data.order.aiRecognized || '-' }}</el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ $formatTime(data.order.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="详细描述" :span="2">{{ data.order.description }}</el-descriptions-item>
      </el-descriptions>

      <h3 class="title">报修图片</h3>
      <div class="img-row">
        <el-image v-for="i in imgs(0)" :key="i.id" :src="'/api'+i.url" :preview-src-list="[`/api${i.url}`]" style="width:120px;height:120px;margin-right:8px;border-radius:6px;" fit="cover" />
        <span v-if="imgs(0).length===0" class="empty">无图片</span>
      </div>

      <h3 class="title">流程时间轴</h3>
      <el-timeline>
        <el-timeline-item :timestamp="$formatTime(data.order.createTime)" placement="top">提交报修</el-timeline-item>
        <el-timeline-item v-if="data.order.assignTime" :timestamp="$formatTime(data.order.assignTime)" type="primary" placement="top">已派单</el-timeline-item>
        <el-timeline-item v-if="data.records?.length" :timestamp="$formatTime(data.records[0].createTime)" type="success" placement="top">维修登记</el-timeline-item>
        <el-timeline-item v-if="data.order.finishTime" :timestamp="$formatTime(data.order.finishTime)" type="success" placement="top">已完成</el-timeline-item>
      </el-timeline>

      <template v-if="data.records?.length">
        <h3 class="title">维修过程</h3>
        <el-card v-for="r in data.records" :key="r.id" shadow="never" style="margin-bottom:8px;">
          <p>维修员: {{ r.workerName || '-' }} | 耗时: {{ r.costMinutes || 0 }} 分钟 | 材料: {{ r.material || '-' }}</p>
          <p>{{ r.process }}</p>
          <div class="img-row">
            <el-image v-for="i in imgs(1)" :key="i.id" :src="'/api'+i.url" :preview-src-list="[`/api${i.url}`]" style="width:90px;height:90px;margin-right:6px;" fit="cover" />
            <el-image v-for="i in imgs(2)" :key="i.id" :src="'/api'+i.url" :preview-src-list="[`/api${i.url}`]" style="width:90px;height:90px;margin-right:6px;" fit="cover" />
          </div>
        </el-card>
      </template>
    </template>
  </div>
</template>

<script setup>
import { ref, watchEffect } from 'vue'
import request from '@/utils/request'
const props = defineProps({ id: [Number, String] })
const data = ref({})
const loading = ref(false)
const statusList = ['待派单','已派单','维修中','已完成','已评价','已取消']
function imgs(t) { return (data.value.images || []).filter(i => i.type === t) }

watchEffect(async () => {
  if (!props.id) return
  loading.value = true
  try {
    const r = await request.get('/repair/' + props.id)
    data.value = r.data
  } finally { loading.value = false }
})
</script>
<style scoped>
.title { font-size:14px; color:#1F2D3D; margin:18px 0 10px; padding-left:8px; border-left:3px solid #1E5AA8; }
.empty { color:#8492A6; font-size:13px; }
.img-row { display:flex; flex-wrap:wrap; gap:6px; }
</style>
