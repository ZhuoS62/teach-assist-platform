<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import Layout from '@/components/Layout.vue'
import { courseApi } from '@/api/course'
import { coursewareApi } from '@/api/courseware'
import { fileApi } from '@/api/file'
import type { Course, Courseware } from '@/types'

const courses = ref<Course[]>([])
const selectedCourseId = ref<number>(0)
const coursewares = ref<Courseware[]>([])
const showModal = ref(false)
const uploading = ref(false)
const form = ref({ title: '', description: '', fileUrl: '', fileType: '', fileSize: 0 })

onMounted(async () => {
  const res = await courseApi.myTeach()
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

async function onFileChange(e: Event) {
  const file = (e.target as HTMLInputElement).files?.[0]
  if (!file) return
  uploading.value = true
  try {
    const res = await fileApi.upload(file)
    if (res.data.code === 200) {
      form.value.fileUrl = res.data.data
      form.value.fileType = file.name.split('.').pop() || ''
      form.value.fileSize = file.size
      alert('课件上传成功')
    } else {
      alert(res.data.message)
    }
  } finally {
    uploading.value = false
  }
}

function openCreate() {
  form.value = { title: '', description: '', fileUrl: '', fileType: '', fileSize: 0 }
  showModal.value = true
}

async function save() {
  if (!form.value.title || !form.value.fileUrl) {
    alert('请填写标题并上传文件')
    return
  }
  await coursewareApi.upload(selectedCourseId.value, { ...form.value, courseId: selectedCourseId.value } as Courseware)
  showModal.value = false
  loadCoursewares()
}

async function del(id: number) {
  if (!confirm('确定删除该课件？')) return
  await coursewareApi.delete(selectedCourseId.value, id)
  loadCoursewares()
}

function formatSize(size: number) {
  if (size < 1024) return size + ' B'
  if (size < 1048576) return (size / 1024).toFixed(2) + ' KB'
  return (size / 1048576).toFixed(2) + ' MB'
}

function downloadUrl(fileUrl: string) {
  const filename = fileUrl.substring(fileUrl.lastIndexOf('/') + 1)
  return `/api/v1/files/${filename}`
}
</script>

<template>
  <Layout>
    <div class="toolbar">
      <h2>课件管理</h2>
      <button class="btn btn-primary" @click="openCreate" v-if="selectedCourseId">+ 上传课件</button>
    </div>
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
        <thead><tr><th>标题</th><th>类型</th><th>大小</th><th>描述</th><th>操作</th></tr></thead>
        <tbody>
          <tr v-if="coursewares.length === 0"><td colspan="5" class="empty">暂无课件</td></tr>
          <tr v-for="cw in coursewares" :key="cw.id">
            <td>{{ cw.title }}</td>
            <td>{{ cw.fileType }}</td>
            <td>{{ formatSize(cw.fileSize) }}</td>
            <td>{{ cw.description || '-' }}</td>
            <td>
              <a class="btn btn-outline btn-sm" :href="downloadUrl(cw.fileUrl)" download>下载</a>
              <button class="btn btn-danger btn-sm" style="margin-left:4px" @click="del(cw.id)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    <div v-if="showModal" class="modal-overlay" @click.self="showModal = false">
      <div class="modal-box">
        <h3>上传课件</h3>
        <div class="form-group"><label>标题</label><input v-model="form.title" /></div>
        <div class="form-group"><label>描述</label><textarea v-model="form.description" rows="3"></textarea></div>
        <div class="form-group">
          <label>课件文件</label>
          <input type="file" @change="onFileChange" :disabled="uploading" />
          <small v-if="uploading">上传中...</small>
          <small v-if="form.fileUrl">已上传，类型：{{ form.fileType }}, 大小：{{ formatSize(form.fileSize) }}</small>
        </div>
        <div class="modal-actions">
          <button class="btn btn-outline" @click="showModal = false">取消</button>
          <button class="btn btn-primary" @click="save">保存</button>
        </div>
      </div>
    </div>
  </Layout>
</template>
