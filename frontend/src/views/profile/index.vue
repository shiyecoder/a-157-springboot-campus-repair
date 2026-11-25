<template>
  <div class="page-card">
    <el-tabs v-model="tab">
      <el-tab-pane label="基本信息" name="info">
        <el-form :model="form" label-width="100px" style="max-width:520px">
          <el-form-item label="头像">
            <el-upload :action="action" :headers="headers" :show-file-list="false" :on-success="onAvatarOk" name="file" accept="image/*">
              <el-avatar :size="76" :src="avatarUrl">
                <el-icon><User /></el-icon>
              </el-avatar>
              <div style="font-size:12px;color:#8492A6;margin-top:4px;">点击更换头像</div>
            </el-upload>
          </el-form-item>
          <el-form-item label="账号">{{ user.username }}</el-form-item>
          <el-form-item label="角色">{{ user.roleName }}</el-form-item>
          <el-form-item label="姓名"><el-input v-model="form.realName" /></el-form-item>
          <el-form-item label="手机"><el-input v-model="form.phone" /></el-form-item>
          <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
          <el-form-item><el-button type="primary" @click="saveProfile">保存</el-button></el-form-item>
        </el-form>
      </el-tab-pane>
      <el-tab-pane label="修改密码" name="pwd">
        <el-form :model="pwd" label-width="100px" style="max-width:480px">
          <el-form-item label="原密码"><el-input v-model="pwd.oldPassword" type="password" show-password /></el-form-item>
          <el-form-item label="新密码"><el-input v-model="pwd.newPassword" type="password" show-password /></el-form-item>
          <el-form-item><el-button type="primary" @click="savePwd">修改</el-button></el-form-item>
        </el-form>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import { useUserStore } from '@/stores/user'
const us = useUserStore()
const tab = ref('info')
const user = computed(() => us.user || {})
const form = ref({ realName:'', phone:'', email:'' })
const pwd = ref({ oldPassword:'', newPassword:'' })
const action = '/api/auth/avatar'
const headers = computed(() => ({ Authorization: 'Bearer ' + us.token }))
const avatarUrl = computed(() => user.value.avatar ? '/api' + user.value.avatar : '')

onMounted(async () => {
  await us.fetchInfo()
  form.value = { realName: user.value.realName || '', phone: user.value.phone || '', email: user.value.email || '' }
})
async function saveProfile() {
  await request.put('/auth/profile', form.value); ElMessage.success('保存成功'); us.fetchInfo()
}
async function savePwd() {
  if (!pwd.value.oldPassword || !pwd.value.newPassword) return ElMessage.warning('请填写完整')
  await request.put('/auth/password', pwd.value); ElMessage.success('修改成功'); pwd.value = { oldPassword:'', newPassword:'' }
}
function onAvatarOk(res) {
  if (res.code === 200) { us.setAvatar(res.data.url); ElMessage.success('头像已更新') }
}
</script>
