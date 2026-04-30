<script setup lang="ts">
import { nextTick, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { listSessions, sessionMessages, streamChat } from '@/api/chat'
import type { ChatMessage, ChatSession } from '@/types'

interface DisplayMessage {
  role: 'user' | 'assistant'
  content: string
  pending?: boolean
}

const sessions = ref<ChatSession[]>([])
const currentSession = ref<string>('')
const messages = ref<DisplayMessage[]>([])
const input = ref('')
const sending = ref(false)
const scrollEl = ref<HTMLDivElement>()

async function loadSessions() {
  sessions.value = await listSessions()
}

async function loadSession(sid: string) {
  currentSession.value = sid
  const list: ChatMessage[] = await sessionMessages(sid)
  messages.value = list
    .filter(m => m.role !== 'system')
    .map(m => ({ role: m.role as 'user' | 'assistant', content: m.content }))
  scrollToBottom()
}

function newSession() {
  currentSession.value = ''
  messages.value = []
}

async function send() {
  const text = input.value.trim()
  if (!text || sending.value) return
  input.value = ''
  messages.value.push({ role: 'user', content: text })
  const ai: DisplayMessage = { role: 'assistant', content: '', pending: true }
  messages.value.push(ai)
  sending.value = true
  scrollToBottom()

  await streamChat(
    { sessionId: currentSession.value || undefined, message: text },
    {
      onSession: (sid) => { if (!currentSession.value) currentSession.value = sid },
      onDelta: (delta) => { ai.content += delta; scrollToBottom() },
      onDone: () => { ai.pending = false; sending.value = false; loadSessions() },
      onError: (msg) => {
        ai.content = `[出错] ${msg}`
        ai.pending = false
        sending.value = false
        ElMessage.error(msg)
      }
    }
  ).catch(e => {
    ai.content = `[失败] ${e.message}`
    ai.pending = false
    sending.value = false
  })
}

function scrollToBottom() {
  nextTick(() => {
    if (scrollEl.value) scrollEl.value.scrollTop = scrollEl.value.scrollHeight
  })
}

onMounted(loadSessions)
</script>

<template>
  <el-row :gutter="12" style="height: calc(100vh - 100px);">
    <el-col :span="6">
      <el-card shadow="never" class="full-h">
        <template #header>
          <div style="display:flex; justify-content:space-between; align-items:center;">
            <span>会话</span>
            <el-button size="small" type="primary" @click="newSession">新对话</el-button>
          </div>
        </template>
        <div class="session-list">
          <div
            v-for="s in sessions" :key="s.sessionId"
            class="session-item" :class="{ active: s.sessionId === currentSession }"
            @click="loadSession(s.sessionId)"
          >
            <div class="sid">{{ s.sessionId.slice(0, 12) }}…</div>
            <div class="meta">{{ s.lastTime }} · {{ s.msgCount }} 条</div>
          </div>
          <el-empty v-if="sessions.length === 0" description="暂无会话" :image-size="60" />
        </div>
      </el-card>
    </el-col>

    <el-col :span="18">
      <el-card shadow="never" class="full-h chat-card">
        <div ref="scrollEl" class="chat-area">
          <div v-for="(m, i) in messages" :key="i" class="msg" :class="m.role">
            <div class="bubble">
              <div v-if="m.pending && !m.content" class="loading">思考中…</div>
              <div v-else style="white-space: pre-wrap;">{{ m.content }}<span v-if="m.pending" class="cursor">▌</span></div>
            </div>
          </div>
          <el-empty v-if="messages.length === 0" description="开始一个新对话吧（如：我想增肌，给我一周训练计划）" :image-size="80" />
        </div>
        <div class="input-area">
          <el-input
            v-model="input" type="textarea" :rows="2"
            placeholder="向 AI 教练提问... (Ctrl/Cmd + Enter 发送)"
            @keydown.enter.exact.prevent
            @keydown.ctrl.enter="send"
            @keydown.meta.enter="send"
          />
          <el-button type="primary" :loading="sending" :disabled="!input.trim()" @click="send">发送</el-button>
        </div>
      </el-card>
    </el-col>
  </el-row>
</template>

<style scoped>
.full-h { height: 100%; display: flex; flex-direction: column; }
:deep(.el-card__body) { flex: 1; overflow: auto; }

.session-list { display: flex; flex-direction: column; gap: 6px; }
.session-item {
  padding: 8px 10px; border-radius: 6px; cursor: pointer;
  background: #f5f7fa;
}
.session-item:hover { background: #e9ebef; }
.session-item.active { background: #409eff; color: #fff; }
.session-item.active .meta { color: #d8eafe; }
.sid { font-weight: 500; }
.meta { font-size: 11px; color: #909399; margin-top: 2px; }

.chat-card :deep(.el-card__body) { display: flex; flex-direction: column; padding: 0; }
.chat-area { flex: 1; overflow-y: auto; padding: 16px; }
.msg { display: flex; margin-bottom: 12px; }
.msg.user { justify-content: flex-end; }
.bubble {
  max-width: 75%; padding: 10px 14px; border-radius: 10px; line-height: 1.55;
  background: #ecf5ff; color: #303133;
}
.msg.user .bubble { background: #409eff; color: #fff; }
.cursor { animation: blink 1s steps(1) infinite; opacity: .6; margin-left: 2px; }
@keyframes blink { 50% { opacity: 0 } }
.loading { color: #909399; font-style: italic; }

.input-area {
  border-top: 1px solid #ebeef5; padding: 10px 16px;
  display: flex; gap: 8px; align-items: flex-end;
  background: #fff;
}
.input-area .el-button { height: 40px; }
</style>
