<template>
  <el-container style="height: 100vh">
    <el-aside width="220px" class="aside">
      <div class="logo">
        <el-icon :size="28" color="#409EFF"><Lock /></el-icon>
        <span class="logo-text">智隐 AI</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        class="side-menu"
        background-color="#1d1e2c"
        text-color="#a0a4b8"
        active-text-color="#409EFF"
        router
      >
        <el-menu-item index="/home">
          <el-icon><DataAnalysis /></el-icon>
          <span>首页概览</span>
        </el-menu-item>
        <el-menu-item index="/rule">
          <el-icon><Setting /></el-icon>
          <span>规则配置</span>
        </el-menu-item>
        <el-menu-item index="/text-mask">
          <el-icon><EditPen /></el-icon>
          <span>文本脱敏</span>
        </el-menu-item>
        <el-menu-item index="/file-mask">
          <el-icon><Upload /></el-icon>
          <span>文件脱敏</span>
        </el-menu-item>
        <el-menu-item index="/log">
          <el-icon><Document /></el-icon>
          <span>操作日志</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <span class="header-title">{{ currentTitle }}</span>
        <span class="header-sub">敏感数据脱敏系统 v1.0</span>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const activeMenu = computed(() => route.path)
const currentTitle = computed(() => route.meta.title || '智隐AI')
</script>

<style scoped>
.aside {
  background: #1d1e2c;
  overflow: hidden;
}
.logo {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  height: 60px;
  border-bottom: 1px solid rgba(255,255,255,0.06);
}
.logo-text {
  font-size: 20px;
  font-weight: 700;
  color: #fff;
  letter-spacing: 2px;
}
.side-menu {
  border-right: none;
}
.side-menu .el-menu-item {
  height: 50px;
  line-height: 50px;
  font-size: 14px;
}
.side-menu .el-menu-item.is-active {
  background: rgba(64,158,255,0.12) !important;
}
.header {
  background: #fff;
  border-bottom: 1px solid #ebeef5;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  height: 56px;
}
.header-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}
.header-sub {
  font-size: 13px;
  color: #909399;
}
.main {
  background: #f5f7fa;
  padding: 20px;
  overflow-y: auto;
}
</style>
