<script setup lang="ts">
import { ref, onMounted } from 'vue'
import Layout from '@/components/Layout.vue'
import { useAuthStore } from '@/stores/auth'
import { courseApi } from '@/api/course'
import { homeworkApi } from '@/api/homework'
import { attendanceApi } from '@/api/attendance'
import type { Course } from '@/types'

const auth = useAuthStore()
const courses = ref<Course[]>([])
const homeworkCount = ref(0)
const attendanceCount = ref(0)

onMounted(async () => {
  const res = await courseApi.myTeach()
  if (res.data.code === 200) {
    courses.value = res.data.data || []
    const stats = await Promise.all(courses.value.map(c =>
      Promise.all([homeworkApi.pageByCourse(c.id, 1, 100), attendanceApi.list(c.id)])
    ))
    let hw = 0, att = 0
    for (const [hr, ar] of stats) {
      if (hr.data.code === 200) hw += hr.data.data?.records?.length || 0
      if (ar.data.code === 200) att += ar.data.data?.length || 0
    }
    homeworkCount.value = hw
    attendanceCount.value = att
  }
})
</script>

<template>
  <Layout>
    <div class="stats-row">
      <div class="stat-card"><div class="label">我的课程</div><div class="value">{{ courses.length }}</div></div>
      <div class="stat-card"><div class="label">发布作业</div><div class="value">{{ homeworkCount }}</div></div>
      <div class="stat-card"><div class="label">发起签到</div><div class="value">{{ attendanceCount }}</div></div>
    </div>
    <div class="card">
      <h3>我的课程列表</h3>
      <table>
        <thead><tr><th>课程名称</th><th>学期</th><th>创建时间</th></tr></thead>
        <tbody>
          <tr v-if="courses.length === 0"><td colspan="3" class="empty">暂无课程</td></tr>
          <tr v-for="c in courses" :key="c.id">
            <td>{{ c.name }}</td>
            <td>{{ c.term || '-' }}</td>
            <td>{{ c.createTime?.substring(0, 10) }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </Layout>
</template>
