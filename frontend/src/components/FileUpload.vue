<template>
  <div class="file-upload">
    <el-upload
      :action="action"
      :headers="headers"
      :limit="limit"
      :file-list="fileList"
      :list-type="listType"
      :on-success="onSuccess"
      :on-error="onError"
      :on-remove="onRemove"
      :on-exceed="onExceed"
      :before-upload="beforeUpload"
      :accept="accept"
      name="file"
    >
      <template v-if="listType === 'picture-card'">
        <el-icon><Plus /></el-icon>
      </template>
      <template v-else>
        <el-button type="primary" plain><el-icon><Upload /></el-icon>选择文件</el-button>
      </template>
      <template #tip>
        <div class="tip" v-if="tip">{{ tip }}</div>
      </template>
    </el-upload>
  </div>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const props = defineProps({
  modelValue: { type: [String, Array], default: () => [] },
  multiple: { type: Boolean, default: true },
  limit: { type: Number, default: 5 },
  listType: { type: String, default: 'picture-card' },  // picture-card / text
  accept: { type: String, default: 'image/*' },
  tip: { type: String, default: '' },
  maxSizeMB: { type: Number, default: 10 }
})
const emit = defineEmits(['update:modelValue', 'change'])

const us = useUserStore()
const action = '/api/file/upload'
const headers = computed(() => ({ Authorization: 'Bearer ' + us.token }))

const fileList = ref([])

watch(() => props.modelValue, (v) => {
  if (Array.isArray(v)) {
    fileList.value = v.filter(Boolean).map((url, i) => ({ name: 'image-' + i, url: url.startsWith('http') ? url : '/api' + url, response: { data: { url } } }))
  } else if (typeof v === 'string' && v) {
    fileList.value = [{ name: 'image', url: v.startsWith('http') ? v : '/api' + v, response: { data: { url: v } } }]
  } else {
    fileList.value = []
  }
}, { immediate: true })

function beforeUpload(file) {
  if (file.size / 1024 / 1024 > props.maxSizeMB) {
    ElMessage.error(`文件不能超过 ${props.maxSizeMB}MB`); return false
  }
}
function onSuccess(res, file) {
  if (res.code !== 200) { ElMessage.error(res.msg || '上传失败'); return }
  emitValue()
}
function onError() { ElMessage.error('上传失败') }
function onRemove() { emitValue() }
function onExceed() { ElMessage.warning('超出最大上传数: ' + props.limit) }
function emitValue() {
  const urls = fileList.value.map(f => f.response?.data?.url).filter(Boolean)
  if (props.multiple) emit('update:modelValue', urls)
  else emit('update:modelValue', urls[0] || '')
  emit('change', urls)
}
</script>

<style scoped>
.tip { color:#8492A6; font-size:12px; margin-top:4px; }
</style>
