<template>
  <div class="operation-log">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span style="font-weight: 600">脱敏操作日志</span>
          <div class="header-actions">
            <el-date-picker
              v-model="dateRange"
              type="datetimerange"
              range-separator="至"
              start-placeholder="开始时间"
              end-placeholder="结束时间"
              value-format="YYYY-MM-DD HH:mm:ss"
              style="margin-right: 12px"
            />
            <el-button type="primary" @click="loadLogs">
              <el-icon><Search /></el-icon> 查询
            </el-button>
            <el-button type="success" @click="handleExport">
              <el-icon><Download /></el-icon> 导出
            </el-button>
          </div>
        </div>
      </template>

      <el-table :data="logs" stripe border size="default">
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="fileName" label="文件名/来源" min-width="160" show-overflow-tooltip />
        <el-table-column prop="dataType" label="数据类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag size="small" :type="dataTypeTag(row.dataType)">{{ row.dataType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="handleStrategy" label="脱敏策略" width="120" align="center">
          <template #default="{ row }">
            {{ strategyLabel(row.handleStrategy) }}
          </template>
        </el-table-column>
        <el-table-column prop="handleTime" label="处理时间" width="180" align="center" />
        <el-table-column prop="costTime" label="耗时(ms)" width="100" align="center" />
        <el-table-column prop="operatorIp" label="操作IP" width="140" align="center" />
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadLogs"
          @current-change="loadLogs"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { logApi } from '../api'

const logs = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const dateRange = ref(null)

const dataTypeTag = (type) => {
  const map = { text: '', json: 'success', csv: 'warning' }
  return map[type] || 'info'
}

const strategyLabel = (type) => {
  const map = { MASK: '掩码脱敏', FULL_REPLACE: '全替换', HASH: '哈希脱敏', RANDOM_SIM: '随机仿真', DEFAULT: '默认策略' }
  return map[type] || type
}

const loadLogs = async () => {
  const params = { page: page.value, size: size.value }
  if (dateRange.value && dateRange.value.length === 2) {
    params.startTime = dateRange.value[0]
    params.endTime = dateRange.value[1]
  }
  const res = await logApi.list(params)
  logs.value = res.data?.records || []
  total.value = res.data?.total || 0
}

const handleExport = () => {
  window.open(logApi.exportUrl, '_blank')
}

onMounted(loadLogs)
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
.pagination {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
