<script setup lang="ts">
import { ref, onMounted } from 'vue'
import Layout from '@/components/Layout.vue'
import { courseApi } from '@/api/course'
import type { Course } from '@/types'

const courses = ref<Course[]>([])

onMounted(async () => {
  const res = await courseApi.myLearn()
  if (res.data.code === 200) courses.value = res.data.data || []
})
</script>

<template>
  <Layout>
    <div class="stats-row"><div class="stat-card"><div class="label">已选课程</div><div class="value">{{ courses.length }}</div></div></div>
    <div class="card"><h3>我的课程</h3>
      <table><thead><tr><th>课程名称</th><th>教师ID</th><th>学期</th></tr></thead>
        <tbody><tr v-if="courses.length===0"><td colspan="3" class="empty">暂未加入课程</td></tr>
          <tr v-for="c in courses" :key="c.id"><td>{{ c.name }}</td><td>{{ c.teacherId }}</td><td>{{ c.term || '-' }}</td></tr></tbody>
      </table>
    </div>
  </Layout>
</template>
