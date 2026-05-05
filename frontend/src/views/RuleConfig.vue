<template>
  <div class="rule-config">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span style="font-weight: 600">脱敏规则管理</span>
          <el-button type="primary" @click="openDialog(null)">
            <el-icon><Plus /></el-icon> 新增规则
          </el-button>
        </div>
      </template>

      <el-table :data="rules" stripe border size="default">
        <el-table-column prop="sortNum" label="序号" width="70" align="center" />
        <el-table-column prop="ruleName" label="敏感类型" width="140" />
        <el-table-column prop="regexPattern" label="正则表达式" min-width="280" show-overflow-tooltip />
        <el-table-column prop="maskStrategy" label="默认策略" width="120" align="center">
          <template #default="{ row }">
            <el-tag size="small">{{ strategyLabel(row.maskStrategy) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isEnable" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.isEnable"
              :active-value="1"
              :inactive-value="0"
              @change="toggleStatus(row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" align="center">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openDialog(row)">编辑</el-button>
            <el-popconfirm title="确认删除该规则？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button type="danger" link size="small">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="editingRule ? '编辑规则' : '新增规则'"
      width="520px"
      destroy-on-close
    >
      <el-form :model="form" label-width="100px" :rules="formRules" ref="formRef">
        <el-form-item label="敏感类型" prop="ruleName">
          <el-input v-model="form.ruleName" placeholder="如：手机号" />
        </el-form-item>
        <el-form-item label="正则表达式" prop="regexPattern">
          <el-input v-model="form.regexPattern" placeholder="如：1[3-9]\d{9}" />
        </el-form-item>
        <el-form-item label="默认策略" prop="maskStrategy">
          <el-select v-model="form.maskStrategy" style="width: 100%">
            <el-option label="掩码脱敏" value="MASK" />
            <el-option label="全替换脱敏" value="FULL_REPLACE" />
            <el-option label="哈希脱敏" value="HASH" />
            <el-option label="随机仿真脱敏" value="RANDOM_SIM" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序序号">
          <el-input-number v-model="form.sortNum" :min="0" :max="999" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { ruleApi } from '../api'

const rules = ref([])
const dialogVisible = ref(false)
const editingRule = ref(null)
const formRef = ref(null)

const form = reactive({
  id: null,
  ruleName: '',
  regexPattern: '',
  maskStrategy: 'MASK',
  sortNum: 0
})

const formRules = {
  ruleName: [{ required: true, message: '请输入敏感类型', trigger: 'blur' }],
  regexPattern: [{ required: true, message: '请输入正则表达式', trigger: 'blur' }],
  maskStrategy: [{ required: true, message: '请选择默认策略', trigger: 'change' }]
}

const strategyLabel = (type) => {
  const map = { MASK: '掩码脱敏', FULL_REPLACE: '全替换', HASH: '哈希脱敏', RANDOM_SIM: '随机仿真' }
  return map[type] || type
}

const loadRules = async () => {
  const res = await ruleApi.list()
  rules.value = res.data || []
}

const openDialog = (row) => {
  editingRule.value = row
  if (row) {
    Object.assign(form, {
      id: row.id,
      ruleName: row.ruleName,
      regexPattern: row.regexPattern,
      maskStrategy: row.maskStrategy,
      sortNum: row.sortNum
    })
  } else {
    Object.assign(form, { id: null, ruleName: '', regexPattern: '', maskStrategy: 'MASK', sortNum: 0 })
  }
  dialogVisible.value = true
}

const handleSave = async () => {
  try {
    await formRef.value.validate()
    await ruleApi.save({ ...form, isEnable: 1 })
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadRules()
  } catch (e) { /* validation failed */ }
}

const toggleStatus = async (row) => {
  await ruleApi.updateStatus(row.id, row.isEnable)
  ElMessage.success('状态已更新')
}

const handleDelete = async (id) => {
  await ruleApi.delete(id)
  ElMessage.success('删除成功')
  loadRules()
}

onMounted(loadRules)
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
