import request from './request'
import type { LoginResponse } from '@/types'

export function adminLogin(data: { username: string; password: string }) {
  return request.post<unknown, LoginResponse>('/auth/admin/login', data)
}

export function memberLogin(data: { username: string; password: string }) {
  return request.post<unknown, LoginResponse>('/auth/member/login', data)
}

export function memberRegister(data: { username: string; password: string; realName?: string; phone?: string }) {
  return request.post<unknown, LoginResponse>('/auth/member/register', data)
}
