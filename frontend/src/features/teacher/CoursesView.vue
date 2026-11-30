<script setup lang="ts">
import { ref, onMounted } from 'vue'
import Layout from '@/components/Layout.vue'
import { courseApi } from '@/api/course'
import type { Course } from '@/types'

const courses = ref<Course[]>([])
const showModal = ref(false)
const editingId = ref(0)
const form = ref({ name: '', description: '', term: '' })

onMounted(loadCourses)

async function loadCourses() {
  const res = await courseApi.myTeach()
  if (res.data.code === 200) courses.value = res.data.data || []
}

function openCreate() {
  editingId.value = 0
  form.value = { name: '', description: '', term: '' }
  showModal.value = true
}

function openEdit(c: Course) {
  editingId.value = c.id
  form.value = { name: c.name, description: c.description || '', term: c.term || '' }
  showModal.value = true
}

async function save() {
  if (editingId.value) {
    await courseApi.update(editingId.value, form.value)
  } else {
    await courseApi.create(form.value)
  }
  showModal.value = false
  loadCourses()
}

async function del(id: number) {
  if (!confirm('确定删除该课程？')) return
  await courseApi.delete(id)
  loadCourses()
}
</script>

<template>
  <Layout>
    <div class="toolbar"><h2>课程管理</h2><button class="btn btn-primary" @click="openCreate">+ 创建课程</button></div>
    <div class="card">
      <table>
        <thead><tr><th>ID</th><th>课程名称</th><th>学期</th><th>描述</th><th>操作</th></tr></thead>
        <tbody>
          <tr v-if="courses.length === 0"><td colspan="5" class="empty">暂无课程</td></tr>
          <tr v-for="c in courses" :key="c.id">
            <td>{{ c.id }}</td><td>{{ c.name }}</td><td>{{ c.term || '-' }}</td><td>{{ c.description || '-' }}</td>
            <td>
              <button class="btn btn-outline btn-sm" @click="openEdit(c)">编辑</button>
              <button class="btn btn-danger btn-sm" style="margin-left:4px" @click="del(c.id)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    <div v-if="showModal" class="modal-overlay" @click.self="showModal = false">
      <div class="modal-box">
        <h3>{{ editingId ? '编辑课程' : '创建课程' }}</h3>
        <div class="form-group"><label>课程名称</label><input v-model="form.name" /></div>
        <div class="form-group"><label>描述</label><textarea v-model="form.description" rows="3"></textarea></div>
        <div class="form-group"><label>学期</label><input v-model="form.term" placeholder="如：2026春季学期" /></div>
        <div class="modal-actions">
          <button class="btn btn-outline" @click="showModal = false">取消</button>
          <button class="btn btn-primary" @click="save">保存</button>
        </div>
      </div>
    </div>
  </Layout>
</template>
