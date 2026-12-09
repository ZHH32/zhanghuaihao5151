<template>
  <div class="auth card">
    <h1 class="page-title">注册顾客账号</h1>
    <div class="field">
      <label>用户名（4~20 位字母、数字或下划线）</label>
      <input v-model="form.username" @keyup.enter="submit" />
    </div>
    <div class="field">
      <label>昵称</label>
      <input v-model="form.nickname" @keyup.enter="submit" />
    </div>
    <div class="field">
      <label>密码（6~20 位）</label>
      <input v-model="form.password" type="password" @keyup.enter="submit" />
    </div>
    <div class="field">
      <label>确认密码</label>
      <input v-model="form.confirmPassword" type="password" @keyup.enter="submit" />
    </div>
    <button class="btn big" :disabled="loading" @click="submit">注 册</button>
    <div class="error-msg" v-if="error">{{ error }}</div>
    <div class="success-msg" v-if="ok">注册成功，正在跳转登录…</div>
    <p class="tip">已有账号？<RouterLink to="/login">去登录</RouterLink></p>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { apiRegister } from '../api'

const router = useRouter()
const form = reactive({ username: '', nickname: '', password: '', confirmPassword: '' })
const loading = ref(false)
const error = ref('')
const ok = ref(false)

async function submit() {
  error.value = ''
  loading.value = true
  try {
    await apiRegister(form)
    ok.value = true
    setTimeout(() => router.push('/login'), 1200)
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
