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
      <div class="tag">加入我们 · 开启智慧校园</div>
      <h1>三步即享<br/>极速报修服务</h1>
      <p>注册即可使用全流程智能报修服务，问题随时记录、维修员极速响应、修复结果实时推送</p>
      <div class="steps">
        <div class="step"><div class="num">1</div><div class="info"><div class="t">提交报修</div><div class="d">填写故障信息上传图片</div></div></div>
        <div class="step"><div class="num">2</div><div class="info"><div class="t">AI智能派单</div><div class="d">自动匹配最合适的维修师傅</div></div></div>
        <div class="step"><div class="num">3</div><div class="info"><div class="t">完成评价</div><div class="d">维修结果即时推送可评价</div></div></div>
      </div>
    </div>

    <div class="form-wrap">
      <div class="form-card">
        <div class="form-header">
          <h2>创建您的账号</h2>
          <p>已有账号？<router-link to="/login">直接登录</router-link></p>
        </div>
        <el-form ref="formRef" :model="form" :rules="rules" size="large">
          <el-row :gutter="14">
            <el-col :span="12">
              <el-form-item prop="username">
                <el-input v-model="form.username" placeholder="账号 (学号/工号)">
                  <template #prefix><el-icon><User /></el-icon></template>
                </el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item prop="realName">
                <el-input v-model="form.realName" placeholder="真实姓名">
                  <template #prefix><el-icon><Avatar /></el-icon></template>
                </el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" show-password placeholder="登录密码">
              <template #prefix><el-icon><Lock /></el-icon></template>
            </el-input>
          </el-form-item>
          <el-form-item prop="confirm">
            <el-input v-model="form.confirm" type="password" show-password placeholder="确认密码">
              <template #prefix><el-icon><Lock /></el-icon></template>
            </el-input>
          </el-form-item>
          <el-row :gutter="14">
            <el-col :span="12">
              <el-form-item>
                <el-input v-model="form.phone" placeholder="手机号">
                  <template #prefix><el-icon><Phone /></el-icon></template>
                </el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item>
                <el-select v-model="form.gender" placeholder="性别" style="width:100%">
                  <el-option label="男" :value="1"/>
                  <el-option label="女" :value="2"/>
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="14">
            <el-col :span="12">
              <el-form-item>
                <el-input v-model="form.className" placeholder="班级 (学生)">
                  <template #prefix><el-icon><Collection /></el-icon></template>
                </el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item>
                <el-input v-model="form.dorm" placeholder="宿舍号">
                  <template #prefix><el-icon><HomeFilled /></el-icon></template>
                </el-input>
              </el-form-item>
            </el-col>
          </el-row>
          <el-checkbox v-model="agree" class="agree">
            我已阅读并同意 <a>《用户服务协议》</a> 与 <a>《隐私政策》</a>
          </el-checkbox>
          <el-button type="primary" :loading="loading" :disabled="!agree" class="submit-btn" @click="submit">
            <el-icon style="margin-right:6px"><Check /></el-icon>立即注册
          </el-button>
          <div class="alt"><router-link to="/login">← 返回登录</router-link></div>
        </el-form>
      </div>
      <div class="copyright">© 2025 校园智能报修系统 · 注册即享智能化运维体验</div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
const router = useRouter()
const formRef = ref()
const form = ref({ username:'', password:'', confirm:'', realName:'', phone:'', className:'', dorm:'', gender:1 })
const agree = ref(false)
const bgUrl = '/login-bg.svg'
const validateConfirm = (_r, v, cb) => {
  if (!v) return cb(new Error('请再次输入密码'))
  if (v !== form.value.password) return cb(new Error('两次密码不一致'))
  cb()
}
const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }, { min: 6, message: '至少 6 位', trigger: 'blur' }],
  confirm: [{ required: true, validator: validateConfirm, trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }]
}
const loading = ref(false)
async function submit() {
  await formRef.value.validate()
  loading.value = true
  try {
    const { confirm, ...payload } = form.value
    await request.post('/auth/register', payload)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } finally { loading.value = false }
}
</script>

<style scoped lang="scss">
.auth-page {
  position: relative; min-height: 100vh; width: 100%; overflow: hidden;
  display: grid; grid-template-columns: 1fr 520px;
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
}
.bg { position: absolute; inset: 0; background-size: cover; background-position: center; z-index: 0; }
.bg-overlay {
  position: absolute; inset: 0; z-index: 1;
  background: linear-gradient(115deg, rgba(11,47,94,.6) 0%, rgba(30,90,168,.25) 55%, rgba(11,47,94,.7) 100%);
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
    font-size: 48px; line-height: 1.2; margin: 0 0 22px;
    font-weight: 800; letter-spacing: 2px;
    text-shadow: 0 4px 20px rgba(0,0,0,.3);
  }
  p { font-size: 16px; line-height: 1.8; opacity: .85; max-width: 520px; margin: 0 0 36px; }
  .steps { display: flex; flex-direction: column; gap: 16px; }
  .step {
    display: flex; align-items: center; gap: 16px;
    padding: 14px 18px; border-radius: 12px;
    background: rgba(255,255,255,.08); backdrop-filter: blur(6px);
    border: 1px solid rgba(255,255,255,.14);
  }
  .num {
    width: 38px; height: 38px; border-radius: 10px;
    background: linear-gradient(135deg,#5BA8FF,#1E5AA8);
    display: flex; align-items: center; justify-content: center;
    font-weight: 700; font-size: 16px;
  }
  .info .t { font-size: 15px; font-weight: 600; }
  .info .d { font-size: 12px; opacity: .75; margin-top: 2px; }
}
.form-wrap {
  position: relative; z-index: 3;
  display: flex; flex-direction: column; justify-content: center; align-items: center;
  padding: 24px;
}
.form-card {
  width: 100%; max-width: 460px; padding: 32px 32px 24px;
  background: rgba(255,255,255,.96);
  backdrop-filter: blur(18px);
  border: 1px solid rgba(255,255,255,.5);
  border-radius: 18px;
  box-shadow: 0 25px 60px rgba(11,31,61,.45);
  max-height: 92vh; overflow-y: auto;
}
.form-header { margin-bottom: 22px;
  h2 { margin: 0 0 6px; font-size: 22px; color: #0E2A52; font-weight: 700; }
  p { margin: 0; font-size: 13px; color: #6B7B8C;
    a { color: #1E5AA8; font-weight: 600; margin-left: 4px; }
  }
}
:deep(.el-input__wrapper),
:deep(.el-select .el-select__wrapper) {
  height: 44px; border-radius: 10px; padding: 0 14px;
  background: #F4F7FB; box-shadow: none !important;
}
:deep(.el-input__wrapper:hover) { background: #EAF1FA; }
:deep(.el-input__wrapper.is-focus) { background: #fff; box-shadow: 0 0 0 2px #1E5AA8 inset !important; }
:deep(.el-form-item) { margin-bottom: 14px; }
.agree { margin: 4px 0 16px; font-size: 12px; color: #6B7B8C;
  a { color: #1E5AA8; cursor: pointer; }
}
.submit-btn {
  width: 100%; height: 46px; font-size: 15px; font-weight: 600;
  border-radius: 10px; letter-spacing: 4px;
  background: linear-gradient(135deg,#1E5AA8,#2C7BC9);
  border: none; box-shadow: 0 10px 24px rgba(30,90,168,.4);
}
.submit-btn:hover { transform: translateY(-1px); box-shadow: 0 14px 30px rgba(30,90,168,.5); }
.alt { text-align: center; margin-top: 14px; font-size: 13px;
  a { color: #1E5AA8; font-weight: 600; }
}
.copyright { margin-top: 18px; color: rgba(255,255,255,.7); font-size: 12px; letter-spacing: 1px; }

@media (max-width: 1100px) {
  .auth-page { grid-template-columns: 1fr; }
  .hero { display: none; }
}
</style>
