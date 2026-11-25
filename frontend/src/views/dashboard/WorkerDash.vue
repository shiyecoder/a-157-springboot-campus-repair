<template>
  <div class="dashboard">
    <!-- 顶部欢迎 -->
    <div class="welcome">
      <div>
        <div class="hi">您好, {{ user?.name || user?.username }} 师傅 👨‍🔧</div>
        <div class="tip">今天是 {{ today }}，加油完成今天的工单！</div>
      </div>
      <el-button type="primary" size="large" @click="$router.push('/repair/worker')">
        <el-icon><Tools /></el-icon>&nbsp;前往工单中心
      </el-button>
    </div>

    <!-- 统计卡 -->
    <div class="stat-row">
      <div class="stat-card" v-for="s in stats" :key="s.label" :style="{borderLeftColor: s.color}">
        <div class="info">
          <div class="num">{{ s.value }}</div>
          <div class="label">{{ s.label }}</div>
        </div>
        <el-icon size="34" :color="s.color"><component :is="s.icon" /></el-icon>
      </div>
    </div>

    <!-- 主体两列 -->
    <div class="main">
      <div class="chart-card">
        <div class="card-title">最近 7 天处理趋势</div>
        <div ref="trendRef" class="chart"></div>
      </div>
      <div class="chart-card">
        <div class="card-title">我的工单状态分布</div>
        <div ref="pieRef" class="chart"></div>
      </div>
    </div>

    <!-- 待处理工单 -->
    <div class="chart-card list-card">
      <div class="card-title">
        <span>待处理工单 ({{ pending.length }})</span>
        <el-link type="primary" @click="$router.push('/repair/worker')">查看全部</el-link>
      </div>
      <el-table :data="pending.slice(0,8)" stripe size="small" empty-text="暂无待处理工单">
        <el-table-column prop="orderNo" label="工单号" width="160" />
        <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
        <el-table-column prop="locationDesc" label="地点" min-width="160" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{row}">
            <el-tag :type="statusTag(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{row}">
            <el-button link type="primary" @click="$router.push('/repair/worker?id='+row.id)">处理</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref, onBeforeUnmount, computed } from 'vue'
import * as echarts from 'echarts'
import request from '@/utils/request'
import { useUserStore } from '@/stores/user'
import { Tools } from '@element-plus/icons-vue'

const us = useUserStore()
const user = computed(() => us.user)
const today = new Date().toLocaleDateString('zh-CN', { year:'numeric', month:'long', day:'numeric', weekday:'long' })

const stats = ref([
  { label:'待接单',   value:0, color:'#DC9B3F', icon:'Warning' },
  { label:'进行中',   value:0, color:'#1E5AA8', icon:'Loading' },
  { label:'今日完成', value:0, color:'#0F8B6C', icon:'CircleCheck' },
  { label:'累计完成', value:0, color:'#4A7DC2', icon:'Trophy' }
])

const pending = ref([])
const trendRef = ref(); const pieRef = ref()
let charts = []
const PALETTE = ['#1E5AA8','#0F8B6C','#DC9B3F','#C44545','#6B7B8C']

function statusText(s) {
  return ['待接单','已分派','维修中','已完成','已评价','已取消'][s] || '未知'
}
function statusTag(s) {
  return ['warning','primary','primary','success','success','info'][s] || ''
}

onMounted(async () => {
  // 获取我的工单（一次拉大页用于聚合统计）
  const res = await request.get('/repair/page', { params: { scope:'worker', pageNum:1, pageSize:500 } })
  const list = res.data.records || []

  const today0 = new Date(); today0.setHours(0,0,0,0)
  const isToday = (d) => d && new Date(d).getTime() >= today0.getTime()

  stats.value[0].value = list.filter(o => o.status === 1).length      // 已分派待接
  stats.value[1].value = list.filter(o => o.status === 2).length      // 维修中
  stats.value[2].value = list.filter(o => (o.status===3||o.status===4) && isToday(o.finishTime || o.updateTime)).length
  stats.value[3].value = list.filter(o => o.status===3 || o.status===4).length

  pending.value = list.filter(o => o.status === 1 || o.status === 2)

  // 7 日趋势
  const days = []
  for (let i = 6; i >= 0; i--) {
    const d = new Date(); d.setDate(d.getDate()-i); d.setHours(0,0,0,0)
    days.push({ key: d.toISOString().slice(0,10), label: (d.getMonth()+1)+'/'+d.getDate(), value: 0 })
  }
  list.forEach(o => {
    if (o.status===3 || o.status===4) {
      const k = (o.finishTime || o.updateTime || '').slice(0,10)
      const d = days.find(x => x.key === k); if (d) d.value++
    }
  })

  // 状态分布
  const dist = [
    { name:'待接单', value: list.filter(o=>o.status===1).length },
    { name:'维修中', value: list.filter(o=>o.status===2).length },
    { name:'已完成', value: list.filter(o=>o.status===3||o.status===4).length },
    { name:'已取消', value: list.filter(o=>o.status===5).length }
  ]

  charts.push(initLine(trendRef.value, days))
  charts.push(initPie(pieRef.value, dist))
  window.addEventListener('resize', resize)
})

function resize() { charts.forEach(c => c && c.resize()) }
onBeforeUnmount(() => { window.removeEventListener('resize', resize); charts.forEach(c => c?.dispose()) })

function initLine(el, data) {
  const c = echarts.init(el)
  c.setOption({
    color: PALETTE,
    tooltip:{trigger:'axis'},
    grid:{left:40,right:20,top:30,bottom:30},
    xAxis:{type:'category', data:data.map(d=>d.label)},
    yAxis:{type:'value'},
    series:[{name:'完成', type:'line', smooth:true, data:data.map(d=>d.value), areaStyle:{opacity:0.2}}]
  })
  return c
}
function initPie(el, data) {
  const c = echarts.init(el)
  c.setOption({
    color: PALETTE,
    tooltip:{trigger:'item'},
    legend:{bottom:0},
    series:[{type:'pie', radius:['40%','65%'], data, label:{formatter:'{b}\n{c}'}}]
  })
  return c
}
</script>

<style scoped>
.dashboard { padding:16px; display:flex; flex-direction:column; gap:14px; height:100%; box-sizing:border-box; }
.welcome { display:flex; justify-content:space-between; align-items:center;
  background:linear-gradient(135deg,#1E5AA8,#4A7DC2); color:#fff; padding:18px 24px; border-radius:10px;
  box-shadow:0 4px 14px rgba(30,90,168,.25); }
.hi { font-size:20px; font-weight:600; }
.tip { font-size:13px; opacity:.85; margin-top:4px; }
.stat-row { display:grid; grid-template-columns:repeat(4,1fr); gap:14px; }
.stat-card { background:#fff; border-radius:8px; padding:18px; display:flex; justify-content:space-between;
  align-items:center; border-left:4px solid; box-shadow:0 1px 4px rgba(31,45,61,.04); }
.stat-card .num { font-size:26px; font-weight:600; color:#1F2D3D; }
.stat-card .label { font-size:13px; color:#8492A6; margin-top:4px; }
.main { display:grid; grid-template-columns:1.4fr 1fr; gap:14px; min-height:300px; }
.chart-card { background:#fff; border-radius:8px; padding:14px; box-shadow:0 1px 4px rgba(31,45,61,.04);
  display:flex; flex-direction:column; min-width:0; overflow:hidden; }
.card-title { font-weight:600; color:#1F2D3D; padding-bottom:8px; border-bottom:1px solid #EBEEF5; margin-bottom:8px;
  display:flex; justify-content:space-between; align-items:center; }
.chart { flex:1; min-height:280px; }
.list-card { min-height:240px; }
</style>
