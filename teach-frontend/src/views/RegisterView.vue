<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const auth = useAuthStore()

const username = ref('')
const password = ref('')
const realName = ref('')
const role = ref<'TEACHER' | 'STUDENT'>('STUDENT')
const error = ref('')

async function handleRegister() {
  error.value = ''
  const res = await auth.register({ username: username.value, password: password.value, realName: realName.value, role: role.value })
  if (res.data.code === 200) {
    router.push('/login')
  } else {
    error.value = res.data.message
  }
}
</script>

<template>
  <div class="auth-page">
    <div class="auth-card">
      <h1>注册账号</h1>
      <p class="subtitle">加入高校教辅平台</p>
      <form @submit.prevent="handleRegister">
        <div class="form-group">
          <label>用户名</label>
          <input v-model="username" placeholder="请输入用户名" required />
        </div>
        <div class="form-group">
          <label>密码</label>
          <input v-model="password" type="password" placeholder="请输入密码" required />
        </div>
        <div class="form-group">
          <label>真实姓名</label>
          <input v-model="realName" placeholder="请输入真实姓名" required />
        </div>
        <div class="form-group">
          <label>角色</label>
          <select v-model="role">
            <option value="TEACHER">教师</option>
            <option value="STUDENT">学生</option>
          </select>
        </div>
        <button type="submit" class="btn-login">注 册</button>
        <p v-if="error" class="error-msg">{{ error }}</p>
      </form>
      <p class="switch-link">已有账号？<router-link to="/login">返回登录</router-link></p>
    </div>
  </div>
</template>
