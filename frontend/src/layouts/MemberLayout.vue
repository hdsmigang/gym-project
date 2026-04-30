<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const tabs = [
  { path: '/member/courses', title: '课程' },
  { path: '/member/orders', title: '我的报名' },
  { path: '/member/reservation', title: '健身预约' },
  { path: '/member/chat', title: 'AI 助手' },
  { path: '/member/profile', title: '个人中心' }
]

const active = computed(() => route.path)

async function onLogout() {
  await ElMessageBox.confirm('确认退出登录？', '提示', { type: 'warning' })
  auth.logout()
  router.replace('/login')
}
</script>

<template>
  <el-container class="layout">
    <el-header class="header">
      <div class="brand">🏋️‍♂️ 健身房</div>
      <el-menu :default-active="active" mode="horizontal" router class="menu" background-color="transparent" text-color="#fff" active-text-color="#ffd04b">
        <el-menu-item v-for="t in tabs" :key="t.path" :index="t.path">{{ t.title }}</el-menu-item>
      </el-menu>
      <div class="user">
        <span class="name">Hi, {{ auth.displayName }}</span>
        <el-button text type="warning" @click="onLogout">退出</el-button>
      </div>
    </el-header>
    <el-main class="main">
      <router-view />
    </el-main>
  </el-container>
</template>

<style scoped>
.layout { height: 100vh; }
.header {
  background: #2a5298;
  color: #fff;
  display: flex; align-items: center; gap: 16px;
}
.brand { font-size: 18px; font-weight: 600; min-width: 130px; }
.menu { flex: 1; border-bottom: 0; }
.user { display: flex; align-items: center; gap: 8px; }
.name { font-size: 14px; }
.main { background: #f5f7fa; }
</style>
