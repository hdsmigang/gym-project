import request from './request'
import type { Page, Staff } from '@/types'

export interface StaffQuery {
  page?: number
  size?: number
  keyword?: string
  role?: 'ADMIN' | 'STAFF'
  status?: number
}

export function pageStaff(params: StaffQuery) {
  return request.get<unknown, Page<Staff>>('/admin/staff', { params })
}

export function getStaff(id: number) {
  return request.get<unknown, Staff>(`/admin/staff/${id}`)
}

export function createStaff(data: Partial<Staff> & { password: string }) {
  return request.post<unknown, Staff>('/admin/staff', data)
}

export function updateStaff(id: number, data: Partial<Staff>) {
  return request.put<unknown, Staff>(`/admin/staff/${id}`, data)
}

export function changeStaffStatus(id: number, status: number) {
  return request.patch<unknown, void>(`/admin/staff/${id}/status`, { status })
}

export function resetStaffPassword(id: number, newPassword?: string) {
  return request.post<unknown, { newPassword: string }>(
    `/admin/staff/${id}/reset-password`,
    null,
    { params: newPassword ? { newPassword } : {} }
  )
}

export function deleteStaff(id: number) {
  return request.delete<unknown, void>(`/admin/staff/${id}`)
}
