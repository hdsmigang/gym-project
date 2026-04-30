export type Role = 'ADMIN' | 'STAFF' | 'MEMBER'

export interface CurrentUser {
  userId: number
  username: string
  role: Role
}

export interface LoginResponse {
  token: string
  userId: number
  username: string
  realName?: string
  role: Role
}

export interface Page<T> {
  total: number
  current: number
  size: number
  records: T[]
}

export interface Member {
  id: number
  username: string
  realName?: string
  gender?: number
  phone?: string
  email?: string
  avatar?: string
  birthday?: string
  heightCm?: number
  weightKg?: number
  membership?: string
  expireDate?: string
  status: number
  createTime?: string
  updateTime?: string
}

export interface Staff {
  id: number
  username: string
  realName?: string
  role: 'ADMIN' | 'STAFF'
  phone?: string
  status: number
  createTime?: string
}

export interface Course {
  id: number
  name: string
  coachId?: number
  coachName?: string
  description?: string
  capacity: number
  enrolled: number
  startTime: string
  endTime: string
  location?: string
  price: number
  status: 'OPEN' | 'CLOSED' | 'FINISHED'
}

export interface CourseOrder {
  id: number
  orderNo: string
  memberId: number
  memberName?: string
  courseId: number
  courseName?: string
  courseStartTime?: string
  amount: number
  status: 'PAID' | 'CANCELLED' | 'REFUNDED'
  payTime?: string
  createTime?: string
}

export interface Reservation {
  id: number
  memberId: number
  memberName?: string
  reserveDate: string
  timeSlot: string
  status: 'BOOKED' | 'CANCELLED' | 'USED'
  remark?: string
  createTime?: string
}

export interface SlotAvailability {
  slot: string
  booked: number
  remaining: number
}

export interface Availability {
  date: string
  maxPerSlot: number
  slots: SlotAvailability[]
}

export interface ChatMessage {
  id: number
  memberId: number
  sessionId: string
  role: 'user' | 'assistant' | 'system'
  content: string
  createTime: string
}

export interface ChatSession {
  sessionId: string
  lastTime: string
  firstTime: string
  msgCount: number
}
