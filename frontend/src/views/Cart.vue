<template>
  <h1 class="page-title">我的购物车</h1>
  <div v-if="items.length" class="card">
    <table class="grid">
      <thead><tr><th>菜品</th><th>单价</th><th>数量</th><th>小计</th><th></th></tr></thead>
      <tbody>
        <tr v-for="i in items" :key="i.productId">
          <td>{{ i.name }}</td>
          <td>¥{{ i.price }}</td>
          <td>
            <span class="qty-ctrl">
              <button class="btn sm plain" @click="setQty(i.productId, i.quantity - 1)">−</button>
              <b>{{ i.quantity }}</b>
              <button class="btn sm plain" @click="setQty(i.productId, i.quantity + 1)">＋</button>
            </span>
          </td>
          <td>¥{{ (i.price * i.quantity).toFixed(2) }}</td>
          <td><button class="btn sm danger" @click="setQty(i.productId, 0)">删除</button></td>
        </tr>
      </tbody>
    </table>

    <div class="submit">
      <div class="total">合计：<b>¥{{ total.toFixed(2) }}</b></div>
      <div class="opts">
        <label><input type="radio" value="DINE" v-model="eatType" /> 堂食</label>
        <label><input type="radio" value="TAKE" v-model="eatType" /> 打包</label>
      </div>
      <input v-model="remark" class="remark" placeholder="备注（口味偏好，可不填）" />
      <button class="btn big" :disabled="submitting" @click="submit">提交订单</button>
      <div class="error-msg" v-if="error">{{ error }}</div>
    </div>
  </div>
  <div v-else class="empty">购物车是空的，去 <RouterLink to="/">菜单</RouterLink> 挑点好吃的</div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import { apiCreateOrder } from '../api'
import { cart } from '../stores/cart'

const router = useRouter()
const items = ref([...cart.items])
const eatType = ref('DINE')
const remark = ref('')
const submitting = ref(false)
const error = ref('')

const total = computed(() => items.value.reduce((s, i) => s + i.price * i.quantity, 0))

function setQty(productId, quantity) {
  cart.setQuantity(productId, quantity)
  items.value = [...cart.items]
}

async function submit() {
  error.value = ''
  submitting.value = true
  try {
    await apiCreateOrder({
      items: items.value.map((i) => ({ productId: i.productId, quantity: i.quantity })),
      eatType: eatType.value,
      remark: remark.value || undefined
    })
    cart.clear()
    alert('下单成功！可在「我的订单」中查看进度')
    router.push('/orders')
  } catch (e) {
    error.value = e.message
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.qty-ctrl { display: inline-flex; align-items: center; gap: 10px; }
.submit { margin-top: 16px; display: flex; flex-direction: column; gap: 12px; align-items: flex-start; }
.total { font-size: 16px; }
.total b { color: var(--primary); font-size: 22px; }
.opts { display: flex; gap: 24px; }
.opts label { display: flex; gap: 6px; align-items: center; cursor: pointer; }
.opts input { width: auto; }
.remark { max-width: 420px; }
.big { padding: 12px 40px; font-size: 16px; }
</style>
