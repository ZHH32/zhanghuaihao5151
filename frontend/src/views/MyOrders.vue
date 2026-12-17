<template>
  <h1 class="page-title">我的订单</h1>
  <div v-if="orders.records.length">
    <div v-for="o in orders.records" :key="o.id" class="order card">
      <div class="head">
        <span class="no">订单号 {{ o.orderNo }}</span>
        <span class="tag" :class="o.status.toLowerCase()">{{ statusText(o.status) }}</span>
        <span class="time">{{ o.createTime.replace('T', ' ').slice(0, 16) }}</span>
        <span class="total">¥{{ o.totalPrice }}</span>
      </div>
      <div class="timeline">
        <span v-for="(s, i) in steps" :key="s" :class="['step', { done: i <= stepIndex(o) }]">
          <i></i>{{ s }}
        </span>
      </div>
      <div class="items">
        <span v-for="i in o.items" :key="i.productId" class="item">
          {{ i.productName }} × {{ i.quantity }}
        </span>
        <span class="eat">{{ o.eatType === 'DINE' ? '堂食' : '打包' }}</span>
        <span v-if="o.remark" class="remark">备注：{{ o.remark }}</span>
      </div>
      <div class="actions">
        <span v-if="o.reviewed" class="reviewed">已评价 ✓</span>
        <button v-if="o.status === 'ACCEPTED'" class="btn sm" @click="confirm(o)">确认取餐</button>
        <button v-if="o.status === 'DONE' && !o.reviewed" class="btn sm ghost" @click="openReview(o)">评价订单</button>
      </div>
    </div>

    <div class="pager" v-if="orders.total > size">
      <button class="btn sm plain" :disabled="page <= 1" @click="load(page - 1)">上一页</button>
      <span>第 {{ page }} / {{ orders.pages }} 页</span>
      <button class="btn sm plain" :disabled="page >= orders.pages" @click="load(page + 1)">下一页</button>
    </div>
  </div>
  <div v-else class="empty">还没有订单，去 <RouterLink to="/">菜单</RouterLink> 下单吧</div>

  <!-- 评价弹窗 -->
  <div v-if="reviewing" class="dialog-mask" @click.self="reviewing = null">
    <div class="dialog">
      <h3>评价订单 {{ reviewing.orderNo }}</h3>
      <div class="field">
        <label>评分</label>
        <div class="stars-pick">
          <span v-for="n in 5" :key="n" :class="{ on: n <= form.rating }" @click="form.rating = n">★</span>
        </div>
      </div>
      <div class="field">
        <label>评价内容（不超过 200 字）</label>
        <textarea v-model="form.content" rows="4" />
      </div>
      <button class="btn" :disabled="loading" @click="submitReview">提交评价</button>
      <div class="error-msg" v-if="error">{{ error }}</div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref, reactive } from 'vue'
import { apiMyOrders, apiConfirmOrder, apiReview } from '../api'

const orders = ref({ records: [], total: 0, pages: 0 })
const page = ref(1)
const size = 5
const reviewing = ref(null)
const loading = ref(false)
const error = ref('')
const form = reactive({ rating: 5, content: '' })

async function load(p = 1) {
  page.value = p
  orders.value = await apiMyOrders({ page: page.value, size })
}

const steps = ['已下单', '商家接单', '已取餐', '已评价']

function statusText(s) {
  return { PENDING: '待接单', ACCEPTED: '已接单·制作中', DONE: '已完成' }[s] || s
}

function stepIndex(o) {
  if (o.status === 'PENDING') return 0
  if (o.status === 'ACCEPTED') return 1
  return o.reviewed ? 3 : 2
}

async function confirm(o) {
  try {
    await apiConfirmOrder(o.id)
    alert('已确认取餐，欢迎评价！')
    load(page.value)
  } catch (e) {
    alert(e.message)
  }
}

function openReview(o) {
  error.value = ''
  form.rating = 5
  form.content = ''
  reviewing.value = o
}

async function submitReview() {
  error.value = ''
  loading.value = true
  try {
    await apiReview({ orderId: reviewing.value.id, rating: form.rating, content: form.content })
    reviewing.value = null
    load(page.value)
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}

onMounted(() => load(1))
</script>

<style scoped>
.order { margin-bottom: 14px; }
.head { display: flex; align-items: center; gap: 14px; margin-bottom: 10px; }
.no { font-weight: 600; font-size: 14px; }
.time { color: var(--muted); font-size: 13px; }
.total { margin-left: auto; color: var(--primary); font-weight: 700; font-size: 17px; }
.timeline { display: flex; align-items: center; gap: 0; margin: 4px 0 12px; }
.step { position: relative; flex: 1; display: flex; align-items: center; gap: 6px; font-size: 12px; color: var(--muted); }
.step i { position: relative; z-index: 1; width: 12px; height: 12px; flex-shrink: 0; border-radius: 50%; background: #d9dce1; border: 2px solid #fff; box-shadow: 0 0 0 1px #d9dce1; }
.step:not(:last-child)::after { content: ''; position: absolute; left: 12px; right: 4px; top: 5px; height: 2px; background: #e8eaed; }
.step.done { color: var(--primary-deep); font-weight: 600; }
.step.done i { background: var(--primary); box-shadow: 0 0 0 1px var(--primary); }
.step.done:not(:last-child)::after { background: var(--primary); }
.items { font-size: 14px; color: #555; display: flex; gap: 12px; flex-wrap: wrap; align-items: center; }
.eat, .remark { color: var(--muted); font-size: 13px; }
.actions { margin-top: 12px; display: flex; gap: 12px; align-items: center; }
.reviewed { color: #1a9a55; font-size: 13px; }
.pager { display: flex; gap: 14px; align-items: center; justify-content: center; margin-top: 20px; color: var(--muted); font-size: 13px; }
.stars-pick { font-size: 26px; cursor: pointer; }
.stars-pick span { color: #d9dce1; }
.stars-pick span.on { color: #f5a623; }
</style>
