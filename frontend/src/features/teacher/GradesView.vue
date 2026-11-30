<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import Layout from '@/components/Layout.vue'
import { courseApi } from '@/api/course'
import { gradeApi } from '@/api/grade'
import type { Course, Grade } from '@/types'

const courses = ref<Course[]>([])
const selectedCourseId = ref<number>(0)
const grades = ref<Grade[]>([])
const calculating = ref(false)

onMounted(async () => {
  const res = await courseApi.myTeach()
  if (res.data.code === 200) {
    courses.value = res.data.data || []
    const def = courses.value.find(c => c.name === 'Java企业级开发')
    if (def) selectedCourseId.value = def.id
  }
})

watch(selectedCourseId, loadGrades)

async function loadGrades() {
  if (!selectedCourseId.value) return
  const res = await gradeApi.listByCourse(selectedCourseId.value)
  if (res.data.code === 200) grades.value = res.data.data || []
}

async function recalculate() {
  if (!selectedCourseId.value) return
  calculating.value = true
  try {
    const res = await gradeApi.calculate(selectedCourseId.value)
    if (res.data.code === 200) {
      alert('成绩计算完成')
      loadGrades()
    } else {
      alert(res.data.message)
    }
  } finally {
    calculating.value = false
  }
}
</script>

<template>
  <Layout>
    <div class="toolbar">
      <h2>成绩管理</h2>
      <button class="btn btn-primary" @click="recalculate" v-if="selectedCourseId" :disabled="calculating">
        {{ calculating ? '计算中...' : '🔄 重新计算成绩' }}
      </button>
    </div>
    <div class="form-group">
      <label>选择课程</label>
      <select v-model.number="selectedCourseId">
        <option :value="0">请选择课程</option>
        <option v-for="c in courses" :key="c.id" :value="c.id">{{ c.name }}</option>
      </select>
    </div>
    <div class="card">
      <h3>学生成绩列表</h3>
      <table>
        <thead>
          <tr><th>学生姓名</th><th>作业平均分</th><th>签到率</th><th>最终成绩</th><th>等级</th></tr>
        </thead>
        <tbody>
          <tr v-if="grades.length === 0"><td colspan="5" class="empty">暂无成绩，请先计算</td></tr>
          <tr v-for="g in grades" :key="g.id">
            <td>{{ g.studentName || '学生' + g.studentId }}</td>
            <td>{{ g.homeworkScoreAvg?.toFixed(1) }}</td>
            <td>{{ g.attendanceRate }}%</td>
            <td><strong>{{ g.finalScore?.toFixed(1) }}</strong></td>
            <td>
              <span class="badge" :class="{
                'badge-green': g.finalScore >= 85,
                'badge-blue': g.finalScore >= 60 && g.finalScore < 85,
                'badge-red': g.finalScore < 60
              }">
                {{ g.finalScore >= 85 ? '优秀' : g.finalScore >= 60 ? '合格' : '不合格' }}
              </span>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </Layout>
</template>
