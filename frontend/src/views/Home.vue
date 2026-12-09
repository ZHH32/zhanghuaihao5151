<template>
  <!-- 轮播图 -->
  <div v-if="banners.length" class="banner card">
    <img :src="banners[idx].imageUrl" :alt="banners[idx].title" @click="goBanner(banners[idx])" />
    <div class="banner-title">{{ banners[idx].title }}</div>
    <div class="dots">
      <span v-for="(b, i) in banners" :key="b.id" :class="{ active: i === idx }" @click="idx = i" />
    </div>
  </div>

  <!-- 搜索与筛选 -->
  <div class="toolbar card">
    <input v-model="keyword" class="search" placeholder="搜索菜品名称…" @keyup.enter="load(1)" />
    <select v-model="category" @change="load(1)">
      <option value="">全部分类</option>
      <option>主食</option><option>饮品</option><option>小食</option><option>甜品</option>
    </select>
    <select v-model="sort" @change="load(1)">
      <option value="">默认排序</option>
      <option value="priceAsc">价格从低到高</option>
    </select>
    <button class="btn" @click="load(1)">搜索</button>
  </div>

  <!-- 菜品列表 -->
  <div class="grid">
    <div v-for="p in products" :key="p.id" class="dish card" @click="$router.push(`/dishes/${p.id}`)">
      <div class="img-box">
        <img v-if="p.imageUrl" :src="p.imageUrl" :alt="p.name" />
        <div v-else class="img-ph">{{ p.category }}</div>
      </div>
      <div class="info">
        <div class="name">{{ p.name }}</div>
        <div class="cat">{{ p.category }} · 剩余 {{ p.stock }} 份</div>
        <div class="row">
          <span class="price">¥{{ p.price }}</span>
          <button class="btn sm" @click.stop="add(p)">加入购物车</button>
        </div>
      </div>
    </div>
  </div>
  <div v-if="!loading && !products.length" class="empty">没有符合条件的菜品</div>

  <!-- 分页 -->
  <div class="pager" v-if="total > size">
    <button class="btn sm plain" :disabled="page <= 1" @click="load(page - 1)">上一页</button>
    <span>第 {{ page }} / {{ pages }} 页 · 共 {{ total }} 道</span>
    <button class="btn sm plain" :disabled="page >= pages" @click="load(page + 1)">下一页</button>
  </div>
</template>

<script setup>
import { onMounted, ref, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { apiBanners, apiProducts } from '../api'
import { cart } from '../stores/cart'

const router = useRouter()
const banners = ref([])
const idx = ref(0)
let timer = null

const products = ref([])
const keyword = ref('')
const category = ref('')
const sort = ref('')
const page = ref(1)
const size = 8
const total = ref(0)
const pages = ref(0)
const loading = ref(false)

async function loadBanners() {
  banners.value = await apiBanners()
  timer = setInterval(() => {
    if (banners.value.length) idx.value = (idx.value + 1) % banners.value.length
  }, 4000)
}

async function load(p = 1) {
  loading.value = true
  page.value = p
  try {
    const data = await apiProducts({
      keyword: keyword.value || undefined,
      category: category.value || undefined,
      sort: sort.value || undefined,
      page: page.value, size
    })
    products.value = data.records
    total.value = data.total
    pages.value = data.pages
  } catch (e) {
    alert(e.message)
  } finally {
    loading.value = false
  }
}

function goBanner(b) {
  if (b.linkUrl) router.push(`/dishes/${b.linkUrl}`)
}

function add(p) {
  cart.add(p, 1)
  alert(`已加入购物车：${p.name}`)
}

onMounted(() => {
  loadBanners()
  load(1)
})
onUnmounted(() => clearInterval(timer))
</script>

<style scoped>
.banner { position: relative; padding: 0; overflow: hidden; height: 260px; margin-bottom: 16px; }
.banner img { width: 100%; height: 100%; object-fit: cover; display: block; cursor: pointer; }
.banner-title { position: absolute; left: 20px; bottom: 40px; color: #fff; font-size: 22px; font-weight: 700; text-shadow: 0 2px 8px rgba(0,0,0,.5); }
.dots { position: absolute; bottom: 14px; left: 20px; display: flex; gap: 8px; }
.dots span { width: 10px; height: 10px; border-radius: 50%; background: rgba(255,255,255,.5); cursor: pointer; }
.dots span.active { background: #fff; }
.banner .card { padding: 0; }

.toolbar { display: flex; gap: 10px; margin-bottom: 16px; align-items: center; }
.toolbar .search { flex: 1; }
.toolbar select, .toolbar input { width: auto; min-width: 140px; }

.grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 14px; }
@media (max-width: 860px) { .grid { grid-template-columns: repeat(2, 1fr); } }
.dish { padding: 0; overflow: hidden; cursor: pointer; transition: transform .15s; }
.dish:hover { transform: translateY(-3px); }
.img-box { height: 140px; background: #f0f1f3; }
.img-box img { width: 100%; height: 100%; object-fit: cover; }
.img-ph { height: 100%; display: flex; align-items: center; justify-content: center; color: #b9bec8; font-size: 26px; font-weight: 700; }
.info { padding: 12px; }
.name { font-weight: 600; margin-bottom: 4px; }
.cat { font-size: 12px; color: var(--muted); margin-bottom: 10px; }
.row { display: flex; justify-content: space-between; align-items: center; }
.price { color: var(--primary); font-weight: 700; font-size: 17px; }

.pager { display: flex; gap: 14px; align-items: center; justify-content: center; margin-top: 20px; color: var(--muted); font-size: 13px; }
</style>
