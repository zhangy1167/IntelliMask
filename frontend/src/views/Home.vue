<template>
  <div class="home">
    <div class="hero">
      <div class="hero-content">
        <h1>智隐 AI 敏感数据脱敏系统</h1>
        <p>银行级数据安全防护，智能识别、精准脱敏、合规共享</p>
      </div>
    </div>

    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: #409EFF"><Setting /></div>
          <div class="stat-info">
            <div class="stat-value">{{ ruleCount }}</div>
            <div class="stat-label">脱敏规则</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: #67C23A"><Check /></div>
          <div class="stat-info">
            <div class="stat-value">{{ enabledCount }}</div>
            <div class="stat-label">已启用规则</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: #E6A23C"><Document /></div>
          <div class="stat-info">
            <div class="stat-value">{{ logCount }}</div>
            <div class="stat-label">脱敏操作</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: #F56C6C"><Lock /></div>
          <div class="stat-info">
            <div class="stat-value">4</div>
            <div class="stat-label">脱敏算法</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <span style="font-weight: 600">快速入口</span>
          </template>
          <div class="quick-links">
            <el-button type="primary" size="large" @click="$router.push('/text-mask')">
              <el-icon><EditPen /></el-icon> 在线文本脱敏
            </el-button>
            <el-button type="success" size="large" @click="$router.push('/file-mask')">
              <el-icon><Upload /></el-icon> 文件批量脱敏
            </el-button>
            <el-button type="warning" size="large" @click="$router.push('/rule')">
              <el-icon><Setting /></el-icon> 规则配置管理
            </el-button>
            <el-button type="info" size="large" @click="$router.push('/log')">
              <el-icon><Document /></el-icon> 操作日志查询
            </el-button>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <span style="font-weight: 600">支持的脱敏算法</span>
          </template>
          <el-table :data="strategies" stripe size="small">
            <el-table-column prop="name" label="算法名称" />
            <el-table-column prop="desc" label="说明" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <span style="font-weight: 600">内置敏感类型识别</span>
          </template>
          <el-table :data="rules" stripe size="small">
            <el-table-column prop="ruleName" label="敏感类型" width="160" />
            <el-table-column prop="regexPattern" label="正则表达式" />
            <el-table-column prop="maskStrategy" label="默认策略" width="120" />
            <el-table-column prop="isEnable" label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="row.isEnable === 1 ? 'success' : 'info'" size="small">
                  {{ row.isEnable === 1 ? '启用' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ruleApi, logApi } from '../api'

const rules = ref([])
const ruleCount = ref(0)
const enabledCount = ref(0)
const logCount = ref(0)

const strategies = [
  { name: '掩码脱敏', desc: '保留首尾字符，中间用星号遮挡，如 138****1234' },
  { name: '全替换脱敏', desc: '整串替换为 ****，完全隐藏原始信息' },
  { name: '哈希脱敏', desc: 'SHA256 不可逆加密，适用于数据关联场景' },
  { name: '随机仿真脱敏', desc: '生成同格式随机合法数据，保持数据形态' }
]

onMounted(async () => {
  try {
    const res = await ruleApi.list()
    rules.value = res.data || []
    ruleCount.value = rules.value.length
    enabledCount.value = rules.value.filter(r => r.isEnable === 1).length
  } catch (e) { /* ignore */ }
  try {
    const res = await logApi.list({ page: 1, size: 1 })
    logCount.value = res.data?.total || 0
  } catch (e) { /* ignore */ }
})
</script>

<style scoped>
.hero {
  background: linear-gradient(135deg, #1d1e2c 0%, #2d3a5c 100%);
  border-radius: 8px;
  padding: 40px;
  margin-bottom: 20px;
  color: #fff;
}
.hero h1 {
  margin: 0 0 10px;
  font-size: 28px;
  letter-spacing: 2px;
}
.hero p {
  margin: 0;
  font-size: 15px;
  color: rgba(255,255,255,0.7);
}
.stat-card {
  display: flex;
  align-items: center;
}
.stat-card :deep(.el-card__body) {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
}
.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 24px;
  flex-shrink: 0;
}
.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
}
.stat-label {
  font-size: 13px;
  color: #909399;
  margin-top: 2px;
}
.quick-links {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}
.quick-links .el-button {
  width: 100%;
  height: 48px;
}
</style>
