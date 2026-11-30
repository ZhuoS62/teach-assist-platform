<script setup lang="ts">
import { ref, onMounted } from 'vue'
import Layout from '@/components/Layout.vue'
import { courseApi } from '@/api/course'
import type { Course } from '@/types'

const allCourses = ref<Course[]>([])

onMounted(loadAll)

async function loadAll() {
  const res = await courseApi.page(1, 100)
  if (res.data.code === 200) allCourses.value = res.data.data?.records || []
}

async function join(courseId: number) {
  const res = await courseApi.join(courseId)
  if (res.data.code === 200) alert('加入成功')
  else alert(res.data.message)
}
</script>

<template>
  <Layout>
    <div class="toolbar"><h2>全部课程</h2></div>
    <div class="card">
      <table><thead><tr><th>ID</th><th>课程名称</th><th>教师ID</th><th>学期</th><th>操作</th></tr></thead>
        <tbody><tr v-if="allCourses.length===0"><td colspan="5" class="empty">暂无课程</td></tr>
          <tr v-for="c in allCourses" :key="c.id">
            <td>{{ c.id }}</td><td>{{ c.name }}</td><td>{{ c.teacherId }}</td><td>{{ c.term || '-' }}</td>
            <td><button class="btn btn-success btn-sm" @click="join(c.id)">加入课程</button></td>
          </tr>
        </tbody>
      </table>
    </div>
  </Layout>
</template>
