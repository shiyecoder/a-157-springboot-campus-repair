<template>
  <div class="auth-page">
    <div class="bg" :style="{ backgroundImage: `url(${bgUrl})` }"></div>
    <div class="bg-overlay"></div>

    <div class="brand-bar">
      <div class="logo"><el-icon size="22" color="#fff"><Tools /></el-icon></div>
      <div class="brand-text">
        <div class="title">校园智能报修系统</div>
        <div class="subtitle">AI Campus Repair · 智慧校园 智能运维</div>
      </div>
    </div>

    <div class="hero">
      <div class="tag">AI · 智能派单 · 实时跟踪</div>
      <h1>报修一键直达<br/>故障智能派发</h1>
      <p>融合 AI 大模型，自动识别故障类型、自动匹配最佳维修师傅，让校园生活无忧</p>
      <div class="features">
        <div class="feat"><span class="dot dot1"></span>智能识别 7 大故障类型</div>
        <div class="feat"><span class="dot dot2"></span>自动派单 平均响应 &lt; 5 分钟</div>
        <div class="feat"><span class="dot dot3"></span>全程跟踪 满意度评价闭环</div>
      </div>
    </div>

    <div class="form-wrap">
      <div class="form-card">
        <div class="form-header">
          <h2>欢迎回来 👋</h2>
          <p>登录后体验智能化报修服务</p>
        </div>
        <el-form ref="formRef" :model="form" :rules="rules" @keyup.enter="submit" size="large">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="账号 (学号 / 工号 / admin)">
              <template #prefix><el-icon><User /></el-icon></template>
            </el-input>
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="密码" show-password>
              <template #prefix><el-icon><Lock /></el-icon></template>
            </el-input>
          </el-form-item>
          <div class="row-extra">
            <el-checkbox v-model="remember">记住我</el-checkbox>
            <a class="forget">忘记密码？</a>
          </div>
          <el-button type="primary" :loading="loading" class="submit-btn" @click="submit">
            <el-icon style="margin-right:6px"><Right /></el-icon>登 录
          </el-button>
          <div class="alt">
            还没有账号？<router-link to="/register">立即注册</router-link>
          </div>
          <div class="demo">
            <div class="demo-title">演示账号 (点击自动填充)</div>
            <div class="demo-list">
              <span @click="fill('admin')">admin / 管理员</span>
              <span @click="fill('worker01')">worker01 / 维修员</span>
              <span @click="fill('teacher01')">teacher01 / 教师</span>
              <span @click="fill('2024001')">2024001 / 学生</span>
            </div>
            <div class="demo-pwd">统一密码：123456</div>
          </div>
        </el-form>
      </div>
      <div class="copyright">© 2025 校园智能报修系统 · Powered by Vue3 + Spring Boot + AI</div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const us = useUserStore()
const formRef = ref()
const form = ref({ username: 'admin', password: '123456' })
const remember = ref(true)
const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}
const loading = ref(false)
const bgUrl = '/login-bg.svg'

function fill(u) { form.value.username = u; form.value.password = '123456' }

async function submit() {
  await formRef.value.validate()
  loading.value = true
  try {
    await us.login(form.value)
    ElMessage.success('登录成功，欢迎回来！')
    router.push('/')
  } finally { loading.value = false }
}
</script>

<style scoped lang="scss">
.auth-page {
  position: relative; min-height: 100vh; width: 100%; overflow: hidden;
  display: grid; grid-template-columns: 1fr 460px;
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
}
.bg { position: absolute; inset: 0; background-size: cover; background-position: center; z-index: 0; }
.bg-overlay {
  position: absolute; inset: 0; z-index: 1;
  background: linear-gradient(115deg, rgba(11,47,94,.55) 0%, rgba(30,90,168,.25) 55%, rgba(11,47,94,.7) 100%);
}
.brand-bar {
  position: absolute; top: 28px; left: 36px; z-index: 5;
  display: flex; align-items: center; gap: 12px; color: #fff;
  .logo {
    width: 44px; height: 44px; border-radius: 12px;
    background: linear-gradient(135deg,#1E5AA8,#5BA8FF);
    display: flex; align-items: center; justify-content: center;
    box-shadow: 0 8px 24px rgba(30,90,168,.55);
  }
  .title { font-size: 18px; font-weight: 700; letter-spacing: 1px; }
  .subtitle { font-size: 12px; opacity: .75; margin-top: 2px; }
}
.hero {
  position: relative; z-index: 3; align-self: center;
  padding: 0 80px; color: #fff; max-width: 720px; margin-left: 60px;
  .tag {
    display: inline-block; padding: 6px 14px; border-radius: 20px;
    background: rgba(255,255,255,.12); backdrop-filter: blur(8px);
    border: 1px solid rgba(255,255,255,.22);
    font-size: 12px; letter-spacing: 1px; margin-bottom: 28px;
  }
  h1 {
    font-size: 52px; line-height: 1.2; margin: 0 0 22px;
    font-weight: 800; letter-spacing: 2px;
    text-shadow: 0 4px 20px rgba(0,0,0,.3);
  }
  p { font-size: 16px; line-height: 1.8; opacity: .85; max-width: 520px; margin: 0 0 36px; }
  .features { display: flex; flex-direction: column; gap: 14px; }
  .feat {
    font-size: 14px; opacity: .9; display: flex; align-items: center; gap: 12px;
    .dot { width: 8px; height: 8px; border-radius: 50%; box-shadow: 0 0 0 4px rgba(255,255,255,.12); }
    .dot1 { background: #7CC4FF; } .dot2 { background: #FFD66B; } .dot3 { background: #50E3A4; }
  }
}
.form-wrap {
  position: relative; z-index: 3;
  display: flex; flex-direction: column; justify-content: center; align-items: center;
  padding: 24px;
}
.form-card {
  width: 100%; max-width: 400px; padding: 38px 36px 28px;
  background: rgba(255,255,255,.96);
  backdrop-filter: blur(18px);
  border: 1px solid rgba(255,255,255,.5);
  border-radius: 18px;
  box-shadow: 0 25px 60px rgba(11,31,61,.45);
}
.form-header { margin-bottom: 26px;
  h2 { margin: 0 0 6px; font-size: 24px; color: #0E2A52; font-weight: 700; }
  p { margin: 0; font-size: 13px; color: #6B7B8C; }
}
:deep(.el-input__wrapper) {
  height: 46px; border-radius: 10px; padding: 0 14px;
  background: #F4F7FB; box-shadow: none !important; transition: all .2s;
}
:deep(.el-input__wrapper:hover) { background: #EAF1FA; }
:deep(.el-input__wrapper.is-focus) { background: #fff; box-shadow: 0 0 0 2px #1E5AA8 inset !important; }
:deep(.el-form-item) { margin-bottom: 18px; }
.row-extra {
  display: flex; align-items: center; justify-content: space-between;
  margin: 6px 0 18px; font-size: 13px;
  .forget { color: #1E5AA8; cursor: pointer; }
  .forget:hover { text-decoration: underline; }
}
.submit-btn {
  width: 100%; height: 48px; font-size: 15px; font-weight: 600;
  border-radius: 10px; letter-spacing: 4px;
  background: linear-gradient(135deg,#1E5AA8,#2C7BC9);
  border: none; box-shadow: 0 10px 24px rgba(30,90,168,.4);
  transition: all .25s;
}
.submit-btn:hover { transform: translateY(-1px); box-shadow: 0 14px 30px rgba(30,90,168,.5); }
.alt {
  text-align: center; margin-top: 16px; font-size: 13px; color: #6B7B8C;
  a { color: #1E5AA8; font-weight: 600; margin-left: 4px; }
}
.demo {
  margin-top: 22px; padding: 14px 14px 12px; border-radius: 10px;
  background: linear-gradient(135deg, #F0F6FF, #EAFCF3);
  border: 1px dashed #BFD7F0;
  .demo-title { font-size: 12px; color: #1E5AA8; font-weight: 600; margin-bottom: 8px; letter-spacing: 1px; }
  .demo-list { display: flex; flex-wrap: wrap; gap: 8px;
    span {
      cursor: pointer; padding: 4px 10px; font-size: 12px;
      background: #fff; border: 1px solid #DCE7F5; border-radius: 14px; color: #1E5AA8;
      transition: all .2s;
    }
    span:hover { background: #1E5AA8; color: #fff; border-color: #1E5AA8; }
  }
  .demo-pwd { margin-top: 8px; font-size: 11px; color: #6B7B8C; }
}
.copyright { margin-top: 18px; color: rgba(255,255,255,.7); font-size: 12px; letter-spacing: 1px; }

@media (max-width: 1100px) {
  .auth-page { grid-template-columns: 1fr; }
  .hero { display: none; }
}
</style>
