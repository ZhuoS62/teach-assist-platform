<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import Layout from '@/components/Layout.vue'
import { courseApi } from '@/api/course'
import { videoApi } from '@/api/video'
import type { Course, Video } from '@/types'

const courses = ref<Course[]>([])
const selectedCourseId = ref<number>(0)
const videos = ref<Video[]>([])
const playingVideo = ref<Video | null>(null)

onMounted(async () => {
  const res = await courseApi.myLearn()
  if (res.data.code === 200) {
    courses.value = res.data.data || []
    const def = courses.value.find(c => c.name === 'Java企业级开发')
    if (def) selectedCourseId.value = def.id
  }
})

watch(selectedCourseId, loadVideos)

async function loadVideos() {
  if (!selectedCourseId.value) return
  playingVideo.value = null
  const res = await videoApi.pageByCourse(selectedCourseId.value, 1, 100)
  if (res.data.code === 200) videos.value = res.data.data?.records || []
}

function play(v: Video) {
  playingVideo.value = v
}

function formatDuration(seconds: number) {
  if (!seconds) return '-'
  const m = Math.floor(seconds / 60)
  const s = seconds % 60
  return `${m}:${s.toString().padStart(2, '0')}`
}
</script>

<template>
  <Layout>
    <div class="toolbar"><h2>课程视频</h2></div>
    <div class="form-group">
      <label>选择课程</label>
      <select v-model.number="selectedCourseId">
        <option :value="0">请选择课程</option>
        <option v-for="c in courses" :key="c.id" :value="c.id">{{ c.name }}</option>
      </select>
    </div>
    <div class="card" v-if="playingVideo">
      <h3>🎬 正在播放：{{ playingVideo.title }}</h3>
      <video :src="playingVideo.url" controls style="width:100%;max-height:480px;background:#000"></video>
      <p style="margin-top:8px;color:#666">{{ playingVideo.description }}</p>
    </div>
    <div class="card">
      <h3>视频列表</h3>
      <table>
        <thead><tr><th>序号</th><th>标题</th><th>描述</th><th>时长</th><th>操作</th></tr></thead>
        <tbody>
          <tr v-if="videos.length === 0"><td colspan="5" class="empty">暂无视频</td></tr>
          <tr v-for="v in videos" :key="v.id">
            <td>{{ v.sortOrder }}</td>
            <td>{{ v.title }}</td>
            <td>{{ v.description || '-' }}</td>
            <td>{{ formatDuration(v.duration) }}</td>
            <td><button class="btn btn-primary btn-sm" @click="play(v)">▶ 播放</button></td>
          </tr>
        </tbody>
      </table>
    </div>
  </Layout>
</template>
