<template>
  <header class="nav">
    <div class="nav-inner">
      <RouterLink to="/" class="logo">🍜 校园食光</RouterLink>
      <nav class="links">
        <RouterLink to="/">菜单</RouterLink>
        <RouterLink v-if="auth.role === 'USER'" to="/cart">购物车</RouterLink>
        <RouterLink v-if="auth.role === 'USER'" to="/orders">我的订单</RouterLink>
        <template v-if="auth.role === 'ADMIN'">
          <RouterLink to="/admin/dishes">菜品管理</RouterLink>
          <RouterLink to="/admin/banners">轮播管理</RouterLink>
          <RouterLink to="/admin/orders">订单接单</RouterLink>
        </template>
      </nav>
      <div class="user-box">
        <template v-if="auth.token">
          <span class="who">{{ auth.nickname || auth.user?.username }}</span>
          <button class="btn sm plain" @click="logout">退出</button>
        </template>
        <template v-else>
          <RouterLink to="/login"><button class="btn sm ghost">登录</button></RouterLink>
          <RouterLink to="/register"><button class="btn sm">注册</button></RouterLink>
        </template>
      </div>
    </div>
  </header>
  <main class="page">
    <RouterView />
  </main>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { auth } from './stores/auth'

const router = useRouter()

function logout() {
  auth.logout()
  router.push('/')
}
</script>

<style scoped>
.nav { background: #fff; border-bottom: 1px solid var(--border); position: sticky; top: 0; z-index: 20; }
.nav-inner { max-width: 1080px; margin: 0 auto; padding: 0 16px; height: 56px; display: flex; align-items: center; gap: 24px; }
.logo { font-size: 18px; font-weight: 800; color: var(--primary); text-decoration: none; }
.links { display: flex; gap: 18px; flex: 1; }
.links a { color: var(--text); text-decoration: none; font-size: 14px; padding: 4px 2px; }
.links a.router-link-active { color: var(--primary); font-weight: 600; }
.user-box { display: flex; align-items: center; gap: 10px; }
.who { font-size: 14px; color: var(--muted); }
</style>
