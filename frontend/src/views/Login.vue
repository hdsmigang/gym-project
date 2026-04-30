<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { adminLogin, memberLogin, memberRegister } from '@/api/auth'
import { useAuthStore } from '@/stores/auth'

type Mode = 'admin' | 'member' | 'register'

const router = useRouter()
const route = useRoute()
const auth = useAuthStore()

const mode = ref<Mode>('admin')
const submitting = ref(false)
const formRef = ref<FormInstance>()

const form = reactive({
  username: '',
  password: '',
  realName: '',
  phone: ''
})

const rules: FormRules = {
  username: [{ required: true, min: 3, max: 32, message: '用户名 3-32 位', trigger: 'blur' }],
  password: [{ required: true, min: 6, max: 32, message: '密码 6-32 位', trigger: 'blur' }],
  phone: [{ pattern: /^$|^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }]
}

async function onSubmit() {
  if (!formRef.value) return
  await formRef.value.validate()
  submitting.value = true
  try {
    let resp
    if (mode.value === 'admin') resp = await adminLogin({ username: form.username, password: form.password })
    else if (mode.value === 'member') resp = await memberLogin({ username: form.username, password: form.password })
    else resp = await memberRegister({ username: form.username, password: form.password, realName: form.realName, phone: form.phone })

    auth.setSession(resp)
    ElMessage.success(mode.value === 'register' ? '注册成功' : '登录成功')

    const redirect = (route.query.redirect as string) || (auth.isAdmin ? '/admin' : '/member')
    router.replace(redirect)
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <!-- 左侧 Hero -->
    <aside class="hero">
      <div class="hero-bg-grid"></div>
      <div class="hero-content">
        <div class="brand">
          <span class="logo">🏋️‍♂️</span>
          <span class="brand-name">FIT GYM</span>
        </div>
        <h1 class="slogan">SWEAT · STRONG · STAY</h1>
        <p class="sub">挥汗时刻，自律即自由</p>

        <ul class="features">
          <li><span class="ico">📅</span><span>智能课程预约</span></li>
          <li><span class="ico">💪</span><span>器材时段灵活预约</span></li>
          <li><span class="ico">🤖</span><span>AI 训练 / 饮食助手</span></li>
          <li><span class="ico">📊</span><span>身体数据追踪</span></li>
        </ul>

        <div class="motto">"The body achieves what the mind believes."</div>
      </div>

      <div class="deco deco-1"></div>
      <div class="deco deco-2"></div>
      <div class="deco deco-3"></div>
    </aside>

    <!-- 右侧表单 -->
    <main class="form-side">
      <div class="form-card">
        <div class="form-header">
          <h2>{{ mode === 'register' ? '加入会员' : '登录' }}</h2>
          <p class="hint-text">
            {{ mode === 'admin' ? '管理控制台' : (mode === 'member' ? '会员中心' : '欢迎成为我们的一员') }}
          </p>
        </div>

        <el-radio-group v-model="mode" class="mode-switch" size="large">
          <el-radio-button value="admin">管理员</el-radio-button>
          <el-radio-button value="member">会员登录</el-radio-button>
          <el-radio-button value="register">会员注册</el-radio-button>
        </el-radio-group>

        <el-form
          ref="formRef" :model="form" :rules="rules" label-width="0"
          class="login-form" @keyup.enter="onSubmit"
        >
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="用户名" size="large">
              <template #prefix><el-icon><User /></el-icon></template>
            </el-input>
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="form.password" type="password" placeholder="密码" size="large" show-password>
              <template #prefix><el-icon><Lock /></el-icon></template>
            </el-input>
          </el-form-item>
          <template v-if="mode === 'register'">
            <el-form-item>
              <el-input v-model="form.realName" placeholder="姓名 (可选)" size="large">
                <template #prefix><el-icon><Avatar /></el-icon></template>
              </el-input>
            </el-form-item>
            <el-form-item prop="phone">
              <el-input v-model="form.phone" placeholder="手机号 (可选)" size="large">
                <template #prefix><el-icon><Phone /></el-icon></template>
              </el-input>
            </el-form-item>
          </template>

          <el-button
            type="primary" size="large" class="submit"
            :loading="submitting" @click="onSubmit"
          >
            {{ mode === 'register' ? '立即注册' : 'GET STARTED' }}
          </el-button>
        </el-form>

        <p v-if="mode === 'admin'" class="default-hint">
          默认账号: <code>admin / admin123</code>
        </p>
      </div>
    </main>
  </div>
</template>

<style scoped>
.login-page {
  height: 100vh;
  display: flex;
  position: relative;
  overflow: hidden;
  /* 整页统一的深色 + 暖光晕背景，左右无缝延续 */
  background:
    linear-gradient(135deg, rgba(15, 20, 25, 0.95) 0%, rgba(26, 26, 46, 0.92) 55%, rgba(45, 25, 60, 0.88) 100%),
    radial-gradient(circle at 18% 28%, rgba(255, 165, 0, 0.22) 0%, transparent 42%),
    radial-gradient(circle at 82% 72%, rgba(233, 69, 96, 0.32) 0%, transparent 52%),
    radial-gradient(circle at 95% 25%, rgba(102, 126, 234, 0.18) 0%, transparent 40%),
    #0f1419;
}
.login-page::before {
  /* 全页斜向网格 */
  content: '';
  position: absolute; inset: 0;
  background-image:
    repeating-linear-gradient(45deg, transparent 0px, transparent 80px, rgba(255,255,255,0.018) 80px, rgba(255,255,255,0.018) 81px);
  pointer-events: none;
  z-index: 1;
}

/* ============ Hero ============ */
.hero {
  flex: 1;
  position: relative;
  overflow: hidden;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 64px 80px;
  z-index: 2;
}
.hero-bg-grid { display: none; /* 已上提到 .login-page::before */ }
.hero-content {
  position: relative;
  z-index: 2;
  max-width: 460px;
  width: 100%;
}
.brand {
  display: flex; align-items: center; gap: 14px; margin-bottom: 32px;
}
.logo {
  font-size: 56px; line-height: 1;
  filter: drop-shadow(0 4px 18px rgba(255, 100, 100, 0.45));
}
.brand-name {
  font-size: 32px; font-weight: 800; letter-spacing: 4px;
  background: linear-gradient(90deg, #fff 0%, #ff6b6b 100%);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}
.slogan {
  font-size: 38px; font-weight: 800; letter-spacing: 6px;
  margin: 0 0 8px; line-height: 1.15;
}
.sub {
  font-size: 16px; opacity: 0.7; margin: 0 0 40px; letter-spacing: 2px;
}
.features {
  list-style: none; padding: 0; margin: 0 0 40px;
  display: grid; grid-template-columns: 1fr 1fr; gap: 14px 24px;
}
.features li {
  display: flex; align-items: center; gap: 10px;
  font-size: 14px; opacity: 0.92;
}
.features .ico {
  width: 36px; height: 36px;
  display: inline-flex; align-items: center; justify-content: center;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 10px; font-size: 18px;
  border: 1px solid rgba(255, 255, 255, 0.1);
}
.motto {
  padding-top: 24px;
  border-top: 1px solid rgba(255, 255, 255, 0.12);
  font-style: italic; font-size: 13px; opacity: 0.6;
}

/* 装饰球 */
.deco {
  position: absolute; border-radius: 50%; filter: blur(40px); pointer-events: none;
}
.deco-1 { top: -80px; left: -60px; width: 280px; height: 280px; background: rgba(233, 69, 96, 0.35); }
.deco-2 { bottom: -100px; right: -80px; width: 360px; height: 360px; background: rgba(255, 165, 0, 0.28); }
.deco-3 { top: 40%; right: 10%; width: 160px; height: 160px; background: rgba(102, 126, 234, 0.25); }

/* ============ 表单侧 (浮在统一背景上的玻璃卡) ============ */
.form-side {
  width: 520px;
  display: flex; align-items: center; justify-content: center;
  padding: 0 56px 0 24px;
  position: relative;
  z-index: 2;
}
.form-card {
  width: 100%;
  max-width: 400px;
  padding: 44px 40px 36px;
  /* 与背景融合：极淡的白色叠加 + 轻微模糊 */
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 24px;
  box-shadow:
    0 8px 32px rgba(0, 0, 0, 0.25),
    inset 0 1px 0 rgba(255, 255, 255, 0.06);
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
  position: relative;
}

.form-header { margin-bottom: 24px; }
.form-header h2 {
  margin: 0 0 6px; font-size: 26px;
  color: rgba(255, 255, 255, 0.95);
  letter-spacing: 1px; font-weight: 700;
}
.hint-text { margin: 0; color: rgba(255, 255, 255, 0.45); font-size: 13px; }

.mode-switch { display: flex; margin-bottom: 22px; width: 100%; }
.mode-switch :deep(.el-radio-button) { flex: 1; }
.mode-switch :deep(.el-radio-button__inner) {
  width: 100%;
  background: rgba(255, 255, 255, 0.04);
  border-color: rgba(255, 255, 255, 0.12);
  color: rgba(255, 255, 255, 0.7);
  box-shadow: none;
  transition: all .2s;
}
.mode-switch :deep(.el-radio-button__inner:hover) {
  color: rgba(255, 255, 255, 0.95);
  background: rgba(255, 255, 255, 0.08);
}
.mode-switch :deep(.el-radio-button:first-child .el-radio-button__inner) {
  border-radius: 10px 0 0 10px;
}
.mode-switch :deep(.el-radio-button:last-child .el-radio-button__inner) {
  border-radius: 0 10px 10px 0;
}
.mode-switch :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
  background: linear-gradient(135deg, #e94560 0%, #ff6b6b 100%);
  border-color: rgba(233, 69, 96, 0.6);
  color: #fff;
  box-shadow: 0 4px 12px rgba(233, 69, 96, 0.3);
}

.login-form { margin-top: 4px; }
.login-form :deep(.el-input__wrapper) {
  border-radius: 12px;
  padding: 4px 14px;
  background: rgba(255, 255, 255, 0.04);
  box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.1) inset;
  transition: all .2s;
}
.login-form :deep(.el-input__wrapper:hover) {
  background: rgba(255, 255, 255, 0.06);
  box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.18) inset;
}
.login-form :deep(.el-input__wrapper.is-focus) {
  background: rgba(255, 255, 255, 0.06);
  box-shadow:
    0 0 0 1px rgba(233, 69, 96, 0.55) inset,
    0 0 0 4px rgba(233, 69, 96, 0.1);
}
.login-form :deep(.el-input__inner) {
  color: #fff;
  caret-color: #ff6b6b;
}
.login-form :deep(.el-input__inner::placeholder) {
  color: rgba(255, 255, 255, 0.35);
}
.login-form :deep(.el-input__prefix-inner .el-icon) {
  color: rgba(255, 255, 255, 0.5);
}
.login-form :deep(.el-input__suffix-inner .el-icon) {
  color: rgba(255, 255, 255, 0.5);
}

.submit {
  width: 100%;
  height: 48px;
  margin-top: 10px;
  font-weight: 600;
  letter-spacing: 2px;
  border-radius: 14px;
  background: linear-gradient(90deg, #e94560 0%, #ff6b6b 60%, #ffa500 120%);
  border: none;
  box-shadow: 0 8px 22px rgba(233, 69, 96, 0.3);
  transition: transform .15s, box-shadow .2s;
}
.submit:hover {
  transform: translateY(-1px);
  box-shadow: 0 12px 28px rgba(233, 69, 96, 0.4);
}
.submit:active { transform: translateY(0); }

.default-hint {
  text-align: center; color: rgba(255, 255, 255, 0.4);
  font-size: 12px; margin: 16px 0 0;
}
.default-hint code {
  background: rgba(233, 69, 96, 0.12);
  padding: 3px 10px; border-radius: 6px;
  color: #ff8fa3; font-weight: 500;
  border: 1px solid rgba(233, 69, 96, 0.2);
}

/* 响应式：小屏隐藏 hero, 卡片居中 */
@media (max-width: 900px) {
  .hero { display: none; }
  .form-side { width: 100%; padding: 24px; }
  .form-card { max-width: 380px; }
}
</style>
