<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import Layout from '@/components/Layout.vue'
import { courseApi } from '@/api/course'
import { homeworkApi } from '@/api/homework'
import { peerReviewApi } from '@/api/peerReview'
import type { Course, Homework, PeerReview } from '@/types'

const courses = ref<Course[]>([])
const selectedCourseId = ref<number>(0)
const homeworks = ref<Homework[]>([])
const selectedHomeworkId = ref<number>(0)
const myReviews = ref<PeerReview[]>([])

const showReview = ref(false)
const reviewing = ref<PeerReview | null>(null)
const reviewForm = ref({ score: 0, comment: '' })

onMounted(async () => {
  const res = await courseApi.myLearn()
  if (res.data.code === 200) {
    courses.value = res.data.data || []
    const def = courses.value.find(c => c.name === 'Java企业级开发')
    if (def) selectedCourseId.value = def.id
  }
})

watch(selectedCourseId, async () => {
  selectedHomeworkId.value = 0
  myReviews.value = []
  if (!selectedCourseId.value) return
  const res = await homeworkApi.pageByCourse(selectedCourseId.value, 1, 100)
  if (res.data.code === 200) {
    homeworks.value = (res.data.data?.records || []).filter(h => h.enablePeerReview === 1)
  }
})

watch(selectedHomeworkId, loadMyReviews)

async function loadMyReviews() {
  if (!selectedHomeworkId.value) return
  const res = await peerReviewApi.myReviews(selectedHomeworkId.value)
  if (res.data.code === 200) myReviews.value = res.data.data || []
}

function openReview(r: PeerReview) {
  reviewing.value = r
  reviewForm.value = { score: r.score ?? 0, comment: r.comment ?? '' }
  showReview.value = true
}

async function submitReview() {
  if (!reviewing.value) return
  if (reviewForm.value.score < 0 || reviewForm.value.score > 100) {
    alert('分数应在 0-100 之间')
    return
  }
  const res = await peerReviewApi.submitReview(
    selectedHomeworkId.value,
    reviewing.value.id,
    reviewForm.value
  )
  if (res.data.code === 200) {
    alert('评分提交成功')
    showReview.value = false
    loadMyReviews()
  } else {
    alert(res.data.message)
  }
}
</script>

<template>
  <Layout>
    <div class="toolbar"><h2>互改作业</h2></div>
    <div class="form-group">
      <label>选择课程</label>
      <select v-model.number="selectedCourseId">
        <option :value="0">请选择课程</option>
        <option v-for="c in courses" :key="c.id" :value="c.id">{{ c.name }}</option>
      </select>
    </div>
    <div class="form-group" v-if="selectedCourseId">
      <label>选择需互改的作业</label>
      <select v-model.number="selectedHomeworkId">
        <option :value="0">请选择作业</option>
        <option v-for="h in homeworks" :key="h.id" :value="h.id">{{ h.title }}</option>
      </select>
    </div>
    <div class="card" v-if="selectedHomeworkId">
      <h3>我的互改任务</h3>
      <table>
        <thead><tr><th>被评学生ID</th><th>提交ID</th><th>当前评分</th><th>评语</th><th>评阅时间</th><th>操作</th></tr></thead>
        <tbody>
          <tr v-if="myReviews.length === 0"><td colspan="6" class="empty">暂无互改任务</td></tr>
          <tr v-for="r in myReviews" :key="r.id">
            <td>{{ r.revieweeId }}</td>
            <td>{{ r.submissionId }}</td>
            <td>{{ r.score ?? '未评' }}</td>
            <td>{{ r.comment || '-' }}</td>
            <td>{{ r.reviewTime?.substring(0, 19) || '-' }}</td>
            <td>
              <button class="btn btn-primary btn-sm" @click="openReview(r)">
                {{ r.score != null ? '修改' : '评阅' }}
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    <div v-if="showReview" class="modal-overlay" @click.self="showReview = false">
      <div class="modal-box">
        <h3>互改评分</h3>
        <div class="form-group"><label>分数 (0-100)</label><input type="number" v-model.number="reviewForm.score" min="0" max="100" /></div>
        <div class="form-group"><label>评语</label><textarea v-model="reviewForm.comment" rows="4"></textarea></div>
        <div class="modal-actions">
          <button class="btn btn-outline" @click="showReview = false">取消</button>
          <button class="btn btn-primary" @click="submitReview">提交评分</button>
        </div>
      </div>
    </div>
  </Layout>
</template>
