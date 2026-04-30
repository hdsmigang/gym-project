import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const routes: RouteRecordRaw[] = [
  { path: '/', redirect: '/login' },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { public: true }
  },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { roles: ['ADMIN', 'STAFF'] },
    redirect: '/admin/dashboard',
    children: [
      { path: 'dashboard', name: 'AdminDashboard', component: () => import('@/views/admin/Dashboard.vue'), meta: { title: '工作台' } },
      { path: 'members', name: 'AdminMembers', component: () => import('@/views/admin/MemberList.vue'), meta: { title: '会员管理' } },
      { path: 'staff', name: 'AdminStaff', component: () => import('@/views/admin/StaffList.vue'), meta: { title: '员工管理' } },
      { path: 'courses', name: 'AdminCourses', component: () => import('@/views/admin/CourseList.vue'), meta: { title: '课程管理' } },
      { path: 'orders', name: 'AdminOrders', component: () => import('@/views/admin/OrderList.vue'), meta: { title: '报名订单' } },
      { path: 'reservations', name: 'AdminReservations', component: () => import('@/views/admin/ReservationList.vue'), meta: { title: '预约管理' } }
    ]
  },
  {
    path: '/member',
    component: () => import('@/layouts/MemberLayout.vue'),
    meta: { roles: ['MEMBER'] },
    redirect: '/member/courses',
    children: [
      { path: 'courses', name: 'MemberCourses', component: () => import('@/views/member/CourseBrowse.vue'), meta: { title: '课程' } },
      { path: 'orders', name: 'MemberOrders', component: () => import('@/views/member/MyOrders.vue'), meta: { title: '我的报名' } },
      { path: 'reservation', name: 'MemberReservation', component: () => import('@/views/member/Reservation.vue'), meta: { title: '健身预约' } },
      { path: 'chat', name: 'MemberChat', component: () => import('@/views/member/Chat.vue'), meta: { title: 'AI 助手' } },
      { path: 'profile', name: 'MemberProfile', component: () => import('@/views/member/Profile.vue'), meta: { title: '个人中心' } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/login' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (to.meta.public) return true
  if (!auth.isLoggedIn) return { name: 'Login', query: { redirect: to.fullPath } }

  const allowed = to.meta.roles as string[] | undefined
  if (allowed && allowed.length && !allowed.includes(auth.user?.role || '')) {
    return auth.isAdmin ? { path: '/admin' } : { path: '/member' }
  }
  return true
})

export default router
