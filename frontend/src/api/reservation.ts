import request from './request'
import type { Availability, Page, Reservation } from '@/types'

export interface ReservationQuery {
  page?: number
  size?: number
  status?: 'BOOKED' | 'CANCELLED' | 'USED'
  memberId?: number
  dateFrom?: string
  dateTo?: string
}

export function getSlots() {
  return request.get<unknown, string[]>('/me/reservations/slots')
}

export function getAvailability(date: string) {
  return request.get<unknown, Availability>('/me/reservations/availability', { params: { date } })
}

export function book(data: { reserveDate: string; timeSlot: string; remark?: string }) {
  return request.post<unknown, Reservation>('/me/reservations', data)
}

export function myReservations(params: ReservationQuery) {
  return request.get<unknown, Page<Reservation>>('/me/reservations', { params })
}

export function cancelMyReservation(id: number) {
  return request.post<unknown, void>(`/me/reservations/${id}/cancel`)
}

export function adminPageReservations(params: ReservationQuery) {
  return request.get<unknown, Page<Reservation>>('/admin/reservations', { params })
}

export function adminMarkUsed(id: number) {
  return request.patch<unknown, void>(`/admin/reservations/${id}/used`)
}

export function adminDeleteReservation(id: number) {
  return request.delete<unknown, void>(`/admin/reservations/${id}`)
}
