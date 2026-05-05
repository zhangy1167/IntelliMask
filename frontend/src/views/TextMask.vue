<template>
  <div class="text-mask">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span style="font-weight: 600">在线文本脱敏</span>
          <div class="header-actions">
            <el-select v-model="strategy" placeholder="选择脱敏策略" style="width: 160px; margin-right: 12px">
              <el-option label="默认策略" value="" />
              <el-option label="掩码脱敏" value="MASK" />
              <el-option label="全替换脱敏" value="FULL_REPLACE" />
              <el-option label="哈希脱敏" value="HASH" />
              <el-option label="随机仿真脱敏" value="RANDOM_SIM" />
            </el-select>
            <el-button type="primary" :loading="loading" @click="handleMask">
              <el-icon><Lock /></el-icon> 一键脱敏
            </el-button>
          </div>
        </div>
      </template>

      <div class="mask-container">
        <div class="panel">
          <div class="panel-title">原始文本</div>
          <el-input
            v-model="inputText"
            type="textarea"
            :rows="16"
            placeholder="请输入或粘贴需要脱敏的文本内容，例如：&#10;张三，手机号13812345678，身份证号110101199001011234，银行卡6222021234567890123"
          />
        </div>
        <div class="panel-divider">
          <el-icon :size="24" color="#409EFF"><Right /></el-icon>
        </div>
        <div class="panel">
          <div class="panel-title">
            脱敏结果
            <el-button v-if="outputText" type="success" link size="small" @click="copyResult">
              <el-icon><CopyDocument /></el-icon> 复制
            </el-button>
          </div>
          <el-input
            v-model="outputText"
            type="textarea"
            :rows="16"
            readonly
            placeholder="脱敏结果将在此显示..."
          />
        </div>
      </div>
    </el-card>

    <el-card shadow="hover" style="margin-top: 20px">
      <template #header>
        <span style="font-weight: 600">示例数据</span>
      </template>
      <div class="examples">
        <el-button
          v-for="(ex, i) in examples"
          :key="i"
          @click="inputText = ex.text"
          size="small"
        >
          {{ ex.label }}
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { maskApi } from '../api'

const inputText = ref('')
const outputText = ref('')
const strategy = ref('')
const loading = ref(false)

const examples = [
  {
    label: '个人信息',
    text: '客户姓名：张三丰，手机号：13812345678，身份证号：110101199001011234，银行卡号：6222021234567890123，邮箱：zhangsan@example.com'
  },
  {
    label: '业务报表',
    text: '李四，手机号13987654321，身份证号320102198505062345，开户行工商银行，卡号6217001234567890123，地址广东省深圳市南山区'
  },
  {
    label: 'JSON数据',
    text: '{"name":"王五","phone":"13611112222","idCard":"440106199203033456","bankCard":"6225881234567890","email":"wangwu@test.cn","address":"浙江省杭州市西湖区"}'
  }
]

const handleMask = async () => {
  if (!inputText.value.trim()) {
    ElMessage.warning('请输入需要脱敏的文本')
    return
  }
  loading.value = true
  try {
    const res = await maskApi.text({ text: inputText.value, strategy: strategy.value || null })
    outputText.value = res.data
    ElMessage.success('脱敏完成')
  } catch (e) { /* handled by interceptor */ }
  loading.value = false
}

const copyResult = async () => {
  try {
    await navigator.clipboard.writeText(outputText.value)
    ElMessage.success('已复制到剪贴板')
  } catch (e) {
    ElMessage.error('复制失败')
  }
}
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.header-actions {
  display: flex;
  align-items: center;
}
.mask-container {
  display: flex;
  gap: 16px;
  align-items: stretch;
}
.panel {
  flex: 1;
}
.panel-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.panel-divider {
  display: flex;
  align-items: center;
  padding-top: 30px;
}
.examples {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}
</style>
