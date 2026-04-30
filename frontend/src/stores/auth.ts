import { defineStore } from 'pinia'
import type { LoginResponse, Role } from '@/types'

const TOKEN_KEY = 'gym_token'
const USER_KEY = 'gym_user'

interface State {
  token: string
  user: Omit<LoginResponse, 'token'> | null
}

function loadUser(): State['user'] {
  try {
    const raw = localStorage.getItem(USER_KEY)
    return raw ? JSON.parse(raw) : null
  } catch {
    return null
  }
}

export const useAuthStore = defineStore('auth', {
  state: (): State => ({
    token: localStorage.getItem(TOKEN_KEY) || '',
    user: loadUser()
  }),
  getters: {
    isLoggedIn: (s) => !!s.token,
    role: (s): Role | '' => s.user?.role ?? '',
    isAdmin: (s) => s.user?.role === 'ADMIN' || s.user?.role === 'STAFF',
    isMember: (s) => s.user?.role === 'MEMBER',
    displayName: (s) => s.user?.realName || s.user?.username || ''
  },
  actions: {
    setSession(payload: LoginResponse) {
      this.token = payload.token
      const { token, ...rest } = payload
      this.user = rest
      localStorage.setItem(TOKEN_KEY, token)
      localStorage.setItem(USER_KEY, JSON.stringify(rest))
    },
    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem(TOKEN_KEY)
      localStorage.removeItem(USER_KEY)
    }
  }
})
