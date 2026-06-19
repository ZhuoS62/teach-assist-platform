<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import Layout from '@/components/Layout.vue'
import { courseApi } from '@/api/course'
import { homeworkApi } from '@/api/homework'
import { gradeApi } from '@/api/grade'
import { fileApi } from '@/api/file'
import type { Course, Homework, Grade } from '@/types'

const courses = ref<Course[]>([])
const selectedCourseId = ref<number>(0)
const homeworks = ref<Homework[]>([])
const grade = ref<Grade | null>(null)
const showSubmit = ref(false)
const uploading = ref(false)
const submitForm = ref({ homeworkId: 0, attachmentUrl: '', comment: '' })

onMounted(async () => {
  const res = await courseApi.myLearn()
  if (res.data.code === 200) {
    courses.value = res.data.data || []
    const def = courses.value.find(c => c.name === 'Java企业级开发')
    if (def) selectedCourseId.value = def.id
  }
})

watch(selectedCourseId, loadData)

async function loadData() {
  if (!selectedCourseId.value) return
  const [hwRes, gRes] = await Promise.all([
    homeworkApi.pageByCourse(selectedCourseId.value, 1, 100),
    gradeApi.myGrade(selectedCourseId.value)
  ])
  if (hwRes.data.code === 200) homeworks.value = hwRes.data.data?.records || []
  if (gRes.data.code === 200) grade.value = gRes.data.data
}

function openSubmit(hwId: number) {
  submitForm.value = { homeworkId: hwId, attachmentUrl: '', comment: '' }
  showSubmit.value = true
}

async function onFileChange(e: Event) {
  const file = (e.target as HTMLInputElement).files?.[0]
  if (!file) return
  uploading.value = true
  try {
    const res = await fileApi.upload(file)
    if (res.data.code === 200) {
      submitForm.value.attachmentUrl = res.data.data
    } else {
      alert(res.data.message)
    }
  } finally {
    uploading.value = false
  }
}

async function doSubmit() {
  const res = await homeworkApi.submit(submitForm.value.homeworkId, submitForm.value)
  if (res.data.code === 200) { showSubmit.value = false; alert('提交成功') }
  else alert(res.data.message)
}
</script>

<template>
  <Layout>
    <div class="form-group"><label>选择课程</label><select v-model.number="selectedCourseId"><option :value="0">请选择课程</option><option v-for="c in courses" :key="c.id" :value="c.id">{{ c.name }}</option></select></div>
    <div class="card"><h3>作业列表</h3>
      <table><thead><tr><th>作业标题</th><th>截止时间</th><th>描述</th><th>操作</th></tr></thead>
        <tbody><tr v-if="homeworks.length===0"><td colspan="4" class="empty">暂无作业</td></tr>
          <tr v-for="h in homeworks" :key="h.id"><td>{{ h.title }}</td><td>{{ h.deadline || '-' }}</td><td>{{ h.description || '-' }}</td><td><button class="btn btn-primary btn-sm" @click="openSubmit(h.id)">提交</button></td></tr></tbody>
      </table>
    </div>
    <div class="card" v-if="grade"><h3>我的成绩</h3>
      <table><thead><tr><th>作业平均分</th><th>签到率</th><th>最终成绩</th></tr></thead><tbody><tr><td>{{ grade.homeworkScoreAvg }}</td><td>{{ grade.attendanceRate }}%</td><td><strong>{{ grade.finalScore }}</strong></td></tr></tbody></table>
    </div>
    <div v-if="showSubmit" class="modal-overlay" @click.self="showSubmit=false">
      <div class="modal-box"><h3>提交作业</h3>
        <div class="form-group">
          <label>附件上传</label>
          <input type="file" @change="onFileChange" :disabled="uploading" />
          <small v-if="uploading">上传中...</small>
        </div>
        <div class="form-group"><label>或填写附件链接</label><input v-model="submitForm.attachmentUrl" placeholder="输入链接，或上传文件后自动填入" /></div>
        <div class="form-group"><label>备注</label><textarea v-model="submitForm.comment" rows="3" placeholder="提交说明..."></textarea></div>
        <div class="modal-actions"><button class="btn btn-outline" @click="showSubmit=false">取消</button><button class="btn btn-primary" @click="doSubmit">提交</button></div>
      </div>
    </div>
  </Layout>
</template>
