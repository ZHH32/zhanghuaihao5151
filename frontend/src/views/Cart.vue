<template>
  <h1 class="page-title">🛒 我的购物车</h1>
  <div v-if="cart.items.length" class="card">
    <table class="grid">
      <thead><tr><th>菜品</th><th>单价</th><th>数量</th><th>小计</th><th></th></tr></thead>
      <tbody>
        <tr v-for="i in cart.items" :key="i.productId">
          <td>
            <div class="dish-cell">
              <img v-if="i.imageUrl" :src="withImageVersion(i.imageUrl)" class="mini-img" />
              <div>{{ i.name }}</div>
            </div>
          </td>
          <td>¥{{ i.price.toFixed(2) }}</td>
          <td>
            <div class="qty-ctrl">
              <button class="btn sm plain" @click="cart.setQuantity(i.productId, i.quantity - 1)">−</button>
              <b>{{ i.quantity }}</b>
              <button class="btn sm plain" @click="cart.setQuantity(i.productId, i.quantity + 1)">＋</button>
            </div>
          </td>
          <td>¥{{ (i.price * i.quantity).toFixed(2) }}</td>
          <td><button class="btn sm danger" @click="cart.setQuantity(i.productId, 0)">删除</button></td>
        </tr>
      </tbody>
    </table>

    <div class="submit">
      <div class="total">合计：<b>¥{{ cart.total.toFixed(2) }}</b></div>
      <div class="opts">
        <label><input type="radio" value="DINE" v-model="eatType" /> 🍽️ 堂食</label>
        <label><input type="radio" value="TAKE" v-model="eatType" /> 🥡 打包带走</label>
      </div>
      <input v-model="remark" class="remark" placeholder="备注（口味偏好，可不填）" />
      <button class="btn big" :disabled="submitting" @click="submit">提交订单</button>
      <div class="error-msg" v-if="error">{{ error }}</div>
    </div>
  </div>
  <div v-else class="empty">
    <div class="empty-emoji">🍽️</div>
    <div>购物车是空的</div>
    <RouterLink to="/"><button class="btn sm" style="margin-top:12px">去选点菜 →</button></RouterLink>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { apiCreateOrder } from '../api'
import { cart } from '../stores/cart'
import { withImageVersion } from '../utils/image'

const router = useRouter()
const eatType = ref('DINE')
const remark = ref('')
const submitting = ref(false)
const error = ref('')

async function submit() {
  error.value = ''
  submitting.value = true
  try {
    await apiCreateOrder({
      items: cart.items.map(i => ({ productId: i.productId, quantity: i.quantity })),
      eatType: eatType.value,
      remark: remark.value || undefined
    })
    const count = cart.count
    cart.clear()
    window.showToast && window.showToast(`下单成功！共 ${count} 份，去「我的订单」查看进度`, 'success')
    router.push('/orders')
  } catch (e) {
    error.value = e.message
    window.showToast && window.showToast(e.message, 'error')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.dish-cell { display: flex; align-items: center; gap: 10px; }
.mini-img { width: 40px; height: 40px; border-radius: 8px; object-fit: cover; background: #f5f1ea; }
.qty-ctrl { display: inline-flex; align-items: center; gap: 10px; }
.submit { margin-top: 16px; display: flex; flex-direction: column; gap: 12px; align-items: flex-start; }
.total { font-size: 16px; }
.total b { color: var(--primary); font-size: 22px; }
.opts { display: flex; gap: 24px; }
.opts label { display: flex; gap: 6px; align-items: center; cursor: pointer; }
.opts input { width: auto; }
.remark { max-width: 420px; }
.big { padding: 12px 40px; font-size: 16px; }
.empty { text-align: center; padding: 48px 0; color: var(--muted); }
.empty-emoji { font-size: 54px; margin-bottom: 6px; }
</style>
