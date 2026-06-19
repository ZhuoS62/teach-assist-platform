<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import Layout from '@/components/Layout.vue'
import { useAuthStore } from '@/stores/auth'
import { courseApi } from '@/api/course'
import { attendanceApi } from '@/api/attendance'
import type { Course, Attendance, AttendanceRecord } from '@/types'

const auth = useAuthStore()
const courses = ref<Course[]>([])
const selectedCourseId = ref<number>(0)
const attendances = ref<Attendance[]>([])
const myRecords = ref<AttendanceRecord[]>([])
const checkinCodes = ref<Record<number, string>>({})
const checkinMsgs = ref<Record<number, { text: string; ok: boolean }>>({})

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
  const res = await attendanceApi.list(selectedCourseId.value)
  if (res.data.code === 200) attendances.value = res.data.data || []
  myRecords.value = []
  checkinMsgs.value = {}
  checkinCodes.value = {}

  const results = await Promise.all(
    attendances.value.map(a => attendanceApi.records(selectedCourseId.value, a.id))
  )
  for (const rr of results) {
    if (rr.data.code === 200) {
      const mine = (rr.data.data || []).filter(r => r.studentId === auth.userId)
      myRecords.value.push(...mine)
    }
  }
}

const activeAttendances = ref<Attendance[]>([])
watch(attendances, () => {
  activeAttendances.value = attendances.value.filter(a => a.status === 1)
})

function expireTime(a: Attendance) {
  if (!a.startTime) return ''
  const d = new Date(a.startTime)
  d.setHours(d.getHours() + 1)
  return d.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

function attendanceCode(attId: number) {
  return attendances.value.find(a => a.id === attId)?.code || attId
}

function isExpired(a: Attendance) {
  if (!a.startTime) return false
  const expire = new Date(a.startTime)
  expire.setHours(expire.getHours() + 1)
  return Date.now() > expire.getTime()
}

async function doCheckIn(attId: number) {
  const code = checkinCodes.value[attId] || ''
  if (!code) return
  const res = await attendanceApi.checkIn(selectedCourseId.value, attId, code)
  if (res.data.code === 200) {
    const time = res.data.data?.checkTime?.substring(0, 19) || ''
    checkinMsgs.value[attId] = { text: `签到成功! ${time}`, ok: true }
    checkinCodes.value[attId] = ''
    loadData()
    setTimeout(() => { delete checkinMsgs.value[attId] }, 3000)
  } else {
    checkinMsgs.value[attId] = { text: res.data.message, ok: false }
  }
}
</script>

<template>
  <Layout>
    <div class="form-group"><label>选择课程</label><select v-model.number="selectedCourseId"><option :value="0">请选择课程</option><option v-for="c in courses" :key="c.id" :value="c.id">{{ c.name }}</option></select></div>
    <div v-if="activeAttendances.length" class="card" style="border:2px solid #22c55e">
      <h3>🔔 进行中的签到</h3>
      <div v-for="a in activeAttendances" :key="a.id" style="margin-bottom:12px">
        <p style="color:#64748b;margin-bottom:8px">
          签到码: <strong style="color:#22c55e;font-size:20px">{{ a.code }}</strong>
          | 开始: {{ a.startTime?.substring(0,19) }}
          | 过期: <span :style="{color: isExpired(a)?'#ef4444':'#f59e0b'}">{{ expireTime(a) }}</span>
          <span v-if="isExpired(a)" style="color:#ef4444;font-weight:500">（已过期）</span>
        </p>
        <div style="display:flex;gap:8px">
          <input v-model="checkinCodes[a.id]" placeholder="输入签到码" style="flex:1;max-width:250px" :disabled="isExpired(a)" />
          <button class="btn btn-success" @click="doCheckIn(a.id)" :disabled="isExpired(a)">立即签到</button>
        </div>
        <p v-if="checkinMsgs[a.id]" style="margin-top:8px;font-weight:600;font-size:15px"
           :style="{color: checkinMsgs[a.id].ok ? '#16a34a' : '#dc2626'}">
           {{ checkinMsgs[a.id].ok ? '✅ ' : '❌ ' }}{{ checkinMsgs[a.id].text }}
        </p>
      </div>
    </div>
    <div class="card"><h3>我的签到记录</h3>
      <table><thead><tr><th>签到码</th><th>签到时间</th><th>状态</th></tr></thead>
        <tbody><tr v-if="myRecords.length===0"><td colspan="3" class="empty">暂无签到记录</td></tr>
          <tr v-for="r in myRecords" :key="r.id"><td>{{ attendanceCode(r.attendanceId) }}</td><td>{{ r.checkTime?.substring(0,19) }}</td><td><span :class="['badge', r.status==='NORMAL'?'badge-green':'badge-red']">{{ r.status === 'NORMAL' ? '成功' : '失败' }}</span></td></tr></tbody>
      </table>
    </div>
  </Layout>
</template>
