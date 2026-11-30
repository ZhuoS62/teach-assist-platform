<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import Layout from '@/components/Layout.vue'
import { courseApi } from '@/api/course'
import { attendanceApi } from '@/api/attendance'
import type { Course, Attendance, AttendanceRecord } from '@/types'

const courses = ref<Course[]>([])
const selectedCourseId = ref<number>(0)
const attendances = ref<Attendance[]>([])
const records = ref<AttendanceRecord[]>([])
const showModal = ref(false)
const code = ref('')

onMounted(async () => {
  const res = await courseApi.myTeach()
  if (res.data.code === 200) {
    courses.value = res.data.data || []
    const def = courses.value.find(c => c.name === 'Java企业级开发')
    if (def) selectedCourseId.value = def.id
  }
})

watch(selectedCourseId, loadAttendances)

async function loadAttendances() {
  if (!selectedCourseId.value) return
  const res = await attendanceApi.list(selectedCourseId.value)
  if (res.data.code === 200) attendances.value = res.data.data || []
}

async function loadRecords(attId: number) {
  const res = await attendanceApi.records(selectedCourseId.value, attId)
  if (res.data.code === 200) records.value = res.data.data || []
}

async function start() {
  if (!selectedCourseId.value || !code.value) return
  const res = await attendanceApi.start(selectedCourseId.value, { code: code.value } as Attendance)
  if (res.data.code === 200) { showModal.value = false; code.value = ''; loadAttendances() }
  else alert(res.data.message)
}

async function end(attId: number) {
  await attendanceApi.end(selectedCourseId.value, attId)
  loadAttendances()
}
</script>

<template>
  <Layout>
    <div class="toolbar"><h2>签到管理</h2><button class="btn btn-primary" @click="showModal=true" v-if="selectedCourseId">+ 发起签到</button></div>
    <div class="form-group"><label>选择课程</label><select v-model.number="selectedCourseId"><option :value="0">请选择课程</option><option v-for="c in courses" :key="c.id" :value="c.id">{{ c.name }}</option></select></div>
    <div class="card"><h3>签到列表</h3>
      <table><thead><tr><th>签到码</th><th>开始时间</th><th>结束时间</th><th>状态</th><th>操作</th></tr></thead>
        <tbody><tr v-if="attendances.length===0"><td colspan="5" class="empty">暂无签到</td></tr>
          <tr v-for="a in attendances" :key="a.id">
            <td>{{ a.code }}</td><td>{{ a.startTime?.substring(0,19) }}</td><td>{{ a.endTime?.substring(0,19) || '进行中' }}</td>
            <td><span :class="['badge', a.status===1?'badge-green':'badge-red']">{{ a.status === 1 ? '进行中' : '已结束' }}</span></td>
            <td>
              <button class="btn btn-outline btn-sm" @click="loadRecords(a.id)">查看记录</button>
              <button v-if="a.status===1" class="btn btn-danger btn-sm" style="margin-left:4px" @click="end(a.id)">结束</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    <div class="card" v-if="records.length"><h3>签到明细</h3>
      <table><thead><tr><th>学生姓名</th><th>签到时间</th><th>状态</th></tr></thead>
        <tbody><tr v-for="r in records" :key="r.id"><td>{{ r.studentName || '学生' + r.studentId }}</td><td>{{ r.checkTime?.substring(0,19) }}</td><td><span :class="['badge', r.status==='NORMAL'?'badge-green':'badge-red']">{{ r.status === 'NORMAL' ? '成功' : '失败' }}</span></td></tr></tbody></table>
    </div>
    <div v-if="showModal" class="modal-overlay" @click.self="showModal=false">
      <div class="modal-box"><h3>发起签到</h3>
        <div class="form-group"><label>签到码</label><input v-model="code" placeholder="如：2024" /></div>
        <div class="modal-actions"><button class="btn btn-outline" @click="showModal=false">取消</button><button class="btn btn-primary" @click="start">发起</button></div>
      </div>
    </div>
  </Layout>
</template>
