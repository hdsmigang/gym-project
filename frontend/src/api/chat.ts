import request from './request'
import { useAuthStore } from '@/stores/auth'
import type { ChatMessage, ChatSession } from '@/types'

export function chat(data: { sessionId?: string; message: string }) {
  return request.post<unknown, { sessionId: string; reply: string }>('/me/chat', data)
}

export function listSessions() {
  return request.get<unknown, ChatSession[]>('/me/chat/sessions')
}

export function sessionMessages(sessionId: string) {
  return request.get<unknown, ChatMessage[]>(`/me/chat/sessions/${sessionId}/messages`)
}

export interface StreamHandlers {
  onSession?: (sessionId: string) => void
  onDelta?: (delta: string) => void
  onDone?: () => void
  onError?: (msg: string) => void
}

/** SSE 流式聊天: fetch + ReadableStream 手动解析 */
export async function streamChat(
  body: { sessionId?: string; message: string },
  handlers: StreamHandlers,
  signal?: AbortSignal
): Promise<void> {
  const auth = useAuthStore()
  const resp = await fetch('/api/me/chat/stream', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Accept': 'text/event-stream',
      ...(auth.token ? { Authorization: `Bearer ${auth.token}` } : {})
    },
    body: JSON.stringify(body),
    signal
  })
  if (!resp.ok || !resp.body) {
    handlers.onError?.(`HTTP ${resp.status}`)
    return
  }

  const reader = resp.body.getReader()
  const decoder = new TextDecoder('utf-8')
  let buffer = ''

  while (true) {
    const { value, done } = await reader.read()
    if (done) break
    buffer += decoder.decode(value, { stream: true })

    // SSE 事件以空行分隔
    let idx: number
    while ((idx = buffer.indexOf('\n\n')) !== -1) {
      const raw = buffer.slice(0, idx)
      buffer = buffer.slice(idx + 2)
      parseEvent(raw, handlers)
    }
  }
  handlers.onDone?.()
}

function parseEvent(raw: string, handlers: StreamHandlers) {
  let event = 'message'
  const dataLines: string[] = []
  for (const line of raw.split('\n')) {
    if (line.startsWith('event:')) event = line.slice(6).trim()
    else if (line.startsWith('data:')) dataLines.push(line.slice(5).trimStart())
  }
  const data = dataLines.join('\n')
  if (event === 'session') handlers.onSession?.(data)
  else if (event === 'delta') handlers.onDelta?.(data)
  else if (event === 'done') handlers.onDone?.()
  else if (event === 'error') handlers.onError?.(data)
}
