<script setup lang="ts">
import { ref, nextTick, watch, onMounted } from 'vue'
import Layout from '@/components/Layout.vue'
import { aiApi } from '@/api/ai'
import { courseApi } from '@/api/course'
import type { Course } from '@/types'

interface Message {
  role: 'user' | 'ai'
  content: string
}

const messages = ref<Message[]>([])
const input = ref('')
const sending = ref(false)
const courses = ref<Course[]>([])
const selectedCourseId = ref<number | undefined>(undefined)

async function loadCourses() {
  const role = localStorage.getItem('role')
  try {
    if (role === 'TEACHER') {
      const res = await courseApi.myTeach()
      if (res.data.code === 200) {
    courses.value = res.data.data || []
    const def = courses.value.find(c => c.name === 'Java企业级开发')
    if (def) selectedCourseId.value = def.id
  }
    } else {
      const res = await courseApi.myLearn()
      if (res.data.code === 200) {
    courses.value = res.data.data || []
    const def = courses.value.find(c => c.name === 'Java企业级开发')
    if (def) selectedCourseId.value = def.id
  }
    }
  } catch { /* ignore */ }
}

async function loadHistory() {
  try {
    const res = await aiApi.history(selectedCourseId.value)
    if (res.data.code === 200 && res.data.data) {
      messages.value = res.data.data.map((m: { role: string; content: string }) => ({
        role: m.role as 'user' | 'ai',
        content: m.content,
      }))
    }
  } catch { /* ignore */ }
}

// 切换课程时重新加载历史
watch(selectedCourseId, () => {
  if (selectedCourseId.value) loadHistory()
  else messages.value = []
})

onMounted(() => {
  loadCourses()
})

async function send() {
  const q = input.value.trim()
  if (!q || sending.value) return
  sending.value = true
  messages.value.push({ role: 'user', content: q })
  input.value = ''
  await nextTick()
  scrollBottom()

  try {
    const res = await aiApi.chat({
      question: q,
      courseId: selectedCourseId.value,
    })
    if (res.data.code === 200) {
      messages.value.push({ role: 'ai', content: res.data.data.answer })
    } else {
      messages.value.push({ role: 'ai', content: '抱歉，AI服务返回异常：' + res.data.message })
    }
  } catch {
    messages.value.push({ role: 'ai', content: '抱歉，AI服务暂时不可用，请稍后再试。' })
  } finally {
    sending.value = false
    await nextTick()
    scrollBottom()
  }
}

function scrollBottom() {
  const el = document.querySelector('.chat-box')
  if (el) el.scrollTop = el.scrollHeight
}
</script>

<template>
  <Layout>
    <div class="chat-container">
      <div class="chat-toolbar">
        <h3>AI 助教</h3>
        <select v-model="selectedCourseId" class="course-select">
          <option :value="undefined">通用问答</option>
          <option v-for="c in courses" :key="c.id" :value="c.id">{{ c.name }}</option>
        </select>
      </div>

      <div class="chat-box">
        <div v-if="!selectedCourseId" class="chat-empty">
          <div class="empty-icon">🤖</div>
          <p>请先选择一个课程，开始对话</p>
        </div>
        <div v-else-if="messages.length === 0" class="chat-empty">
          <div class="empty-icon">🤖</div>
          <p>你好！我是 AI 助教，有什么问题尽管问我。</p>
        </div>
        <div v-for="(m, i) in messages" :key="i" :class="['message', m.role]">
          <div class="avatar">{{ m.role === 'ai' ? '🤖' : '👤' }}</div>
          <div class="bubble">{{ m.content }}</div>
        </div>
        <div v-if="sending" class="message ai">
          <div class="avatar">🤖</div>
          <div class="bubble typing">思考中...</div>
        </div>
      </div>

      <div class="chat-input" v-if="selectedCourseId">
        <input
          v-model="input"
          @keyup.enter="send"
          placeholder="输入你的问题，按 Enter 发送..."
          :disabled="sending"
        />
        <button @click="send" :disabled="sending || !input.trim()">发送</button>
      </div>
    </div>
  </Layout>
</template>

<style scoped>
.chat-container {
  height: calc(100vh - 104px);
  display: flex;
  flex-direction: column;
}

.chat-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.chat-toolbar h3 {
  font-size: 18px;
  color: #1e293b;
}

.course-select {
  padding: 6px 12px;
  border: 1px solid #e2e8f0;
  border-radius: 6px;
  font-size: 13px;
  color: #475569;
  background: #fff;
  outline: none;
}

.course-select:focus {
  border-color: #3b82f6;
}

.chat-box {
  flex: 1;
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
  padding: 20px;
  overflow-y: auto;
  margin-bottom: 16px;
}

.chat-empty {
  text-align: center;
  padding: 60px 20px;
  color: #94a3b8;
}

.chat-empty .empty-icon {
  font-size: 48px;
  margin-bottom: 12px;
}

.message {
  display: flex;
  gap: 10px;
  margin-bottom: 16px;
}

.message.user { flex-direction: row-reverse; }

.message .avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  flex-shrink: 0;
}

.message .bubble {
  max-width: 70%;
  padding: 12px 16px;
  border-radius: 12px;
  font-size: 14px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-word;
}

.message.user .bubble {
  background: #3b82f6;
  color: #fff;
  border-bottom-right-radius: 4px;
}

.message.ai .bubble {
  background: #f1f5f9;
  color: #334155;
  border-bottom-left-radius: 4px;
}

.message.ai .bubble.typing {
  color: #94a3b8;
  font-style: italic;
}

.chat-input {
  display: flex;
  gap: 10px;
}

.chat-input input {
  flex: 1;
  padding: 12px 16px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  font-size: 14px;
  outline: none;
  transition: border-color 0.2s;
}

.chat-input input:focus {
  border-color: #3b82f6;
  box-shadow: 0 0 0 3px rgba(59,130,246,0.1);
}

.chat-input button {
  padding: 12px 24px;
  background: #3b82f6;
  color: #fff;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: background 0.2s;
}

.chat-input button:hover:not(:disabled) { background: #2563eb; }
.chat-input button:disabled { background: #94a3b8; cursor: not-allowed; }
</style>
