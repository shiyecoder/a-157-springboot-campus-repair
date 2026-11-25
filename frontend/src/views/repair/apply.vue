<template>
  <div class="page-card">
    <h3 class="card-title">提交报修</h3>
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" style="max-width:760px">
      <el-form-item label="标题" prop="title"><el-input v-model="form.title" placeholder="例如：宿舍灯不亮" /></el-form-item>
      <el-form-item label="楼宇" prop="buildingId">
        <el-select v-model="form.buildingId" placeholder="选择楼宇" style="width:300px">
          <el-option v-for="b in buildings" :key="b.id" :label="b.name" :value="b.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="房间" prop="room"><el-input v-model="form.room" style="width:200px" /></el-form-item>
      <el-form-item label="故障类型" prop="faultTypeId">
        <el-cascader v-model="cascade" :options="faultTree" :props="{value:'id',label:'name',children:'children',checkStrictly:false}" @change="cascadeChange" style="width:300px" placeholder="一级 / 二级" />
      </el-form-item>
      <el-form-item label="紧急程度">
        <el-radio-group v-model="form.urgency">
          <el-radio :label="1">普通</el-radio><el-radio :label="2">紧急</el-radio><el-radio :label="3">非常紧急</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="详细描述" prop="description">
        <el-input v-model="form.description" type="textarea" rows="3" @blur="aiText" />
        <span v-if="form.aiRecognized" style="color:#0F8B6C;font-size:12px;">AI识别：{{ form.aiRecognized }}</span>
      </el-form-item>
      <el-form-item label="上传图片">
        <FileUpload v-model="form.images" :limit="5" />
        <div style="font-size:12px;color:#8492A6">上传图片后将自动 AI 识别</div>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="loading" @click="submit">提交</el-button>
        <el-button @click="$router.push('/repair/my')">返回</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import FileUpload from '@/components/FileUpload.vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const formRef = ref()
const form = ref({ title:'', buildingId:null, room:'', faultTypeId:null, description:'', urgency:1, images:[], aiRecognized:'' })
const cascade = ref([])
const rules = {
  title: [{ required: true, message: '必填' }],
  buildingId: [{ required: true, message: '必选' }],
  room: [{ required: true, message: '必填' }],
  faultTypeId: [{ required: true, message: '必选' }],
  description: [{ required: true, message: '必填' }]
}
const buildings = ref([]); const faultTree = ref([])
const loading = ref(false)

onMounted(async () => {
  const b = await request.get('/biz/building/list'); buildings.value = b.data
  const f = await request.get('/biz/fault/list'); faultTree.value = f.data
})

function cascadeChange(val) {
  if (val && val.length) form.value.faultTypeId = val[val.length-1]
}

watch(() => form.value.images, async (imgs) => {
  if (imgs && imgs.length) {
    const r = await request.post('/repair/ai/image', { url: imgs[imgs.length-1] })
    form.value.aiRecognized = r.data.result
  }
}, { deep: true })

async function aiText() {
  if (!form.value.description) return
  const r = await request.post('/repair/ai/text', { text: form.value.description })
  if (r.data.result && !form.value.aiRecognized) form.value.aiRecognized = r.data.result
}

async function submit() {
  await formRef.value.validate()
  loading.value = true
  try {
    await request.post('/repair', form.value)
    ElMessage.success('提交成功')
    router.push('/repair/my')
  } finally { loading.value = false }
}
</script>
