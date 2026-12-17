<template>
  <!-- Toast 层 -->
  <div class="toast-wrap">
    <TransitionGroup name="toast">
      <div v-for="t in toasts" :key="t.id" :class="['toast-item', t.type]">
        <span class="icon">{{ t.type === 'success' ? '✓' : t.type === 'error' ? '✕' : 'ℹ' }}</span>
        <span>{{ t.text }}</span>
      </div>
    </TransitionGroup>
  </div>

  <header class="nav">
    <div class="nav-inner">
      <RouterLink to="/" class="logo">🍜 校园食光</RouterLink>

      <nav class="links">
        <RouterLink to="/">菜单</RouterLink>
        <RouterLink v-if="auth.role === 'USER'" to="/cart" class="cart-link">
          🛒 购物车
          <span v-if="cart.count" class="cart-badge">{{ cart.count }}</span>
        </RouterLink>
        <RouterLink v-if="auth.role === 'USER'" to="/orders">我的订单</RouterLink>
        <template v-if="auth.role === 'ADMIN'">
          <RouterLink to="/admin/dishes">菜品管理</RouterLink>
          <RouterLink to="/admin/banners">轮播管理</RouterLink>
          <RouterLink to="/admin/orders">订单接单</RouterLink>
        </template>
      </nav>

      <div class="user-box">
        <template v-if="auth.token">
          <div class="avatar" @click.stop="menuOpen = !menuOpen">
            <span>{{ (auth.nickname || auth.user?.username || 'U').charAt(0) }}</span>
          </div>
          <span class="who" @click.stop="menuOpen = !menuOpen">
            {{ auth.nickname || auth.user?.username }}
            <span class="role-pill" :class="auth.role.toLowerCase()">{{ auth.role === 'ADMIN' ? '商家' : '顾客' }}</span>
          </span>
          <button class="btn sm ghost logout-btn" @click.stop="logout">退出</button>
          <Transition name="menu">
            <div v-if="menuOpen" class="user-menu" @click.stop>
              <div class="menu-item" @click="router.push('/orders')">📋 我的订单</div>
              <div class="menu-item" @click="router.push('/cart')">🛒 购物车 <span v-if="cart.count" class="mini-badge">{{ cart.count }}</span></div>
              <div class="menu-divider"></div>
              <div class="menu-item danger" @click="logout">🚪 退出登录</div>
            </div>
          </Transition>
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

  <!-- 页脚 -->
  <footer class="footer">
    <div class="f-inner">
      <div class="f-brand">🍜 校园食光</div>
      <div class="f-tag">让每一餐都刚刚好</div>
      <div class="f-copy">© 2025 Campus Meal · Spring Boot + Vue 3 · Web架构技术大作业</div>
    </div>
  </footer>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { auth } from './stores/auth'
import { cart } from './stores/cart'

const router = useRouter()
const menuOpen = ref(false)

// ---------- Toast ----------
const toasts = ref([])
let toastId = 0
window.showToast = (text, type = 'info') => {
  const id = ++toastId
  toasts.value.push({ id, text, type })
  setTimeout(() => { toasts.value = toasts.value.filter(t => t.id !== id) }, 2400)
}

function logout() {
  auth.logout()
  menuOpen.value = false
  window.showToast('已退出登录', 'info')
  router.push('/')
}

// 点页面空白关闭菜单
function closeMenu() { menuOpen.value = false }
onMounted(() => document.addEventListener('click', closeMenu))
onUnmounted(() => document.removeEventListener('click', closeMenu))
</script>

<style scoped>
/* Toast */
.toast-wrap {
  position: fixed; top: 22px; left: 50%; transform: translateX(-50%);
  z-index: 999; display: flex; flex-direction: column; gap: 10px; pointer-events: none;
}
.toast-item {
  pointer-events: auto;
  padding: 11px 22px; border-radius: 999px; font-size: 14px; font-weight: 500;
  display: flex; align-items: center; gap: 8px;
  box-shadow: 0 10px 30px rgba(0,0,0,.15);
}
.toast-item.success { background: #1a9a55; color: #fff; }
.toast-item.error { background: var(--danger); color: #fff; }
.toast-item.info { background: #2d2a26; color: #fff; }
.toast-enter-active, .toast-leave-active { transition: all .25s; }
.toast-enter-from { opacity: 0; transform: translateY(-20px); }
.toast-leave-to { opacity: 0; transform: translateY(-10px); }

/* Nav */
.nav {
  background: rgba(255,255,255,.94); backdrop-filter: blur(14px);
  border-bottom: 1px solid var(--border); position: sticky; top: 0; z-index: 20;
}
.nav-inner {
  max-width: 1080px; margin: 0 auto; padding: 0 16px; height: 60px;
  display: flex; align-items: center; gap: 24px;
}
.logo {
  font-size: 19px; font-weight: 800; color: var(--primary-deep);
  text-decoration: none; letter-spacing: 1px; white-space: nowrap;
}
.links { display: flex; gap: 4px; flex: 1; }
.links a {
  color: var(--text); text-decoration: none; font-size: 14px;
  padding: 7px 14px; border-radius: 999px; transition: all .18s;
  display: inline-flex; align-items: center; gap: 4px;
}
.links a:hover { background: #fff2e8; color: var(--primary-deep); }
.links a.router-link-active { color: var(--primary-deep); background: #fff2e8; font-weight: 600; }

.cart-link { position: relative; }
.cart-badge {
  background: var(--danger); color: #fff; font-size: 11px; font-weight: 700;
  padding: 0 6px; height: 17px; line-height: 17px; border-radius: 9px;
  margin-left: 4px; min-width: 17px; text-align: center;
}

.user-box { display: flex; align-items: center; gap: 10px; position: relative; }
.logout-btn { padding: 5px 10px; font-size: 12px; }
.avatar {
  width: 34px; height: 34px; border-radius: 50%;
  background: var(--primary-grad); color: #fff; font-weight: 700;
  display: flex; align-items: center; justify-content: center;
  cursor: pointer; font-size: 15px;
}
.who { font-size: 14px; font-weight: 600; color: var(--text); cursor: pointer; display: flex; align-items: center; gap: 6px; }
.role-pill {
  font-size: 10.5px; font-weight: 600; padding: 2px 8px; border-radius: 999px;
}
.role-pill.admin { background: #e8f1ff; color: #2f6fed; }
.role-pill.user { background: #fff4e5; color: #c77700; }

/* 用户下拉菜单 */
.user-menu {
  position: absolute; top: 56px; right: 0; width: 180px;
  background: #fff; border-radius: 14px; box-shadow: 0 16px 40px rgba(0,0,0,.14);
  border: 1px solid var(--border); padding: 8px; z-index: 21;
}
.menu-item {
  padding: 9px 14px; border-radius: 9px; font-size: 13.5px;
  cursor: pointer; color: var(--text); transition: background .12s;
  display: flex; align-items: center; gap: 6px;
}
.menu-item:hover { background: #f8f4ed; }
.menu-item.danger { color: var(--danger); }
.menu-item.danger:hover { background: #fdecec; }
.menu-divider { height: 1px; background: var(--border); margin: 6px 4px; }
.mini-badge {
  margin-left: auto; background: var(--primary); color: #fff;
  font-size: 11px; font-weight: 700; padding: 1px 7px; border-radius: 9px;
}
.menu-enter-active, .menu-leave-active { transition: all .18s; }
.menu-enter-from, .menu-leave-to { opacity: 0; transform: translateY(-6px); }

/* 页脚 */
.footer { margin-top: 48px; border-top: 1px solid var(--border); background: #fff; }
.f-inner { max-width: 1080px; margin: 0 auto; padding: 24px 16px; text-align: center; }
.f-brand { font-size: 18px; font-weight: 800; color: var(--primary-deep); margin-bottom: 4px; }
.f-tag { color: var(--muted); font-size: 13px; margin-bottom: 10px; }
.f-copy { color: #c9c2b6; font-size: 12px; }
</style>
