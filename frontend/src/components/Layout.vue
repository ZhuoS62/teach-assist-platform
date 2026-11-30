<script setup lang="ts">
import { useRouter } from 'vue-router'
import { computed } from 'vue'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const auth = useAuthStore()

const isTeacher = computed(() => auth.role === 'TEACHER')

interface MenuItem { path: string; icon: string; label: string }
interface MenuGroup { title: string; items: MenuItem[] }

const menuGroups = computed<MenuGroup[]>(() => {
  if (isTeacher.value) {
    return [
      {
        title: '工作概览',
        items: [
          { path: '/teacher/dashboard', icon: '📊', label: '工作台' },
        ],
      },
      {
        title: '教学资源',
        items: [
          { path: '/teacher/courses', icon: '📚', label: '课程管理' },
          { path: '/teacher/videos', icon: '🎬', label: '视频管理' },
          { path: '/teacher/coursewares', icon: '📑', label: '课件管理' },
        ],
      },
      {
        title: '教学管理',
        items: [
          { path: '/teacher/homeworks', icon: '📝', label: '作业管理' },
          { path: '/teacher/attendance', icon: '📋', label: '签到管理' },
          { path: '/teacher/grades', icon: '🏆', label: '成绩管理' },
          { path: '/teacher/ai-chat', icon: '🤖', label: 'AI 助教' },
        ],
      },
    ]
  }
  return [
    {
      title: '我的课程',
      items: [
        { path: '/student/dashboard', icon: '📊', label: '学习概览' },
        { path: '/student/courses', icon: '🔍', label: '加入课程' },
      ],
    },
    {
      title: '课程学习',
      items: [
        { path: '/student/videos', icon: '🎬', label: '课程视频' },
        { path: '/student/coursewares', icon: '📑', label: '课件下载' },
      ],
    },
    {
      title: '学习互动',
      items: [
        { path: '/student/homeworks', icon: '📝', label: '作业与成绩' },
        { path: '/student/peer-reviews', icon: '🤝', label: '互改作业' },
        { path: '/student/attendance', icon: '📋', label: '签到打卡' },
        { path: '/student/ai-chat', icon: '🤖', label: 'AI 助教' },
      ],
    },
  ]
})

function logout() {
  auth.logout()
  router.push('/login')
}
</script>

<template>
  <div class="app-layout">
    <aside class="sidebar">
      <div class="logo">
        <span class="dot"></span>
        <span>高校教辅平台</span>
      </div>
      <nav>
        <div v-for="group in menuGroups" :key="group.title" class="menu-group">
          <div class="menu-group-title">{{ group.title }}</div>
          <router-link v-for="m in group.items" :key="m.path" :to="m.path">
            <span>{{ m.icon }}</span>
            <span>{{ m.label }}</span>
          </router-link>
        </div>
      </nav>
    </aside>
    <div class="main-area">
      <header class="topbar">
        <span class="breadcrumb">{{ isTeacher ? '教师端' : '学生端' }} / {{ auth.realName }}</span>
        <div class="user-area">
          <span>{{ auth.role === 'TEACHER' ? '👨‍🏫' : '👨‍🎓' }} {{ auth.realName }}</span>
          <button class="logout-btn" @click="logout">退出登录</button>
        </div>
      </header>
      <div class="page-content">
        <slot />
      </div>
    </div>
  </div>
</template>
