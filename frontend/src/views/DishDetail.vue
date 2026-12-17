<template>
  <div v-if="dish" class="detail card">
    <div class="top">
      <div class="img-box">
        <img v-if="dish.imageUrl" :src="withImageVersion(dish.imageUrl)" :alt="dish.name" />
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

    <div v-if="similar.length" class="similar">
      <div class="sim-head">
        <h2>🍽️ 同类推荐</h2>
        <span>和「{{ dish.name }}」同属{{ dish.category }}，换个口味试试</span>
      </div>
      <div class="sim-list">
        <div v-for="s in similar" :key="s.id" class="sim-item" @click="$router.push(`/dishes/${s.id}`)">
          <img :src="withImageVersion(s.imageUrl)" :alt="s.name" />
          <div class="sim-name">{{ s.name }}</div>
          <div class="sim-price">¥{{ s.price }}</div>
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
import { apiProductDetail, apiProductReviews, apiProducts } from '../api'
import { cart } from '../stores/cart'
import { withImageVersion } from '../utils/image'

const route = useRoute()
const dish = ref(null)
const qty = ref(1)
const reviews = ref({ records: [], total: 0 })
const similar = ref([])

onMounted(async () => {
  dish.value = await apiProductDetail(route.params.id)
  reviews.value = await apiProductReviews(route.params.id, { page: 1, size: 10 })
  const data = await apiProducts({ category: dish.value.category, sort: 'newest', page: 1, size: 8 })
  similar.value = data.records.filter(p => p.id !== dish.value.id).slice(0, 3)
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

.similar { margin-top: 28px; padding: 16px; border: 1px dashed #ffd6bf; border-radius: 14px; background: #fffaf6; }
.sim-head { display: flex; align-items: baseline; gap: 12px; margin-bottom: 12px; }
.sim-head h2 { font-size: 17px; }
.sim-head span { font-size: 12px; color: var(--muted); }
.sim-list { display: grid; grid-template-columns: repeat(3, 1fr); gap: 12px; }
.sim-item { background: #fff; border: 1px solid var(--border); border-radius: 12px; padding: 10px; cursor: pointer; transition: transform .18s, border-color .18s; }
.sim-item:hover { transform: translateY(-2px); border-color: var(--primary); }
.sim-item img { width: 100%; height: 96px; object-fit: cover; border-radius: 9px; background: #f5f1ea; }
.sim-name { font-size: 13.5px; font-weight: 700; margin-top: 8px; }
.sim-price { font-size: 13px; color: var(--primary-deep); font-weight: 700; margin-top: 3px; }
@media (max-width: 760px) { .sim-list { grid-template-columns: 1fr 1fr; } }

.rv-title { font-size: 17px; margin: 28px 0 12px; }
.review { border-top: 1px solid var(--border); padding: 12px 0; }
.rv-head { display: flex; gap: 14px; align-items: center; margin-bottom: 6px; }
.who { font-weight: 600; font-size: 14px; }
.stars { color: #f5a623; font-size: 13px; }
.time { color: var(--muted); font-size: 12px; margin-left: auto; }
.rv-body { color: #555; font-size: 14px; line-height: 1.6; }
@media (max-width: 760px) { .top { flex-direction: column; } .img-box { width: 100%; } }
</style>
