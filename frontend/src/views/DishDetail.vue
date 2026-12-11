<template>
  <div v-if="dish" class="detail card">
    <div class="top">
      <div class="img-box">
        <img v-if="dish.imageUrl" :src="dish.imageUrl" :alt="dish.name" />
        <div v-else class="img-ph">{{ dish.category }}</div>
      </div>
      <div class="side">
        <h1>{{ dish.name }}</h1>
        <div class="cat">{{ dish.category }} · 剩余 {{ dish.stock }} 份</div>
        <div class="desc">{{ dish.description }}</div>
        <div class="price-row">
          <span class="price">¥{{ dish.price }}</span>
          <div class="qty">
            <button class="btn sm plain" @click="qty = Math.max(1, qty - 1)">−</button>
            <span class="qty-num">{{ qty }}</span>
            <button class="btn sm plain" @click="qty = Math.min(dish.stock, qty + 1)">＋</button>
          </div>
          <button class="btn" @click="add">加入购物车</button>
        </div>
      </div>
    </div>

    <h2 class="rv-title">用户评价（{{ reviews.total }}）</h2>
    <div v-for="r in reviews.records" :key="r.id" class="review">
      <div class="rv-head">
        <span class="who">{{ r.nickname }}</span>
        <span class="stars">{{ '★'.repeat(r.rating) }}{{ '☆'.repeat(5 - r.rating) }}</span>
        <span class="time">{{ (r.createTime || '').slice(0, 16).replace('T', ' ') }}</span>
      </div>
      <div class="rv-body">{{ r.content }}</div>
    </div>
    <div v-if="!reviews.records.length" class="empty">还没有评价，来抢首评！</div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { apiProductDetail, apiProductReviews } from '../api'
import { cart } from '../stores/cart'

const route = useRoute()
const dish = ref(null)
const qty = ref(1)
const reviews = ref({ records: [], total: 0 })

onMounted(async () => {
  dish.value = await apiProductDetail(route.params.id)
  reviews.value = await apiProductReviews(route.params.id, { page: 1, size: 10 })
})

function add() {
  cart.add(dish.value, qty.value)
  alert(`已加入购物车：${dish.value.name} × ${qty.value}`)
}
</script>

<style scoped>
.detail { padding: 20px; }
.top { display: flex; gap: 24px; }
.img-box { width: 320px; height: 260px; border-radius: 14px; overflow: hidden; background: #f5f1ea; flex-shrink: 0; box-shadow: var(--shadow-sm); }
.img-box img { width: 100%; height: 100%; object-fit: cover; }
.img-ph { height: 100%; display: flex; align-items: center; justify-content: center; color: #b9bec8; font-size: 40px; font-weight: 700; }
.side { flex: 1; }
.side h1 { font-size: 24px; margin-bottom: 8px; }
.cat { color: var(--muted); font-size: 13px; margin-bottom: 12px; }
.desc { color: #555; line-height: 1.7; margin-bottom: 18px; }
.price-row { display: flex; align-items: center; gap: 18px; }
.price { color: var(--primary-deep); font-size: 26px; font-weight: 800; }
.qty { display: flex; align-items: center; gap: 10px; }
.qty-num { min-width: 24px; text-align: center; font-weight: 600; }

.rv-title { font-size: 17px; margin: 28px 0 12px; }
.review { border-top: 1px solid var(--border); padding: 12px 0; }
.rv-head { display: flex; gap: 14px; align-items: center; margin-bottom: 6px; }
.who { font-weight: 600; font-size: 14px; }
.stars { color: #f5a623; font-size: 13px; }
.time { color: var(--muted); font-size: 12px; margin-left: auto; }
.rv-body { color: #555; font-size: 14px; line-height: 1.6; }
@media (max-width: 760px) { .top { flex-direction: column; } .img-box { width: 100%; } }
</style>
