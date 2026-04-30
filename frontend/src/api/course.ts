import request from './request'
import type { Course, Page } from '@/types'

export interface CourseQuery {
  page?: number
  size?: number
  name?: string
  coachId?: number
  status?: 'OPEN' | 'CLOSED' | 'FINISHED'
  startFrom?: string
  startTo?: string
}

// 浏览端 (任意已登录用户)
export function browseCourses(params: CourseQuery) {
  return request.get<unknown, Page<Course>>('/courses', { params })
}

export function getCourseDetail(id: number) {
  return request.get<unknown, Course>(`/courses/${id}`)
}

// 管理端
export function adminPageCourses(params: CourseQuery) {
  return request.get<unknown, Page<Course>>('/admin/courses', { params })
}

export function adminGetCourse(id: number) {
  return request.get<unknown, Course>(`/admin/courses/${id}`)
}

export function adminCreateCourse(data: Partial<Course>) {
  return request.post<unknown, Course>('/admin/courses', data)
}

export function adminUpdateCourse(id: number, data: Partial<Course>) {
  return request.put<unknown, Course>(`/admin/courses/${id}`, data)
}

export function adminChangeCourseStatus(id: number, status: Course['status']) {
  return request.patch<unknown, void>(`/admin/courses/${id}/status`, { status })
}

export function adminDeleteCourse(id: number) {
  return request.delete<unknown, void>(`/admin/courses/${id}`)
}
