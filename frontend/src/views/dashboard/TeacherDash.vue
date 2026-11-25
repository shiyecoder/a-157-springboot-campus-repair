<template>
  <div class="dashboard">
    <div class="welcome tea">
      <div>
        <div class="hi">{{ greeting }}, {{ user?.name || user?.username }} 老师 🎓</div>
        <div class="tip">愿您工作顺利，{{ today }}</div>
      </div>
      <el-button type="primary" size="large" round @click="$router.push('/repair/apply')">
        <el-icon><Plus /></el-icon>&nbsp;提交报修
      </el-button>
    </div>

    <div class="stat-row">
      <div class="stat-card" v-for="s in stats" :key="s.label" :style="{borderLeftColor: s.color}">
        <div class="info">
          <div class="num">{{ s.value }}</div>
          <div class="label">{{ s.label }}</div>
        </div>
        <el-icon size="34" :color="s.color"><component :is="s.icon" /></el-icon>
      </div>
    </div>

    <div class="quick">
      <div class="q-card" @click="$router.push('/repair/apply')">
        <el-icon size="28" color="#1E5AA8"><Plus /></el-icon>
        <div class="q-t">教学设施报修</div>
        <div class="q-d">支持 AI 图像/文本智能识别</div>
      </div>
      <div class="q-card" @click="$router.push('/repair/my')">
        <el-icon size="28" color="#0F8B6C"><Document /></el-icon>
        <div class="q-t">我的报修</div>
        <div class="q-d">查看处理进度与历史</div>
      </div>
      <div class="q-card" @click="$router.push('/base/notice')">
        <el-icon size="28" color="#DC9B3F"><Bell /></el-icon>
        <div class="q-t">校园公告</div>
        <div class="q-d">最新维修与停水停电通知</div>
      </div>
    </div>

    <div class="main">
      <div class="chart-card">
        <div class="card-title">
          <span>我的报修状态</span>
          <el-link type="primary" @click="$router.push('/repair/my')">查看全部</el-link>
        </div>
        <div ref="pieRef" class="chart"></div>
      </div>
      <div class="chart-card">
        <div class="card-title"><span><el-icon><Bell /></el-icon> 校园公告</span>
          <el-link type="primary" @click="$router.push('/base/notice')">更多</el-link>
        </div>
        <ul class="notice-list">
          <li v-for="n in notices" :key="n.id" @click="$router.push('/base/notice')">
            <el-tag size="small" :type="n.type===2?'danger':n.type===3?'warning':'primary'">
              {{ ['','通知','紧急','活动'][n.type]||'通知' }}
            </el-tag>
            <span class="n-title">{{ n.title }}</span>
            <span class="n-time">{{ (n.publishTime||n.createTime||'').slice(0,10) }}</span>
          </li>
          <li v-if="!notices.length" class="empty">暂无公告</li>
        </ul>
      </div>
    </div>

    <div class="chart-card">
      <div class="card-title">
        <span>我的最近报修</span>
        <el-link type="primary" @click="$router.push('/repair/my')">查看全部</el-link>
      </div>
      <el-table :data="myRecent.slice(0,6)" stripe size="small" empty-text="还没有报修记录">
        <el-table-column prop="orderNo" label="工单号" width="160" />
        <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
        <el-table-column prop="locationDesc" label="地点" min-width="160" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{row}">
            <el-tag :type="statusTag(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="160" />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref, computed, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import request from '@/utils/request'
import { useUserStore } from '@/stores/user'
import { Plus, Document, Bell } from '@element-plus/icons-vue'

const us = useUserStore()
const user = computed(() => us.user)
const today = new Date().toLocaleDateString('zh-CN', { year:'numeric', month:'long', day:'numeric', weekday:'long' })
const greeting = computed(() => {
  const h = new Date().getHours()
  if (h < 11) return '早上好'; if (h < 14) return '中午好'; if (h < 18) return '下午好'; return '晚上好'
})

const stats = ref([
  { label:'累计报修',  value:0, color:'#1E5AA8', icon:'Document' },
  { label:'进行中',    value:0, color:'#DC9B3F', icon:'Loading' },
  { label:'已完成',    value:0, color:'#0F8B6C', icon:'CircleCheck' },
  { label:'平均响应(h)',value:'-', color:'#4A7DC2', icon:'Timer' }
])
const myRecent = ref([])
const notices = ref([])
const pieRef = ref()
let pieChart = null
const PALETTE = ['#1E5AA8','#0F8B6C','#DC9B3F','#C44545','#909399']

function statusText(s) { return ['待接单','已分派','维修中','已完成','已评价','已取消'][s] || '未知' }
function statusTag(s)  { return ['warning','primary','primary','success','success','info'][s] || '' }

onMounted(async () => {
  const [my, no] = await Promise.all([
    request.get('/repair/page', { params:{ scope:'my', pageNum:1, pageSize:200 } }),
    request.get('/biz/notice/latest').catch(() => ({ data:[] }))
  ])
  const list = my.data.records || []
  stats.value[0].value = list.length
  stats.value[1].value = list.filter(o => [0,1,2].includes(o.status)).length
  stats.value[2].value = list.filter(o => o.status===3 || o.status===4).length

  // 平均响应时间(从 createTime 到 acceptTime/finishTime)
  const finished = list.filter(o => o.finishTime && o.createTime)
  if (finished.length) {
    const avg = finished.reduce((s,o) => s + (new Date(o.finishTime)-new Date(o.createTime)), 0) / finished.length
    stats.value[3].value = (avg / 1000 / 3600).toFixed(1)
  }

  myRecent.value = list
  notices.value = no.data || []

  const dist = [
    { name:'待接单', value:list.filter(o=>o.status===0||o.status===1).length },
    { name:'维修中', value:list.filter(o=>o.status===2).length },
    { name:'已完成', value:list.filter(o=>o.status===3||o.status===4).length },
    { name:'已取消', value:list.filter(o=>o.status===5).length }
  ]
  pieChart = echarts.init(pieRef.value)
  pieChart.setOption({
    color:PALETTE, tooltip:{trigger:'item'}, legend:{bottom:0},
    series:[{type:'pie', radius:['40%','65%'], data:dist, label:{formatter:'{b}\n{c}'}}]
  })
  window.addEventListener('resize', resize)
})
function resize() { pieChart && pieChart.resize() }
onBeforeUnmount(() => { window.removeEventListener('resize', resize); pieChart?.dispose() })
</script>

<style scoped>
.dashboard { padding:16px; display:flex; flex-direction:column; gap:14px; height:100%; box-sizing:border-box; overflow:auto; }
.welcome { display:flex; justify-content:space-between; align-items:center; padding:20px 24px; border-radius:10px; color:#fff; }
.welcome.tea { background:linear-gradient(135deg,#6E48AA,#9D7BD8); box-shadow:0 4px 14px rgba(110,72,170,.3); }
.hi { font-size:20px; font-weight:600; }
.tip { font-size:13px; opacity:.9; margin-top:4px; }

.stat-row { display:grid; grid-template-columns:repeat(4,1fr); gap:14px; }
.stat-card { background:#fff; border-radius:8px; padding:18px; display:flex; justify-content:space-between;
  align-items:center; border-left:4px solid; box-shadow:0 1px 4px rgba(31,45,61,.04); }
.stat-card .num { font-size:26px; font-weight:600; color:#1F2D3D; }
.stat-card .label { font-size:13px; color:#8492A6; margin-top:4px; }

.quick { display:grid; grid-template-columns:repeat(3,1fr); gap:14px; }
.q-card { background:#fff; border-radius:8px; padding:18px; cursor:pointer; transition:.2s; box-shadow:0 1px 4px rgba(31,45,61,.04); }
.q-card:hover { transform:translateY(-2px); box-shadow:0 6px 16px rgba(110,72,170,.15); }
.q-t { font-size:16px; font-weight:600; margin-top:8px; color:#1F2D3D; }
.q-d { font-size:12px; color:#8492A6; margin-top:4px; }

.main { display:grid; grid-template-columns:1fr 1fr; gap:14px; min-height:280px; }
.chart-card { background:#fff; border-radius:8px; padding:14px; box-shadow:0 1px 4px rgba(31,45,61,.04);
  display:flex; flex-direction:column; min-width:0; overflow:hidden; }
.card-title { font-weight:600; color:#1F2D3D; padding-bottom:8px; border-bottom:1px solid #EBEEF5; margin-bottom:8px;
  display:flex; justify-content:space-between; align-items:center; }
.chart { flex:1; min-height:260px; }
.notice-list { list-style:none; padding:0; margin:0; }
.notice-list li { padding:10px 4px; border-bottom:1px dashed #EBEEF5; display:flex; gap:10px; align-items:center; cursor:pointer; }
.notice-list li:hover { background:#F5F7FA; }
.notice-list .n-title { flex:1; overflow:hidden; text-overflow:ellipsis; white-space:nowrap; color:#1F2D3D; }
.notice-list .n-time { font-size:12px; color:#8492A6; }
.notice-list .empty { color:#8492A6; text-align:center; padding:30px; cursor:default; }
</style>
