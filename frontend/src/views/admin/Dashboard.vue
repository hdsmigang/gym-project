<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { pageMembers } from '@/api/member'
import { adminPageCourses } from '@/api/course'
import { adminPageOrders } from '@/api/order'
import { adminPageReservations } from '@/api/reservation'

const auth = useAuthStore()

const stats = ref({ members: 0, courses: 0, orders: 0, reservations: 0 })
const loading = ref(false)

async function loadStats() {
  loading.value = true
  try {
    const [m, c, o, r] = await Promise.all([
      pageMembers({ page: 1, size: 1 }),
      adminPageCourses({ page: 1, size: 1 }),
      adminPageOrders({ page: 1, size: 1 }),
      adminPageReservations({ page: 1, size: 1 })
    ])
    stats.value = {
      members: m.total, courses: c.total, orders: o.total, reservations: r.total
    }
  } finally { loading.value = false }
}

interface StatDef {
  key: 'members' | 'courses' | 'orders' | 'reservations'
  title: string
  emoji: string
  color: string
  shadow: string
}
const cards: StatDef[] = [
  { key: 'members',      title: '会员总数', emoji: '🧑', color: 'linear-gradient(135deg, #e94560 0%, #ff6b6b 100%)', shadow: 'rgba(233, 69, 96, 0.35)' },
  { key: 'courses',      title: '课程总数', emoji: '🥊', color: 'linear-gradient(135deg, #ffa500 0%, #ffd60a 100%)', shadow: 'rgba(255, 165, 0, 0.35)' },
  { key: 'orders',       title: '报名订单', emoji: '📋', color: 'linear-gradient(135deg, #22c55e 0%, #4ade80 100%)', shadow: 'rgba(34, 197, 94, 0.35)' },
  { key: 'reservations', title: '预约总数', emoji: '⏰', color: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)', shadow: 'rgba(102, 126, 234, 0.35)' }
]

onMounted(loadStats)
</script>

<template>
  <div>
    <!-- Hero 欢迎条 -->
    <div class="hero-banner">
      <div class="hero-bg"></div>
      <div class="hero-content">
        <div class="hero-emoji">💪</div>
        <div>
          <div class="hero-greet">Hi, {{ auth.displayName }}</div>
          <div class="hero-sub">欢迎回到 FIT GYM 管理控制台 · 今日继续燃烧吧</div>
        </div>
      </div>
      <div class="hero-deco-1"></div>
      <div class="hero-deco-2"></div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="16" v-loading="loading" style="margin-top:18px;">
      <el-col v-for="c in cards" :key="c.key" :xs="12" :sm="12" :md="6">
        <div class="stat-card">
          <div class="stat-icon" :style="{ background: c.color, boxShadow: `0 8px 22px ${c.shadow}` }">
            {{ c.emoji }}
          </div>
          <div class="stat-info">
            <div class="stat-title">{{ c.title }}</div>
            <div class="stat-value">{{ stats[c.key] }}</div>
          </div>
          <div class="stat-bg-shape" :style="{ background: c.color }"></div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top:16px;">
      <el-col :span="24">
        <el-card>
          <template #header>快速入口</template>
          <div class="quick-grid">
            <router-link to="/admin/members" class="quick-link" data-color="red">
              <div class="quick-emoji">🧑</div>
              <div class="quick-label">会员管理</div>
            </router-link>
            <router-link to="/admin/courses" class="quick-link" data-color="orange">
              <div class="quick-emoji">🥊</div>
              <div class="quick-label">新建课程</div>
            </router-link>
            <router-link to="/admin/staff" class="quick-link" data-color="purple">
              <div class="quick-emoji">🎽</div>
              <div class="quick-label">添加员工</div>
            </router-link>
            <router-link to="/admin/orders" class="quick-link" data-color="green">
              <div class="quick-emoji">📋</div>
              <div class="quick-label">查看订单</div>
            </router-link>
            <router-link to="/admin/reservations" class="quick-link" data-color="blue">
              <div class="quick-emoji">⏰</div>
              <div class="quick-label">场地预约</div>
            </router-link>
            <a href="/api/doc.html" target="_blank" class="quick-link" data-color="dark">
              <div class="quick-emoji">📖</div>
              <div class="quick-label">API 文档</div>
            </a>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
/* Hero 横幅 */
.hero-banner {
  position: relative;
  overflow: hidden;
  border-radius: 16px;
  background: linear-gradient(120deg, #1a1a2e 0%, #16213e 50%, #2d1640 100%);
  color: #fff;
  padding: 26px 30px;
  box-shadow: 0 12px 36px rgba(15, 20, 25, 0.18);
}
.hero-bg {
  position: absolute; inset: 0;
  background-image: repeating-linear-gradient(45deg, transparent 0px, transparent 60px, rgba(255,255,255,0.025) 60px, rgba(255,255,255,0.025) 61px);
}
.hero-content { position: relative; z-index: 2; display: flex; align-items: center; gap: 18px; }
.hero-emoji {
  width: 60px; height: 60px;
  display: flex; align-items: center; justify-content: center;
  font-size: 32px;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.12);
}
.hero-greet { font-size: 22px; font-weight: 700; letter-spacing: 1px; }
.hero-sub { font-size: 13px; color: rgba(255, 255, 255, 0.6); margin-top: 4px; letter-spacing: 0.5px; }
.hero-deco-1 {
  position: absolute; top: -40px; right: -20px;
  width: 200px; height: 200px; border-radius: 50%;
  background: rgba(233, 69, 96, 0.35); filter: blur(50px);
}
.hero-deco-2 {
  position: absolute; bottom: -80px; right: 100px;
  width: 240px; height: 240px; border-radius: 50%;
  background: rgba(255, 165, 0, 0.22); filter: blur(60px);
}

/* 统计卡片 */
.stat-card {
  position: relative;
  background: #fff;
  border-radius: 14px;
  padding: 18px 20px;
  display: flex; align-items: center; gap: 14px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.04), 0 4px 16px rgba(0,0,0,0.05);
  overflow: hidden;
  transition: transform .15s, box-shadow .25s;
}
.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0,0,0,0.06), 0 16px 40px rgba(15,20,25,0.1);
}
.stat-icon {
  width: 56px; height: 56px;
  display: flex; align-items: center; justify-content: center;
  border-radius: 14px;
  font-size: 28px;
  flex-shrink: 0;
  z-index: 2;
}
.stat-info { z-index: 2; }
.stat-title { font-size: 13px; color: #909399; letter-spacing: 0.5px; }
.stat-value { font-size: 28px; font-weight: 700; color: #1a1a2e; margin-top: 4px; line-height: 1; }
.stat-bg-shape {
  position: absolute;
  right: -40px; bottom: -40px;
  width: 130px; height: 130px;
  border-radius: 50%;
  opacity: 0.06;
  filter: blur(2px);
}

/* 快速入口 */
.quick-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
  gap: 14px;
}
.quick-link {
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  padding: 22px 12px;
  border-radius: 14px;
  text-decoration: none;
  color: #303133;
  background: #fafbfd;
  border: 1px solid #eef0f5;
  transition: transform .15s, box-shadow .25s, border-color .2s;
}
.quick-link:hover {
  transform: translateY(-3px);
  box-shadow: 0 12px 28px rgba(15,20,25,0.08);
}
.quick-link[data-color="red"]:hover    { border-color: #ffb8c2; }
.quick-link[data-color="orange"]:hover { border-color: #ffd699; }
.quick-link[data-color="green"]:hover  { border-color: #b9f0c9; }
.quick-link[data-color="blue"]:hover   { border-color: #c7d0fa; }
.quick-link[data-color="purple"]:hover { border-color: #d6c2e8; }
.quick-link[data-color="dark"]:hover   { border-color: #b8c0d0; }

.quick-emoji {
  font-size: 32px; margin-bottom: 6px;
}
.quick-label { font-size: 13px; color: #5b6172; font-weight: 500; }
</style>
