<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import Layout from '@/components/Layout.vue'
import { courseApi } from '@/api/course'
import { coursewareApi } from '@/api/courseware'
import type { Course, Courseware } from '@/types'

const courses = ref<Course[]>([])
const selectedCourseId = ref<number>(0)
const coursewares = ref<Courseware[]>([])

onMounted(async () => {
  const res = await courseApi.myLearn()
  if (res.data.code === 200) {
    courses.value = res.data.data || []
    const def = courses.value.find(c => c.name === 'Java企业级开发')
    if (def) selectedCourseId.value = def.id
  }
})

watch(selectedCourseId, loadCoursewares)

async function loadCoursewares() {
  if (!selectedCourseId.value) return
  const res = await coursewareApi.pageByCourse(selectedCourseId.value, 1, 100)
  if (res.data.code === 200) coursewares.value = res.data.data?.records || []
}

function formatSize(size: number) {
  if (!size) return '-'
  if (size < 1024) return size + ' B'
  if (size < 1048576) return (size / 1024).toFixed(2) + ' KB'
  return (size / 1048576).toFixed(2) + ' MB'
}

function fileIcon(type: string) {
  const t = (type || '').toLowerCase()
  if (['ppt', 'pptx'].includes(t)) return '📊'
  if (['doc', 'docx'].includes(t)) return '📄'
  if (['pdf'].includes(t)) return '📕'
  if (['xls', 'xlsx'].includes(t)) return '📈'
  if (['zip', 'rar', '7z'].includes(t)) return '🗜️'
  return '📁'
}

function downloadUrl(fileUrl: string) {
  const filename = fileUrl.substring(fileUrl.lastIndexOf('/') + 1)
  return `/api/v1/files/${filename}`
}
</script>

<template>
  <Layout>
    <div class="toolbar"><h2>课件下载</h2></div>
    <div class="form-group">
      <label>选择课程</label>
      <select v-model.number="selectedCourseId">
        <option :value="0">请选择课程</option>
        <option v-for="c in courses" :key="c.id" :value="c.id">{{ c.name }}</option>
      </select>
    </div>
    <div class="card">
      <h3>课件列表</h3>
      <table>
        <thead><tr><th>类型</th><th>标题</th><th>描述</th><th>大小</th><th>操作</th></tr></thead>
        <tbody>
          <tr v-if="coursewares.length === 0"><td colspan="5" class="empty">暂无课件</td></tr>
          <tr v-for="cw in coursewares" :key="cw.id">
            <td>{{ fileIcon(cw.fileType) }} {{ cw.fileType }}</td>
            <td>{{ cw.title }}</td>
            <td>{{ cw.description || '-' }}</td>
            <td>{{ formatSize(cw.fileSize) }}</td>
            <td><a class="btn btn-primary btn-sm" :href="downloadUrl(cw.fileUrl)" download>⬇ 下载</a></td>
          </tr>
        </tbody>
      </table>
    </div>
  </Layout>
</template>
