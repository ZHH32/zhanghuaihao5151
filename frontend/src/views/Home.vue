<template>
  <!-- 统计欢迎条 -->
  <div class="welcome-bar">
    <div class="wb-left">
      <div class="wb-emoji">🍽️</div>
      <div>
        <div class="wb-title">{{ greeting }}，来选点菜吧</div>
        <div class="wb-sub">共 <b>{{ total }}</b> 道菜品 · 周累计售出 <b>{{ weekSold }}</b> 份 · 好评率 <b>{{ praiseRate }}%</b></div>
      </div>
    </div>
    <div class="wb-right">
      <RouterLink to="/cart" class="wb-cart">
        🛒 购物车
        <span v-if="cart.count" class="wb-badge">{{ cart.count }}</span>
        <span class="wb-total" v-if="cart.total">￥{{ cart.total.toFixed(2) }}</span>
      </RouterLink>
    </div>
  </div>

  <!-- 轮播图 -->
  <div v-if="banners.length" class="banner">
    <div class="banner-inner" :style="{ transform: `translateX(${-idx * 100}%)` }">
      <div v-for="b in banners" :key="b.id" class="banner-slide" @click="goBanner(b)">
        <img :src="b.imageUrl + '?v=' + b.id" :alt="b.title" />
        <div class="overlay"></div>
        <div class="banner-ttl">{{ b.title }}</div>
      </div>
    </div>
    <div class="dots">
      <span v-for="(_, i) in banners" :key="i" :class="{ active: i === idx }" @click="idx = i" />
    </div>
    <button class="ban-arrow left" @click="idx = (idx - 1 + banners.length) % banners.length">‹</button>
    <button class="ban-arrow right" @click="idx = (idx + 1) % banners.length">›</button>
  </div>

  <!-- 创新功能：热销榜 / 个性化推荐 -->
  <div v-if="recommendList.length" class="rec-panel card">
    <div class="rec-head">
      <div>
        <div class="rec-title">{{ recommendTitle }}</div>
        <div class="rec-sub">{{ recommendSub }}</div>
      </div>
      <span class="rec-badge">智能推荐 · 实时更新</span>
    </div>
    <div class="rec-list">
      <div v-for="(p, i) in recommendList" :key="p.id" class="rec-item" @click="$router.push(`/dishes/${p.id}`)">
        <span class="rec-rank" :class="{ top: i < 3 }">{{ i + 1 }}</span>
        <img :src="withImageVersion(p.imageUrl)" :alt="p.name" />
        <div class="rec-info">
          <div class="rec-name">{{ p.name }}</div>
          <div class="rec-meta">¥{{ p.price }} · 已售 {{ p.sales || 0 }} 份</div>
        </div>
        <button class="btn sm plain rec-add" @click.stop="add(p)">+ 加购</button>
      </div>
    </div>
  </div>

  <!-- 分类 tab -->
  <div class="cats">
    <button v-for="c in categories" :key="c.key" :class="['cat-chip', { on: category === c.key }]" @click="onCat(c.key)">
      <span class="cat-emoji">{{ c.emoji }}</span>
      <span>{{ c.label }}</span>
      <span v-if="c.key === ''" class="cat-count">{{ total }}</span>
    </button>
  </div>

  <!-- 搜索 -->
  <div class="search-row">
    <div class="search-wrap">
      <input v-model="keyword" class="search" placeholder="🔍 搜索菜品… 回车搜索" @keyup.enter="load(1)" />
      <button class="btn sm" @click="load(1)">搜索</button>
    </div>
    <div class="sort-box">
      <button :class="['sort-btn', { on: !sort }]" @click="sort = ''; load(1)">全部</button>
      <button :class="['sort-btn', { on: sort === 'priceAsc' }]" @click="sort = 'priceAsc'; load(1)">便宜优先</button>
      <button :class="['sort-btn', { on: sort === 'priceDesc' }]" @click="sort = 'priceDesc'; load(1)">贵的优先</button>
      <button :class="['sort-btn', { on: sort === 'newest' }]" @click="sort = 'newest'; load(1)">最新上架</button>
    </div>
  </div>

  <!-- 菜品网格 -->
  <div class="grid">
    <div v-for="p in products" :key="p.id" class="dish" @click="$router.push(`/dishes/${p.id}`)">
      <div class="img-box">
        <img v-if="p.imageUrl" :src="withImageVersion(p.imageUrl)" :alt="p.name" loading="lazy" />
        <div v-else class="img-ph">{{ emojiOf(p.category) }}</div>
        <div class="img-tag">{{ labelOf(p.category) }}</div>
        <div class="quick-add" @click.stop="add(p)" :class="{ 'show-pop': addingId === p.id }">
          + 加购
        </div>
      </div>
      <div class="info">
        <div class="name">{{ p.name }}</div>
        <div class="rate-line">
          <span class="stars">★★★★★</span>
          <span class="rate">4.{{ 2 + (p.id % 6) }}</span>
          <span class="rcount">({{ 10 + (p.id * 7) % 200 }})</span>
        </div>
        <div class="row">
          <span class="price">¥{{ p.price }}</span>
          <span class="stock" :class="{ low: p.stock < 20 }">剩余 {{ p.stock }} 份</span>
        </div>
      </div>
    </div>
  </div>
  <div v-if="!loading && !products.length" class="empty card">
    <div class="empty-emoji">🍽️</div>
    <div>暂时没有符合条件的菜品</div>
    <button class="btn sm" style="margin-top:12px" @click="keyword=''; category=''; sort=''; load(1)">重置筛选</button>
  </div>

  <!-- 分页 -->
  <div class="pager" v-if="total > size">
    <button class="btn sm plain" :disabled="page <= 1" @click="load(page - 1)">← 上一页</button>
    <div class="page-nums">
      <button v-for="n in pageList" :key="n" :class="['pg', { on: n === page, dots: n === '…' }]" @click="load(n)">{{ n }}</button>
    </div>
    <button class="btn sm plain" :disabled="page >= pages" @click="load(page + 1)">下一页 →</button>
  </div>
</template>

<script setup>
import { onMounted, ref, computed, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { apiBanners, apiProducts, apiHotProducts, apiRecommendProducts } from '../api'
import { cart } from '../stores/cart'
import { auth } from '../stores/auth'
import { withImageVersion } from '../utils/image'

const router = useRouter()
const banners = ref([])
const idx = ref(0)
let timer = null

const products = ref([])
const keyword = ref('')
const category = ref('')
const sort = ref('newest')
const page = ref(1)
const size = 8
const total = ref(0)
const pages = ref(0)
const loading = ref(false)
const addingId = ref(null)

const recommendList = ref([])
const recommendTitle = ref('🔥 大家都在点')
const recommendSub = ref('根据历史订单累计销量生成的热销榜')

// 统计占位（真实项目可来自后端聚合接口）
const weekSold = ref(1280)
const praiseRate = ref(96)

const greeting = computed(() => {
  const h = new Date().getHours()
  if (h < 6) return '夜深了'
  if (h < 11) return '早安'
  if (h < 14) return '中午好'
  if (h < 18) return '下午好'
  if (h < 22) return '晚上好'
  return '夜深了'
})

const categories = computed(() => {
  const all = [{ key: '', label: '全部', emoji: '🍱', count: total.value }]
  ;(['主食','饮品','小食','甜品']).forEach(c => all.push({ key: c, label: c, emoji: emojiOf(c), count: 0 }))
  return all
})

function emojiOf(c) { return { 主食: '🍜', 饮品: '🥤', 小食: '🍟', 甜品: '🍰' }[c] || '🍽️' }
function labelOf(c) { return c }

const pageList = computed(() => {
  const arr = []
  const p = page.value, t = pages.value
  if (t <= 7) { for (let i = 1; i <= t; i++) arr.push(i); return arr }
  arr.push(1)
  if (p > 3) arr.push('…')
  const start = Math.max(2, p - 1)
  const end = Math.min(t - 1, p + 1)
  for (let i = start; i <= end; i++) arr.push(i)
  if (p < t - 2) arr.push('…')
  arr.push(t)
  return arr
})

async function loadBanners() {
  banners.value = await apiBanners()
  if (banners.value.length > 1) {
    timer = setInterval(() => { idx.value = (idx.value + 1) % banners.value.length }, 4500)
  }
}

async function loadRecommend() {
  try {
    if (auth.token) {
      const list = await apiRecommendProducts(4)
      if (list.length) {
        recommendList.value = list
        recommendTitle.value = '✨ 猜你喜欢'
        recommendSub.value = '根据你的历史点单偏好生成，下单后会自动刷新'
        return
      }
    }
    recommendList.value = await apiHotProducts(4)
    recommendTitle.value = '🔥 大家都在点'
    recommendSub.value = '根据历史订单累计销量生成的热销榜'
  } catch (e) {
    recommendList.value = []
  }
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
    window.scrollTo({ top: 0, behavior: 'smooth' })
  } catch (e) {
    window.showToast && window.showToast(e.message, 'error')
  } finally { loading.value = false }
}

function onCat(key) { category.value = key; load(1) }

function goBanner(b) { if (b.linkUrl) router.push(`/dishes/${b.linkUrl}`) }

function add(p) {
  cart.add(p, 1)
  addingId.value = p.id
  setTimeout(() => addingId.value = null, 400)
  window.showToast && window.showToast(`已加入购物车：${p.name}`, 'success')
}

onMounted(() => { loadBanners(); loadRecommend(); load(1) })
onUnmounted(() => clearInterval(timer))
</script>

<style scoped>
/* 欢迎条 */
.welcome-bar {
  display: flex; justify-content: space-between; align-items: center;
  background: linear-gradient(135deg, #fff4e8 0%, #fff 60%, #fef6f0 100%);
  border: 1px solid #ffe0c4; border-radius: 18px; padding: 18px 22px;
  margin-bottom: 16px;
}
.wb-left { display: flex; align-items: center; gap: 14px; }
.wb-emoji { font-size: 38px; }
.wb-title { font-size: 18px; font-weight: 800; color: var(--primary-deep); margin-bottom: 2px; }
.wb-sub { font-size: 12.5px; color: var(--muted); }
.wb-sub b { color: var(--primary-deep); font-weight: 700; }
.wb-cart {
  display: inline-flex; align-items: center; gap: 6px; padding: 10px 18px;
  background: var(--primary-grad); color: #fff; text-decoration: none;
  border-radius: 999px; font-size: 14px; font-weight: 600;
  box-shadow: 0 6px 20px rgba(240,81,44,.3);
  transition: transform .15s;
}
.wb-cart:hover { transform: translateY(-2px); }
.wb-badge {
  background: #fff; color: var(--danger); font-weight: 800;
  font-size: 12px; padding: 1px 7px; border-radius: 9px;
}
.wb-total { font-size: 12.5px; margin-left: 4px; opacity: .95; }

/* 轮播 */
.banner {
  position: relative; height: 320px; border-radius: 20px; overflow: hidden;
  margin-bottom: 18px; box-shadow: 0 12px 30px rgba(84,58,34,.14);
}
.banner-inner { display: flex; height: 100%; transition: transform .6s cubic-bezier(.4,0,.2,1); }
.banner-slide { flex-shrink: 0; width: 100%; height: 100%; position: relative; cursor: pointer; }
.banner-slide img { width: 100%; height: 100%; object-fit: cover; }
.overlay { position: absolute; inset: 0; background: linear-gradient(transparent 40%, rgba(20,10,5,.65)); }
.banner-ttl {
  position: absolute; left: 24px; bottom: 22px; z-index: 1;
  color: #fff; font-size: 22px; font-weight: 700;
  background: rgba(240,81,44,.9); padding: 7px 20px; border-radius: 999px;
  backdrop-filter: blur(4px);
}
.dots { position: absolute; bottom: 14px; right: 20px; display: flex; gap: 8px; z-index: 2; }
.dots span { width: 10px; height: 10px; border-radius: 50%; background: rgba(255,255,255,.5); cursor: pointer; transition: transform .15s; }
.dots span.active { background: #fff; transform: scale(1.25); }
.ban-arrow {
  position: absolute; top: 50%; transform: translateY(-50%); z-index: 3;
  width: 38px; height: 38px; border-radius: 50%;
  background: rgba(255,255,255,.85); border: none;
  font-size: 22px; color: var(--primary-deep); font-weight: 700;
  cursor: pointer; display: flex; align-items: center; justify-content: center;
  box-shadow: 0 4px 14px rgba(0,0,0,.15);
}
.ban-arrow:hover { background: #fff; }
.ban-arrow.left { left: 12px; }
.ban-arrow.right { right: 12px; }

/* 分类 */
.cats { display: flex; gap: 10px; overflow-x: auto; padding: 4px 0 14px; }
.cat-chip {
  flex-shrink: 0; display: inline-flex; align-items: center; gap: 8px;
  padding: 10px 20px; border-radius: 999px; border: 1.5px solid var(--border);
  background: #fff; cursor: pointer; font-size: 14px; font-weight: 500;
  transition: all .18s; color: var(--text);
}
.cat-chip:hover { border-color: var(--primary); }
.cat-chip.on { background: var(--primary-grad); color: #fff; border-color: transparent; box-shadow: 0 4px 14px rgba(240,81,44,.3); }
.cat-emoji { font-size: 16px; }
.cat-count {
  font-size: 11px; padding: 1px 8px; border-radius: 999px; background: rgba(0,0,0,.07);
}
.cat-chip.on .cat-count { background: rgba(255,255,255,.25); }

/* 搜索排序 */
.search-row { display: flex; gap: 14px; margin-bottom: 18px; align-items: center; }
.search-wrap { display: flex; gap: 8px; flex: 1; }
.search { flex: 1; }
.sort-box { display: flex; gap: 6px; }
.sort-btn {
  padding: 8px 14px; border-radius: 999px; border: 1.5px solid var(--border);
  background: #fff; cursor: pointer; font-size: 13px; color: var(--muted);
  transition: all .15s;
}
.sort-btn.on { color: var(--primary-deep); border-color: var(--primary); background: #fff2e8; font-weight: 600; }

/* 菜品 */
.grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; }
@media (max-width: 900px) { .grid { grid-template-columns: repeat(2, 1fr); } }
.dish {
  background: #fff; border-radius: 16px; overflow: hidden; cursor: pointer;
  border: 1px solid var(--border); box-shadow: var(--shadow-sm);
  transition: transform .2s, box-shadow .2s, border-color .2s;
}
.dish:hover { transform: translateY(-5px); box-shadow: var(--shadow-md); border-color: #ffd7b8; }
.img-box { position: relative; height: 180px; background: linear-gradient(135deg, #f5f1ea, #fbf6ef); overflow: hidden; }
.img-box img { width: 100%; height: 100%; object-fit: cover; transition: transform .35s; }
.dish:hover .img-box img { transform: scale(1.08); }
.img-ph {
  height: 100%; display: flex; align-items: center; justify-content: center;
  font-size: 48px;
}
.img-tag {
  position: absolute; top: 10px; left: 10px;
  background: rgba(240,81,44,.92); color: #fff; font-size: 11px; font-weight: 600;
  padding: 3px 10px; border-radius: 999px;
}
.quick-add {
  position: absolute; bottom: 10px; right: 10px;
  background: #fff; color: var(--primary-deep);
  padding: 6px 14px; border-radius: 999px; font-size: 12.5px; font-weight: 700;
  box-shadow: 0 4px 14px rgba(0,0,0,.18);
  opacity: 0; transform: translateY(4px);
  transition: all .2s;
}
.dish:hover .quick-add { opacity: 1; transform: translateY(0); }
.quick-add.show-pop { background: var(--primary); color: #fff; transform: scale(1.15); }

.info { padding: 14px 15px 16px; }
.name { font-weight: 700; font-size: 15.5px; margin-bottom: 6px; color: var(--text); }
.rate-line { display: flex; align-items: center; gap: 6px; margin-bottom: 9px; font-size: 12px; }
.stars { color: #f5a623; letter-spacing: 1px; }
.rate { color: #f5a623; font-weight: 700; }
.rcount { color: var(--muted); }
.row { display: flex; justify-content: space-between; align-items: center; }
.price { color: var(--primary-deep); font-weight: 800; font-size: 18px; }
.price::before { content: '¥'; font-size: 13px; margin-right: 1px; }
.stock { font-size: 12px; color: var(--muted); }
.stock.low { color: var(--danger); font-weight: 600; }

/* 空状态 */
.empty { text-align: center; padding: 48px 0; color: var(--muted); }
.empty-emoji { font-size: 48px; margin-bottom: 10px; }

/* 分页 */
.pager { display: flex; gap: 14px; align-items: center; justify-content: center; margin-top: 26px; }
.page-nums { display: flex; gap: 6px; }
.pg {
  min-width: 34px; height: 34px; padding: 0 10px;
  border-radius: 10px; border: 1px solid var(--border);
  background: #fff; cursor: pointer; font-size: 13px; font-weight: 600;
  transition: all .15s;
}
.pg.on { background: var(--primary-grad); color: #fff; border-color: transparent; }
.pg.dots { border: none; background: transparent; cursor: default; color: var(--muted); }
.pg:hover:not(.on):not(.dots) { border-color: var(--primary); color: var(--primary-deep); }

/* 热销榜 / 个性化推荐 */
.rec-panel { margin-bottom: 18px; padding: 16px 18px; background: linear-gradient(135deg, #fffaf3, #fff 65%); }
.rec-head { display: flex; align-items: center; justify-content: space-between; margin-bottom: 12px; }
.rec-title { font-size: 17px; font-weight: 800; color: var(--text); }
.rec-sub { font-size: 12px; color: var(--muted); margin-top: 3px; }
.rec-badge { font-size: 11px; color: var(--primary-deep); background: #fff1e8; border: 1px solid #ffd6bf; padding: 4px 10px; border-radius: 999px; }
.rec-list { display: grid; grid-template-columns: repeat(4, 1fr); gap: 12px; }
.rec-item {
  display: flex; align-items: center; gap: 10px; padding: 10px;
  background: #fff; border: 1px solid var(--border); border-radius: 12px; cursor: pointer;
  transition: transform .18s, box-shadow .18s, border-color .18s;
}
.rec-item:hover { transform: translateY(-2px); border-color: var(--primary); box-shadow: var(--shadow-sm); }
.rec-rank {
  width: 22px; height: 22px; flex-shrink: 0; border-radius: 7px;
  display: flex; align-items: center; justify-content: center;
  background: #f2f3f5; color: var(--muted); font-size: 12px; font-weight: 800;
}
.rec-rank.top { background: var(--primary-grad); color: #fff; }
.rec-item img { width: 52px; height: 52px; border-radius: 9px; object-fit: cover; background: #f5f1ea; }
.rec-info { min-width: 0; flex: 1; }
.rec-name { font-size: 13.5px; font-weight: 700; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.rec-meta { font-size: 12px; color: var(--muted); margin-top: 4px; }
.rec-add { flex-shrink: 0; }
@media (max-width: 900px) { .rec-list { grid-template-columns: repeat(2, 1fr); } }
@media (max-width: 560px) { .rec-list { grid-template-columns: 1fr; } .rec-badge { display: none; } }
</style>
