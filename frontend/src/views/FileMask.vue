<template>
  <div class="file-mask">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span style="font-weight: 600">文件批量脱敏</span>
        </div>
      </template>

      <div class="upload-section">
        <el-upload
          ref="uploadRef"
          drag
          :auto-upload="false"
          :limit="1"
          :on-change="handleFileChange"
          :on-exceed="handleExceed"
          accept=".txt,.json,.csv,.xlsx,.xls"
        >
          <el-icon :size="48" color="#C0C4CC"><UploadFilled /></el-icon>
          <div class="el-upload__text">拖拽文件到此处，或<em>点击上传</em></div>
          <template #tip>
            <div class="el-upload__tip">支持 TXT / JSON / CSV / XLSX / XLS 文件，单文件最大 50MB</div>
          </template>
        </el-upload>
      </div>

      <div class="action-bar">
        <el-select v-model="strategy" placeholder="选择脱敏策略" style="width: 180px; margin-right: 16px">
          <el-option label="默认策略" value="" />
          <el-option label="掩码脱敏" value="MASK" />
          <el-option label="全替换脱敏" value="FULL_REPLACE" />
          <el-option label="哈希脱敏" value="HASH" />
          <el-option label="随机仿真脱敏" value="RANDOM_SIM" />
        </el-select>
        <el-button type="primary" :loading="loading" :disabled="!selectedFile" @click="handleMask">
          <el-icon><Lock /></el-icon> 开始脱敏
        </el-button>
        <el-button type="success" :disabled="!downloadUrl" @click="handleDownload">
          <el-icon><Download /></el-icon> 下载结果
        </el-button>
      </div>

      <div v-if="resultInfo" class="result-info">
        <el-descriptions :column="3" border size="small">
          <el-descriptions-item label="原文件名">{{ resultInfo.fileName }}</el-descriptions-item>
          <el-descriptions-item label="文件类型">{{ resultInfo.dataType }}</el-descriptions-item>
          <el-descriptions-item label="脱敏策略">{{ strategyLabel(resultInfo.strategy) }}</el-descriptions-item>
          <el-descriptions-item label="处理耗时">{{ resultInfo.costTime }} ms</el-descriptions-item>
          <el-descriptions-item label="处理状态">
            <el-tag type="success" size="small">已完成</el-tag>
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { maskApi } from '../api'
import axios from 'axios'

const uploadRef = ref(null)
const selectedFile = ref(null)
const strategy = ref('')
const loading = ref(false)
const downloadUrl = ref(null)
const downloadName = ref('')
const resultInfo = ref(null)

const strategyLabel = (type) => {
  const map = { MASK: '掩码脱敏', FULL_REPLACE: '全替换', HASH: '哈希脱敏', RANDOM_SIM: '随机仿真', DEFAULT: '默认策略' }
  return map[type] || type
}

const handleFileChange = (file) => {
  selectedFile.value = file.raw
  downloadUrl.value = null
  resultInfo.value = null
}

const handleExceed = () => {
  ElMessage.warning('只能上传一个文件，请先移除已选文件')
}

const handleMask = async () => {
  if (!selectedFile.value) {
    ElMessage.warning('请先选择文件')
    return
  }
  loading.value = true
  resultInfo.value = null
  downloadUrl.value = null
  try {
    const formData = new FormData()
    formData.append('file', selectedFile.value)
    if (strategy.value) {
      formData.append('strategy', strategy.value)
    }
    const response = await axios.post(maskApi.fileUrl, formData, {
      responseType: 'blob',
      timeout: 120000
    })
    const blob = new Blob([response.data])
    downloadUrl.value = URL.createObjectURL(blob)
    const disposition = response.headers['content-disposition']
    if (disposition) {
      const match = disposition.match(/filename=(.+)/)
      if (match) {
        downloadName.value = decodeURIComponent(match[1])
      }
    }
    if (!downloadName.value) {
      downloadName.value = 'masked_' + (selectedFile.value.name || 'file')
    }
    resultInfo.value = {
      fileName: selectedFile.value.name,
      dataType: selectedFile.value.name?.split('.').pop()?.toUpperCase() || 'TXT',
      strategy: strategy.value || 'DEFAULT',
      costTime: '—'
    }
    ElMessage.success('文件脱敏完成，可点击下载')
  } catch (e) {
    ElMessage.error('文件脱敏失败：' + (e.message || '未知错误'))
  }
  loading.value = false
}

const handleDownload = () => {
  if (!downloadUrl.value) return
  const a = document.createElement('a')
  a.href = downloadUrl.value
  a.download = downloadName.value
  a.click()
  URL.revokeObjectURL(downloadUrl.value)
}
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.upload-section {
  max-width: 600px;
  margin: 0 auto 24px;
}
.action-bar {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 20px;
}
.result-info {
  margin-top: 16px;
}
</style>
