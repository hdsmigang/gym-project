import request from './request'
import type { CurrentUser, Member } from '@/types'

export function getMyInfo() {
  return request.get<unknown, CurrentUser>('/me/info')
}

export function getMyProfile() {
  return request.get<unknown, Member>('/me/profile')
}

export function updateMyProfile(data: Partial<Member>) {
  return request.put<unknown, Member>('/me/profile', data)
}

export function changeMyPassword(data: { oldPassword: string; newPassword: string }) {
  return request.put<unknown, void>('/me/password', data)
}
