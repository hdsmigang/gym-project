import request from './request'
import type { Member, Page } from '@/types'

export interface MemberQuery {
  page?: number
  size?: number
  keyword?: string
  status?: number
  membership?: string
}

export function pageMembers(params: MemberQuery) {
  return request.get<unknown, Page<Member>>('/admin/members', { params })
}

export function getMember(id: number) {
  return request.get<unknown, Member>(`/admin/members/${id}`)
}

export function createMember(data: Partial<Member> & { password: string }) {
  return request.post<unknown, Member>('/admin/members', data)
}

export function updateMember(id: number, data: Partial<Member>) {
  return request.put<unknown, Member>(`/admin/members/${id}`, data)
}

export function changeMemberStatus(id: number, status: number) {
  return request.patch<unknown, void>(`/admin/members/${id}/status`, { status })
}

export function resetMemberPassword(id: number, newPassword?: string) {
  return request.post<unknown, { newPassword: string }>(
    `/admin/members/${id}/reset-password`,
    null,
    { params: newPassword ? { newPassword } : {} }
  )
}

export function deleteMember(id: number) {
  return request.delete<unknown, void>(`/admin/members/${id}`)
}
