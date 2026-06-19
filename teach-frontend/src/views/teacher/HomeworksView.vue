<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import Layout from '@/components/Layout.vue'
import { courseApi } from '@/api/course'
import { homeworkApi } from '@/api/homework'
import { peerReviewApi } from '@/api/peerReview'
import { fileApi } from '@/api/file'
import type { Course, Homework, HomeworkSubmission } from '@/types'

const courses = ref<Course[]>([])
const selectedCourseId = ref<number>(0)
const homeworks = ref<Homework[]>([])
const submissions = ref<HomeworkSubmission[]>([])
const showModal = ref(false)
const uploading = ref(false)
const form = ref({ title: '', description: '', deadline: '', attachmentUrl: '', enablePeerReview: 1 })

onMounted(async () => {
  const res = await courseApi.myTeach()
  if (res.data.code === 200) {
    courses.value = res.data.data || []
    const def = courses.value.find(c => c.name === 'Java企业级开发')
    if (def) selectedCourseId.value = def.id
  }
})

watch(selectedCourseId, loadHomeworks)

async function loadHomeworks() {
  if (!selectedCourseId.value) return
  const res = await homeworkApi.pageByCourse(selectedCourseId.value, 1, 100)
  if (res.data.code === 200) homeworks.value = res.data.data?.records || []
}

async function loadSubmissions(hwId: number) {
  const res = await homeworkApi.submissions(hwId, 1, 100)
  if (res.data.code === 200) submissions.value = res.data.data?.records || []
}

async function onFileChange(e: Event) {
  const file = (e.target as HTMLInputElement).files?.[0]
  if (!file) return
  uploading.value = true
  try {
    const res = await fileApi.upload(file)
    if (res.data.code === 200) form.value.attachmentUrl = res.data.data
    else alert(res.data.message)
  } finally { uploading.value = false }
}

async function publish() {
  if (!selectedCourseId.value) return
  await homeworkApi.publish(selectedCourseId.value, { ...form.value, id: 0, courseId: selectedCourseId.value } as Homework)
  showModal.value = false
  form.value = { title: '', description: '', deadline: '', attachmentUrl: '', enablePeerReview: 1 }
  loadHomeworks()
}

async function assignPeerReview(hwId: number) {
  const res = await peerReviewApi.assign(hwId)
  if (res.data.code === 200) alert('互改分配成功')
  else alert(res.data.message)
}

async function delHomework(id: number) {
  if (!confirm('确定删除？')) return
  await homeworkApi.delete(id)
  loadHomeworks()
}
</script>

<template>
  <Layout>
    <div class="toolbar"><h2>作业管理</h2><button class="btn btn-primary" @click="showModal = true" v-if="selectedCourseId">+ 发布作业</button></div>
    <div class="form-group"><label>选择课程</label><select v-model.number="selectedCourseId"><option :value="0">请选择课程</option><option v-for="c in courses" :key="c.id" :value="c.id">{{ c.name }}</option></select></div>
    <div class="card"><h3>作业列表</h3>
      <table><thead><tr><th>标题</th><th>截止时间</th><th>互改</th><th>操作</th></tr></thead>
        <tbody><tr v-if="homeworks.length===0"><td colspan="4" class="empty">暂无作业</td></tr>
          <tr v-for="h in homeworks" :key="h.id">
            <td>{{ h.title }}</td><td>{{ h.deadline || '-' }}</td>
            <td><span :class="['badge', h.enablePeerReview===1?'badge-green':'badge-red']">{{ h.enablePeerReview === 1 ? '开启' : '关闭' }}</span></td>
            <td>
              <button class="btn btn-outline btn-sm" @click="loadSubmissions(h.id)">查看提交</button>
              <button v-if="h.enablePeerReview===1" class="btn btn-success btn-sm" style="margin-left:4px" @click="assignPeerReview(h.id)">分配互改</button>
              <button class="btn btn-danger btn-sm" style="margin-left:4px" @click="delHomework(h.id)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    <div class="card" v-if="submissions.length"><h3>提交列表</h3>
      <table><thead><tr><th>学生ID</th><th>提交时间</th><th>分数</th><th>评语</th></tr></thead>
        <tbody><tr v-for="s in submissions" :key="s.id"><td>{{ s.studentId }}</td><td>{{ s.submitTime?.substring(0,19) }}</td><td>{{ s.score ?? '未评分' }}</td><td>{{ s.comment || '-' }}</td></tr></tbody></table>
    </div>
    <div v-if="showModal" class="modal-overlay" @click.self="showModal=false">
      <div class="modal-box"><h3>发布作业</h3>
        <div class="form-group"><label>标题</label><input v-model="form.title" /></div>
        <div class="form-group"><label>描述</label><textarea v-model="form.description" rows="3"></textarea></div>
        <div class="form-group"><label>截止时间</label><input type="datetime-local" v-model="form.deadline" /></div>
        <div class="form-group">
          <label>作业附件</label>
          <input type="file" @change="onFileChange" :disabled="uploading" />
          <small v-if="uploading">上传中...</small>
          <small v-if="form.attachmentUrl">已上传：{{ form.attachmentUrl }}</small>
        </div>
        <div class="form-group"><label>开启互改</label><select v-model.number="form.enablePeerReview"><option :value="1">是</option><option :value="0">否</option></select></div>
        <div class="modal-actions"><button class="btn btn-outline" @click="showModal=false">取消</button><button class="btn btn-primary" @click="publish">发布</button></div>
      </div>
    </div>
  </Layout>
</template>
