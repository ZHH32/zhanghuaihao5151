<template>
  <h1 class="page-title">订单接单</h1>
  <div class="card">
    <div class="filter">
      <select v-model="status" @change="load(1)">
        <option value="">全部状态</option>
        <option value="PENDING">待接单</option>
        <option value="ACCEPTED">已接单·制作中</option>
        <option value="DONE">已完成</option>
      </select>
      <button class="btn sm" @click="load(1)">刷新</button>
    </div>
    <table class="grid">
      <thead><tr><th>订单号</th><th>菜品</th><th>合计</th><th>就餐</th><th>备注</th><th>状态</th><th>下单时间</th><th>操作</th></tr></thead>
      <tbody>
        <tr v-for="o in list.records" :key="o.id">
          <td class="mono">{{ o.orderNo }}</td>
          <td>
            <div v-for="i in o.items" :key="i.productId">{{ i.productName }} × {{ i.quantity }}</div>
          </td>
          <td>¥{{ o.totalPrice }}</td>
          <td>{{ o.eatType === 'DINE' ? '堂食' : '打包' }}</td>
          <td>{{ o.remark || '—' }}</td>
          <td><span class="tag" :class="o.status.toLowerCase()">{{ statusText(o.status) }}</span></td>
          <td>{{ o.createTime.replace('T', ' ').slice(0, 16) }}</td>
          <td>
            <button v-if="o.status === 'PENDING'" class="btn sm" @click="accept(o)">接 单</button>
            <span v-else class="muted">—</span>
          </td>
        </tr>
      </tbody>
    </table>
    <div class="empty" v-if="!list.records.length">暂无订单</div>
    <div class="pager" v-if="list.total > size">
      <button class="btn sm plain" :disabled="page <= 1" @click="load(page - 1)">上一页</button>
      <span>第 {{ page }} / {{ list.pages }} 页 · 共 {{ list.total }} 单</span>
      <button class="btn sm plain" :disabled="page >= list.pages" @click="load(page + 1)">下一页</button>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { apiAdminOrders, apiAdminAcceptOrder } from '../../api'

const list = ref({ records: [], total: 0, pages: 0 })
const page = ref(1)
const size = 10
const status = ref('')

async function load(p = 1) {
  page.value = p
  list.value = await apiAdminOrders({ status: status.value || undefined, page: page.value, size })
}

function statusText(s) {
  return { PENDING: '待接单', ACCEPTED: '已接单·制作中', DONE: '已完成' }[s] || s
}

async function accept(o) {
  try {
    await apiAdminAcceptOrder(o.id)
    alert(`订单 ${o.orderNo} 已接单`)
    load(page.value)
  } catch (e) {
    alert(e.message)
  }
}

onMounted(() => load(1))
</script>

<style scoped>
.filter { display: flex; gap: 10px; margin-bottom: 12px; }
.filter select { width: 180px; }
.mono { font-size: 13px; }
.muted { color: var(--muted); }
.pager { display: flex; gap: 14px; align-items: center; justify-content: center; margin-top: 16px; color: var(--muted); font-size: 13px; }
</style>
