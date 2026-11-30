<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import Layout from '@/components/Layout.vue'
import { courseApi } from '@/api/course'
import { videoApi } from '@/api/video'
import { fileApi } from '@/api/file'
import type { Course, Video } from '@/types'

const courses = ref<Course[]>([])
const selectedCourseId = ref<number>(0)
const videos = ref<Video[]>([])
const showModal = ref(false)
const uploading = ref(false)
const form = ref({ title: '', description: '', url: '', duration: 0, sortOrder: 0 })

async function getVideoDuration(file: File): Promise<number> {
  return new Promise((resolve) => {
    const video = document.createElement('video')
    video.preload = 'metadata'
    video.onloadedmetadata = () => {
      URL.revokeObjectURL(video.src)
      resolve(Math.round(video.duration))
    }
    video.onerror = () => resolve(0)
    video.src = URL.createObjectURL(file)
  })
}

onMounted(async () => {
  const res = await courseApi.myTeach()
  if (res.data.code === 200) {
    courses.value = res.data.data || []
    const def = courses.value.find(c => c.name === 'Java企业级开发')
    if (def) selectedCourseId.value = def.id
  }
})

watch(selectedCourseId, loadVideos)

async function loadVideos() {
  if (!selectedCourseId.value) return
  const res = await videoApi.pageByCourse(selectedCourseId.value, 1, 100)
  if (res.data.code === 200) videos.value = res.data.data?.records || []
}

async function onFileChange(e: Event) {
  const file = (e.target as HTMLInputElement).files?.[0]
  if (!file) return
  // 获取视频时长
  form.value.duration = await getVideoDuration(file)
  uploading.value = true
  try {
    const res = await fileApi.upload(file)
    if (res.data.code === 200) {
      form.value.url = res.data.data
    } else {
      alert(res.data.message)
    }
  } finally {
    uploading.value = false
  }
}

function openCreate() {
  form.value = { title: '', description: '', url: '', duration: 0, sortOrder: videos.value.length + 1 }
  showModal.value = true
}

async function save() {
  if (!form.value.title || !form.value.url) {
    alert('请填写标题并上传视频文件')
    return
  }
  await videoApi.upload(selectedCourseId.value, { ...form.value, courseId: selectedCourseId.value } as Video)
  showModal.value = false
  loadVideos()
}

async function del(id: number) {
  if (!confirm('确定删除该视频？')) return
  await videoApi.delete(selectedCourseId.value, id)
  loadVideos()
}
</script>

<template>
  <Layout>
    <div class="toolbar">
      <h2>视频管理</h2>
      <button class="btn btn-primary" @click="openCreate" v-if="selectedCourseId">+ 上传视频</button>
    </div>
    <div class="form-group">
      <label>选择课程</label>
      <select v-model.number="selectedCourseId">
        <option :value="0">请选择课程</option>
        <option v-for="c in courses" :key="c.id" :value="c.id">{{ c.name }}</option>
      </select>
    </div>
    <div class="card">
      <h3>视频列表</h3>
      <table>
        <thead><tr><th>排序</th><th>标题</th><th>描述</th><th>时长</th><th>操作</th></tr></thead>
        <tbody>
          <tr v-if="videos.length === 0"><td colspan="5" class="empty">暂无视频</td></tr>
          <tr v-for="v in videos" :key="v.id">
            <td>{{ v.sortOrder }}</td>
            <td>{{ v.title }}</td>
            <td>{{ v.description || '-' }}</td>
            <td>{{ v.duration ? Math.floor(v.duration/60)+':'+String(v.duration%60).padStart(2,'0') : '-' }}</td>
            <td>
              <a class="btn btn-outline btn-sm" :href="v.url" target="_blank">预览</a>
              <button class="btn btn-danger btn-sm" style="margin-left:4px" @click="del(v.id)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    <div v-if="showModal" class="modal-overlay" @click.self="showModal = false">
      <div class="modal-box">
        <h3>上传视频</h3>
        <div class="form-group"><label>标题</label><input v-model="form.title" /></div>
        <div class="form-group"><label>描述</label><textarea v-model="form.description" rows="3"></textarea></div>
        <div class="form-group">
          <label>视频文件</label>
          <input type="file" accept="video/*" @change="onFileChange" :disabled="uploading" />
          <small v-if="uploading">上传中...</small>
          <small v-if="form.url">已上传，时长：{{ form.duration }}秒</small>
        </div>
        <div class="modal-actions">
          <button class="btn btn-outline" @click="showModal = false">取消</button>
          <button class="btn btn-primary" @click="save">保存</button>
        </div>
      </div>
    </div>
  </Layout>
</template>
