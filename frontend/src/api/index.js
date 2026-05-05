import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '/api',
  timeout: 60000
})

request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      ElMessage.error(res.msg || '请求失败')
      return Promise.reject(new Error(res.msg))
    }
    return res
  },
  error => {
    ElMessage.error(error.message || '网络异常')
    return Promise.reject(error)
  }
)

export const ruleApi = {
  list: () => request.get('/rule/list'),
  save: (data) => request.post('/rule/save', data),
  updateStatus: (id, isEnable) => request.put('/rule/status', null, { params: { id, isEnable } }),
  delete: (id) => request.delete('/rule/delete', { params: { id } })
}

export const maskApi = {
  text: (data) => request.post('/mask/text', data),
  fileUrl: '/api/mask/file'
}

export const logApi = {
  list: (params) => request.get('/log/list', { params }),
  exportUrl: '/api/log/export'
}

export default request
