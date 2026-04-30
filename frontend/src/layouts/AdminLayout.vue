<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

interface MenuItem {
  index: string
  title: string
  emoji: string
}

const menus: MenuItem[] = [
  { index: '/admin/dashboard',    title: '工作台',    emoji: '🏠' },
  { index: '/admin/members',      title: '会员管理',  emoji: '🧑' },
  { index: '/admin/staff',        title: '员工管理',  emoji: '🎽' },
  { index: '/admin/courses',      title: '课程管理',  emoji: '🥊' },
  { index: '/admin/orders',       title: '报名订单',  emoji: '📋' },
  { index: '/admin/reservations', title: '预约管理',  emoji: '⏰' }
]

const activeMenu = computed(() => route.path)

async function onLogout() {
  await ElMessageBox.confirm('确认退出登录？', '提示', { type: 'warning' })
  auth.logout()
  router.replace('/login')
}
</script>

<template>
  <el-container class="layout">
    <!-- ========== 侧栏 ========== -->
    <el-aside width="232px" class="aside">
      <div class="aside-glow glow-1"></div>
      <div class="aside-glow glow-2"></div>

      <div class="brand">
        <div class="brand-logo">🏋️</div>
        <div class="brand-text">
          <div class="brand-title">FIT GYM</div>
          <div class="brand-sub">ADMIN PANEL</div>
        </div>
      </div>

      <ul class="menu">
        <li
          v-for="m in menus" :key="m.index"
          class="menu-item" :class="{ active: activeMenu === m.index }"
          @click="router.push(m.index)"
        >
          <span class="menu-icon">{{ m.emoji }}</span>
          <span class="menu-title">{{ m.title }}</span>
          <span class="menu-indicator"></span>
        </li>
      </ul>

      <div class="aside-footer">
        <div class="me-card">
          <div class="me-avatar">{{ (auth.displayName || 'U').slice(0, 1).toUpperCase() }}</div>
          <div class="me-info">
            <div class="me-name">{{ auth.displayName }}</div>
            <div class="me-role">{{ auth.user?.role }}</div>
          </div>
          <el-icon class="me-logout" @click="onLogout"><SwitchButton /></el-icon>
        </div>
      </div>
    </el-aside>

    <!-- ========== 右侧主区 ========== -->
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <div class="title-bar"></div>
          <span class="page-title">{{ route.meta.title || '' }}</span>
        </div>
        <div class="header-right">
          <a class="doc-link" href="/api/doc.html" target="_blank">
            <el-icon><Document /></el-icon>
            <span>API 文档</span>
          </a>
          <el-button type="primary" plain size="small" @click="onLogout">
            <el-icon style="margin-right:4px;"><SwitchButton /></el-icon>
            退出
          </el-button>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.layout { height: 100vh; }

/* ============== 侧栏 ============== */
.aside {
  position: relative;
  overflow: hidden;
  background: linear-gradient(180deg, #16213e 0%, #1a1a2e 50%, #0f1419 100%);
  color: #fff;
  display: flex;
  flex-direction: column;
}
.aside-glow {
  position: absolute; border-radius: 50%; filter: blur(60px);
  pointer-events: none;
}
.glow-1 { top: -60px; right: -50px; width: 200px; height: 200px; background: rgba(233, 69, 96, 0.35); }
.glow-2 { bottom: 80px; left: -40px; width: 160px; height: 160px; background: rgba(255, 165, 0, 0.22); }

/* 品牌 */
.brand {
  position: relative; z-index: 2;
  display: flex; align-items: center; gap: 10px;
  padding: 18px 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}
.brand-logo {
  width: 42px; height: 42px;
  display: flex; align-items: center; justify-content: center;
  font-size: 26px;
  background: linear-gradient(135deg, rgba(233, 69, 96, 0.25), rgba(255, 165, 0, 0.18));
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  box-shadow: 0 4px 14px rgba(233, 69, 96, 0.25);
}
.brand-title {
  font-size: 18px; font-weight: 800; letter-spacing: 2px;
  background: linear-gradient(90deg, #fff 0%, #ff8a8a 100%);
  -webkit-background-clip: text; background-clip: text; color: transparent;
}
.brand-sub {
  font-size: 10px; letter-spacing: 4px;
  color: rgba(255, 255, 255, 0.45); margin-top: 2px;
}

/* 菜单 */
.menu {
  list-style: none;
  margin: 0; padding: 14px 12px;
  flex: 1;
  overflow-y: auto;
  position: relative; z-index: 2;
}
.menu-item {
  position: relative;
  display: flex; align-items: center; gap: 12px;
  height: 48px;
  padding: 0 14px;
  margin-bottom: 4px;
  border-radius: 12px;
  color: rgba(255, 255, 255, 0.72);
  cursor: pointer;
  transition: background .2s, color .2s;
  font-size: 14px;
}
.menu-item:hover {
  background: rgba(255, 255, 255, 0.05);
  color: #fff;
}
.menu-icon {
  width: 32px; height: 32px;
  display: flex; align-items: center; justify-content: center;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 8px;
  font-size: 16px;
  flex-shrink: 0;
  transition: background .2s, transform .2s;
}
.menu-item:hover .menu-icon {
  background: rgba(255, 255, 255, 0.1);
  transform: scale(1.06);
}
.menu-title { flex: 1; font-weight: 500; letter-spacing: 0.5px; }
.menu-indicator {
  width: 4px; height: 4px; border-radius: 50%;
  background: transparent;
}

.menu-item.active {
  background: linear-gradient(90deg, rgba(233, 69, 96, 0.22) 0%, rgba(255, 107, 107, 0.05) 100%);
  color: #fff;
}
.menu-item.active .menu-icon {
  background: linear-gradient(135deg, #e94560, #ff6b6b);
  box-shadow: 0 4px 12px rgba(233, 69, 96, 0.45);
}
.menu-item.active .menu-indicator {
  position: absolute; right: 16px;
  background: #ff6b6b;
  box-shadow: 0 0 8px rgba(255, 107, 107, 0.7);
}
.menu-item.active::before {
  content: '';
  position: absolute; left: 0; top: 8px; bottom: 8px;
  width: 3px;
  background: linear-gradient(180deg, #e94560 0%, #ffa500 100%);
  border-radius: 0 3px 3px 0;
}

/* 底部用户卡片 */
.aside-footer {
  position: relative; z-index: 2;
  padding: 12px;
  border-top: 1px solid rgba(255, 255, 255, 0.06);
}
.me-card {
  display: flex; align-items: center; gap: 10px;
  padding: 10px 12px;
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 12px;
}
.me-avatar {
  width: 36px; height: 36px; border-radius: 10px;
  background: linear-gradient(135deg, #e94560, #ffa500);
  display: flex; align-items: center; justify-content: center;
  font-weight: 700; color: #fff;
  box-shadow: 0 4px 12px rgba(233, 69, 96, 0.35);
}
.me-info { flex: 1; min-width: 0; }
.me-name {
  font-size: 13px; font-weight: 600; color: #fff;
  white-space: nowrap; overflow: hidden; text-overflow: ellipsis;
}
.me-role { font-size: 11px; color: rgba(255, 255, 255, 0.5); margin-top: 1px; letter-spacing: 1px; }
.me-logout {
  cursor: pointer; color: rgba(255, 255, 255, 0.5); font-size: 18px;
  transition: color .2s, transform .25s;
}
.me-logout:hover { color: #ff6b6b; transform: rotate(90deg); }

/* ============== 顶部 Header ============== */
.header {
  background: #fff;
  border-bottom: 1px solid #eef0f5;
  display: flex; align-items: center; justify-content: space-between;
  padding: 0 24px;
  box-shadow: 0 1px 0 rgba(15, 20, 25, 0.02);
}
.header-left { display: flex; align-items: center; gap: 12px; }
.title-bar {
  width: 4px; height: 22px;
  background: linear-gradient(180deg, #e94560, #ffa500);
  border-radius: 2px;
}
.page-title { font-size: 16px; font-weight: 600; color: #1a1a2e; letter-spacing: 0.5px; }

.header-right { display: flex; align-items: center; gap: 14px; }
.doc-link {
  display: flex; align-items: center; gap: 6px;
  color: #5b6172; text-decoration: none; font-size: 13px;
  padding: 6px 10px; border-radius: 8px;
  transition: background .2s, color .2s;
}
.doc-link:hover { background: #f4f6fb; color: #e94560; }

.main {
  background: #f4f6fb;
  padding: 18px;
}
</style>
