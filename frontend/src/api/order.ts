import request from './request'
import type { CourseOrder, Page } from '@/types'

export interface OrderQuery {
  page?: number
  size?: number
  status?: 'PAID' | 'CANCELLED' | 'REFUNDED'
  memberId?: number
  courseId?: number
  orderNo?: string
}

export function enroll(courseId: number) {
  return request.post<unknown, CourseOrder>('/me/orders', { courseId })
}

export function myOrders(params: OrderQuery) {
  return request.get<unknown, Page<CourseOrder>>('/me/orders', { params })
}

export function myOrderDetail(id: number) {
  return request.get<unknown, CourseOrder>(`/me/orders/${id}`)
}

export function cancelMyOrder(id: number) {
  return request.post<unknown, void>(`/me/orders/${id}/cancel`)
}

export function adminPageOrders(params: OrderQuery) {
  return request.get<unknown, Page<CourseOrder>>('/admin/orders', { params })
}

export function adminOrderDetail(id: number) {
  return request.get<unknown, CourseOrder>(`/admin/orders/${id}`)
}

export function adminRefundOrder(id: number) {
  return request.post<unknown, void>(`/admin/orders/${id}/refund`)
}
