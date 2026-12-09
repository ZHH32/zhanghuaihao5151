<template>
  <div class="auth card">
    <h1 class="page-title">登录</h1>
    <div class="field">
      <label>用户名</label>
      <input v-model="username" placeholder="admin / user1 / 注册的用户名" @keyup.enter="submit" />
    </div>
    <div class="field">
      <label>密码</label>
      <input v-model="password" type="password" placeholder="123456" @keyup.enter="submit" />
    </div>
    <button class="btn big" :disabled="loading" @click="submit">登 录</button>
    <div class="error-msg" v-if="error">{{ error }}</div>
    <p class="tip">还没有账号？<RouterLink to="/register">去注册</RouterLink>（商家账号 admin 由系统内置）</p>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { apiLogin } from '../api'
import { auth } from '../stores/auth'

const router = useRouter()
const username = ref('')
const password = ref('')
const loading = ref(false)
const error = ref('')

async function submit() {
  error.value = ''
  loading.value = true
  try {
    const data = await apiLogin({ username: username.value, password: password.value })
    auth.save(data.token, { id: data.id, username: data.username, nickname: data.nickname, role: data.role })
    router.push(data.role === 'ADMIN' ? '/admin/orders' : '/')
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth { max-width: 400px; margin: 40px auto; padding: 28px; }
.big { width: 100%; padding: 12px; font-size: 16px; }
.tip { margin-top: 14px; font-size: 13px; color: var(--muted); }
</style>
