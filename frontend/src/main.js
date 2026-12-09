import { createApp } from 'vue'
import { createRouter, createWebHistory } from 'vue-router'
import App from './App.vue'
import './style.css'
import { auth } from './stores/auth'

import Home from './views/Home.vue'
import DishDetail from './views/DishDetail.vue'
import Cart from './views/Cart.vue'
import Login from './views/Login.vue'
import Register from './views/Register.vue'
import MyOrders from './views/MyOrders.vue'
import AdminDishes from './views/admin/AdminDishes.vue'
import AdminBanners from './views/admin/AdminBanners.vue'
import AdminOrders from './views/admin/AdminOrders.vue'

const routes = [
  { path: '/', component: Home },
  { path: '/dishes/:id', component: DishDetail },
  { path: '/cart', component: Cart, meta: { role: 'USER' } },
  { path: '/login', component: Login },
  { path: '/register', component: Register },
  { path: '/orders', component: MyOrders, meta: { role: 'USER' } },
  { path: '/admin/dishes', component: AdminDishes, meta: { role: 'ADMIN' } },
  { path: '/admin/banners', component: AdminBanners, meta: { role: 'ADMIN' } },
  { path: '/admin/orders', component: AdminOrders, meta: { role: 'ADMIN' } }
]

const router = createRouter({ history: createWebHistory(), routes })

// 前端路由守卫：需要角色的页面先检查本地登录状态
router.beforeEach((to) => {
  if (to.meta.role && auth.role !== to.meta.role) {
    return '/login'
  }
})

createApp(App).use(router).mount('#app')
