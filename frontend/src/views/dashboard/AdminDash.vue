<template>
  <div class="dashboard">
    <!-- 顶部 4 个统计卡 -->
    <div class="stat-row">
      <div class="stat-card" v-for="s in stats" :key="s.label" :style="{borderLeftColor: s.color}">
        <div class="info">
          <div class="num">{{ s.value }}</div>
          <div class="label">{{ s.label }}</div>
        </div>
        <el-icon size="36" :color="s.color"><component :is="s.icon" /></el-icon>
      </div>
    </div>

    <!-- 6 个图表，2 行 3 列 -->
    <div class="chart-grid">
      <div class="chart-card"><div class="card-title">近30天工单趋势</div><div ref="trendRef" class="chart"></div></div>
      <div class="chart-card"><div class="card-title">故障类型分布</div><div ref="faultRef" class="chart"></div></div>
      <div class="chart-card"><div class="card-title">楼宇报修TOP</div><div ref="buildingRef" class="chart"></div></div>
      <div class="chart-card"><div class="card-title">维修员工作量TOP10</div><div ref="workerRef" class="chart"></div></div>
      <div class="chart-card"><div class="card-title">工单状态分布</div><div ref="statusRef" class="chart"></div></div>
      <div class="chart-card"><div class="card-title">AI调用次数 & 成功率</div><div ref="aiRef" class="chart"></div></div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import request from '@/utils/request'

const stats = ref([
  { label:'工单总数', value:0, color:'#1E5AA8', icon:'Document' },
  { label:'待处理',   value:0, color:'#DC9B3F', icon:'Warning' },
  { label:'已完成',   value:0, color:'#0F8B6C', icon:'CircleCheck' },
  { label:'AI准确率', value:'0%', color:'#4A7DC2', icon:'MagicStick' }
])

const trendRef = ref(); const faultRef = ref(); const buildingRef = ref()
const workerRef = ref(); const statusRef = ref(); const aiRef = ref()
let charts = []

const PALETTE = ['#1E5AA8','#0F8B6C','#4A7DC2','#DC9B3F','#6B7B8C','#7AC2A8','#C44545','#15407A']

onMounted(async () => {
  const ov = await request.get('/dashboard/overview')
  stats.value[0].value = ov.data.totalOrders
  stats.value[1].value = ov.data.pending
  stats.value[2].value = ov.data.done
  stats.value[3].value = ov.data.aiAccuracy + '%'

  const [t, f, b, w, s, ai] = await Promise.all([
    request.get('/dashboard/trend'),
    request.get('/dashboard/fault-type'),
    request.get('/dashboard/building'),
    request.get('/dashboard/worker-top'),
    request.get('/dashboard/status'),
    request.get('/dashboard/ai-stat')
  ])

  charts.push(initLine(trendRef.value, t.data, '工单数'))
  charts.push(initPie(faultRef.value, f.data))
  charts.push(initBarH(buildingRef.value, b.data))
  charts.push(initBar(workerRef.value, w.data))
  charts.push(initRing(statusRef.value, s.data))
  charts.push(initDualAxis(aiRef.value, ai.data))

  window.addEventListener('resize', resize)
})

function resize() { charts.forEach(c => c && c.resize()) }
onBeforeUnmount(() => { window.removeEventListener('resize', resize); charts.forEach(c => c?.dispose()) })

function initLine(el, data, name) {
  const c = echarts.init(el)
  c.setOption({
    color: PALETTE,
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, top: 30, bottom: 30 },
    xAxis: { type: 'category', data: data.map(d => d.date) },
    yAxis: { type: 'value' },
    series: [{ name, data: data.map(d => d.value), type: 'line', smooth: true, areaStyle:{opacity:0.18} }]
  })
  return c
}
function initPie(el, data) {
  const c = echarts.init(el)
  c.setOption({
    color: PALETTE,
    tooltip: { trigger: 'item' },
    legend: { bottom: 0, type:'scroll' },
    series: [{ type: 'pie', radius: ['35%','65%'], data, label:{formatter:'{b}\n{d}%'} }]
  })
  return c
}
function initBarH(el, data) {
  const c = echarts.init(el)
  c.setOption({
    color:[PALETTE[0]],
    tooltip:{trigger:'axis'},
    grid:{left:80,right:20,top:20,bottom:30},
    xAxis:{type:'value'},
    yAxis:{type:'category',data:data.map(d=>d.name)},
    series:[{type:'bar',data:data.map(d=>d.value),itemStyle:{borderRadius:[0,4,4,0]}}]
  })
  return c
}
function initBar(el, data) {
  const c = echarts.init(el)
  c.setOption({
    color:[PALETTE[1]],
    tooltip:{trigger:'axis'},
    grid:{left:50,right:20,top:30,bottom:50},
    xAxis:{type:'category',data:data.map(d=>d.name),axisLabel:{rotate:30}},
    yAxis:{type:'value'},
    series:[{type:'bar',data:data.map(d=>d.value),itemStyle:{borderRadius:[4,4,0,0]}}]
  })
  return c
}
function initRing(el, data) {
  const c = echarts.init(el)
  c.setOption({
    color:PALETTE,
    tooltip:{trigger:'item'},
    legend:{bottom:0, type:'scroll'},
    series:[{type:'pie', radius:['55%','75%'], data, label:{formatter:'{b}: {c}'}}]
  })
  return c
}
function initDualAxis(el, data) {
  const c = echarts.init(el)
  const dates = data.map(d => d.date)
  const totals = data.map(d => Number(d.total))
  const accs   = data.map(d => Math.round(Number(d.succ) * 1000 / Math.max(Number(d.total),1)) / 10)
  c.setOption({
    color:[PALETTE[0], PALETTE[3]],
    tooltip:{trigger:'axis'},
    legend:{top:0},
    grid:{left:50,right:55,top:35,bottom:30},
    xAxis:{type:'category',data:dates},
    yAxis:[
      {type:'value',name:'调用次数'},
      {type:'value',name:'成功率%',min:0,max:100,axisLabel:{formatter:'{value}%'}}
    ],
    series:[
      {name:'调用次数',type:'bar',data:totals,itemStyle:{borderRadius:[4,4,0,0]}},
      {name:'成功率',type:'line',yAxisIndex:1,data:accs,smooth:true,symbol:'circle'}
    ]
  })
  return c
}
</script>

<style scoped lang="scss">
.dashboard { display:flex; flex-direction:column; gap:14px; height: calc(100vh - 100px); }
.stat-row { display:grid; grid-template-columns:repeat(4, 1fr); gap:14px; }
.stat-card { background:#fff; border-radius:8px; padding:16px 20px; display:flex; align-items:center;
  justify-content:space-between; border-left:3px solid #1E5AA8; box-shadow:0 1px 4px rgba(31,45,61,.04);
  height: 80px;
}
.stat-card .num { font-size:24px; font-weight:600; color:#1F2D3D; }
.stat-card .label { font-size:13px; color:#8492A6; margin-top:4px; }
.chart-grid { flex:1; display:grid; grid-template-columns:repeat(3,1fr); grid-template-rows:1fr 1fr; gap:14px; }
.chart-card { background:#fff; border-radius:8px; padding:14px 14px 8px;
  box-shadow:0 1px 4px rgba(31,45,61,.04); display:flex; flex-direction:column; min-height: 0;
}
.chart { flex:1; min-height: 0; }
</style>
