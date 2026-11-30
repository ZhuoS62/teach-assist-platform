import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/login' },
    {
      path: '/login',
      name: 'login',
      component: () => import('@/features/auth/LoginView.vue'),
      meta: { guest: true },
    },
    {
      path: '/register',
      name: 'register',
      component: () => import('@/features/auth/RegisterView.vue'),
      meta: { guest: true },
    },
    {
      path: '/teacher',
      meta: { requiresAuth: true, role: 'TEACHER' },
      children: [
        { path: 'dashboard', component: () => import('@/features/teacher/DashboardView.vue') },
        { path: 'courses', component: () => import('@/features/teacher/CoursesView.vue') },
        { path: 'videos', component: () => import('@/features/teacher/VideosView.vue') },
        { path: 'coursewares', component: () => import('@/features/teacher/CoursewareView.vue') },
        { path: 'homeworks', component: () => import('@/features/teacher/HomeworksView.vue') },
        { path: 'attendance', component: () => import('@/features/teacher/AttendanceView.vue') },
        { path: 'grades', component: () => import('@/features/teacher/GradesView.vue') },
        { path: 'ai-chat', component: () => import('@/features/ai/AiChatView.vue') },
      ],
    },
    {
      path: '/student',
      meta: { requiresAuth: true, role: 'STUDENT' },
      children: [
        { path: 'dashboard', component: () => import('@/features/student/DashboardView.vue') },
        { path: 'courses', component: () => import('@/features/student/CoursesView.vue') },
        { path: 'videos', component: () => import('@/features/student/VideosView.vue') },
        { path: 'coursewares', component: () => import('@/features/student/CoursewareView.vue') },
        { path: 'homeworks', component: () => import('@/features/student/HomeworksView.vue') },
        { path: 'peer-reviews', component: () => import('@/features/student/PeerReviewView.vue') },
        { path: 'attendance', component: () => import('@/features/student/AttendanceView.vue') },
        { path: 'ai-chat', component: () => import('@/features/ai/AiChatView.vue') },
      ],
    },
  ],
})

router.beforeEach((to) => {
  const token = localStorage.getItem('token')
  const role = localStorage.getItem('role')

  if (to.meta.guest && token) {
    return role === 'TEACHER' ? '/teacher/dashboard' : '/student/dashboard'
  }

  if (to.meta.requiresAuth) {
    if (!token) return '/login'
    if (to.meta.role && to.meta.role !== role) {
      return role === 'TEACHER' ? '/teacher/dashboard' : '/student/dashboard'
    }
  }
})

export default router
