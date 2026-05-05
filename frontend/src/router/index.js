import { createRouter, createWebHistory } from 'vue-router'
import MainLayout from '../layout/MainLayout.vue'

const routes = [
  {
    path: '/',
    component: MainLayout,
    redirect: '/home',
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('../views/Home.vue'),
        meta: { title: '首页概览' }
      },
      {
        path: 'rule',
        name: 'RuleConfig',
        component: () => import('../views/RuleConfig.vue'),
        meta: { title: '规则配置' }
      },
      {
        path: 'text-mask',
        name: 'TextMask',
        component: () => import('../views/TextMask.vue'),
        meta: { title: '文本脱敏' }
      },
      {
        path: 'file-mask',
        name: 'FileMask',
        component: () => import('../views/FileMask.vue'),
        meta: { title: '文件脱敏' }
      },
      {
        path: 'log',
        name: 'OperationLog',
        component: () => import('../views/OperationLog.vue'),
        meta: { title: '操作日志' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
