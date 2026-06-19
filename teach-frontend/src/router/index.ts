import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/login' },
    {
      path: '/login',
      name: 'login',
      component: () => import('@/views/LoginView.vue'),
      meta: { guest: true },
    },
    {
      path: '/register',
      name: 'register',
      component: () => import('@/views/RegisterView.vue'),
      meta: { guest: true },
    },
    {
      path: '/teacher',
      meta: { requiresAuth: true, role: 'TEACHER' },
      children: [
        { path: 'dashboard', component: () => import('@/views/teacher/DashboardView.vue') },
        { path: 'courses', component: () => import('@/views/teacher/CoursesView.vue') },
        { path: 'videos', component: () => import('@/views/teacher/VideosView.vue') },
        { path: 'coursewares', component: () => import('@/views/teacher/CoursewareView.vue') },
        { path: 'homeworks', component: () => import('@/views/teacher/HomeworksView.vue') },
        { path: 'attendance', component: () => import('@/views/teacher/AttendanceView.vue') },
        { path: 'grades', component: () => import('@/views/teacher/GradesView.vue') },
        { path: 'ai-chat', component: () => import('@/views/common/AiChatView.vue') },
      ],
    },
    {
      path: '/student',
      meta: { requiresAuth: true, role: 'STUDENT' },
      children: [
        { path: 'dashboard', component: () => import('@/views/student/DashboardView.vue') },
        { path: 'courses', component: () => import('@/views/student/CoursesView.vue') },
        { path: 'videos', component: () => import('@/views/student/VideosView.vue') },
        { path: 'coursewares', component: () => import('@/views/student/CoursewareView.vue') },
        { path: 'homeworks', component: () => import('@/views/student/HomeworksView.vue') },
        { path: 'peer-reviews', component: () => import('@/views/student/PeerReviewView.vue') },
        { path: 'attendance', component: () => import('@/views/student/AttendanceView.vue') },
        { path: 'ai-chat', component: () => import('@/views/common/AiChatView.vue') },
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
