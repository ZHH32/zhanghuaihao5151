<template>
  <h1 class="page-title">菜品管理 <button class="btn sm" style="float:right" @click="openNew">＋ 新增菜品</button></h1>
  <div class="card">
    <table class="grid">
      <thead><tr><th>ID</th><th>图片</th><th>名称</th><th>分类</th><th>价格</th><th>库存</th><th>状态</th><th>操作</th></tr></thead>
      <tbody>
        <tr v-for="p in list.records" :key="p.id">
          <td>{{ p.id }}</td>
          <td><img v-if="p.imageUrl" :src="withImageVersion(p.imageUrl)" class="thumb" /><span v-else class="thumb-ph">无图</span></td>
          <td>{{ p.name }}</td>
          <td>{{ p.category }}</td>
          <td>¥{{ p.price }}</td>
          <td>{{ p.stock }}</td>
          <td><span class="tag" :class="p.status.toLowerCase()">{{ p.status === 'ON' ? '上架' : '下架' }}</span></td>
          <td>
            <button class="btn sm plain" @click="openEdit(p)">编辑</button>
            <button v-if="p.status === 'ON'" class="btn sm danger" @click="toggle(p, 'OFF')">下架</button>
            <button v-else class="btn sm" @click="toggle(p, 'ON')">上架</button>
          </td>
        </tr>
      </tbody>
    </table>
    <div class="pager" v-if="list.total > size">
      <button class="btn sm plain" :disabled="page <= 1" @click="load(page - 1)">上一页</button>
      <span>第 {{ page }} / {{ list.pages }} 页 · 共 {{ list.total }} 道</span>
      <button class="btn sm plain" :disabled="page >= list.pages" @click="load(page + 1)">下一页</button>
    </div>
  </div>

  <!-- 新增/编辑弹窗 -->
  <div v-if="show" class="dialog-mask" @click.self="show = false">
    <div class="dialog">
      <h3>{{ editing ? '编辑菜品' : '新增菜品' }}</h3>
      <div class="field"><label>名称</label><input v-model="form.name" /></div>
      <div class="field"><label>分类</label>
        <select v-model="form.category">
          <option>主食</option><option>饮品</option><option>小食</option><option>甜品</option>
        </select>
      </div>
      <div class="field"><label>价格（元）</label><input v-model="form.price" type="number" step="0.01" /></div>
      <div class="field"><label>库存</label><input v-model="form.stock" type="number" /></div>
      <div class="field"><label>描述</label><textarea v-model="form.description" rows="3" /></div>
      <div class="field"><label>图片（PNG/JPG，不超过 2MB）</label>
        <input type="file" accept=".png,.jpg,.jpeg" @change="onFile" />
        <img v-if="form.imageUrl" :src="form.imageUrl + '?v=' + (form.id || Date.now())" class="thumb" style="margin-top:8px" />
      </div>
      <button class="btn" :disabled="saving" @click="save">保 存</button>
      <div class="error-msg" v-if="error">{{ error }}</div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref, reactive } from 'vue'
import { apiAdminProducts, apiAdminCreateProduct, apiAdminUpdateProduct, apiAdminProductStatus, apiAdminUpload } from '../../api'
import { withImageVersion } from '../../utils/image'

const list = ref({ records: [], total: 0, pages: 0 })
const page = ref(1)
const size = 10
const show = ref(false)
const editing = ref(null)
const saving = ref(false)
const error = ref('')
const form = reactive({ name: '', category: '主食', price: null, stock: null, description: '', imageUrl: '' })

async function load(p = 1) {
  page.value = p
  list.value = await apiAdminProducts({ page: page.value, size })
}

function openNew() {
  error.value = ''
  editing.value = null
  Object.assign(form, { name: '', category: '主食', price: null, stock: null, description: '', imageUrl: '' })
  show.value = true
}

function openEdit(p) {
  error.value = ''
  editing.value = p
  Object.assign(form, { name: p.name, category: p.category, price: p.price, stock: p.stock, description: p.description || '', imageUrl: p.imageUrl || '' })
  show.value = true
}

async function onFile(e) {
  const file = e.target.files[0]
  if (!file) return
  try {
    const data = await apiAdminUpload(file)
    form.imageUrl = data.imageUrl
  } catch (err) {
    error.value = err.message
  }
}

async function save() {
  error.value = ''
  saving.value = true
  try {
    if (editing.value) {
      await apiAdminUpdateProduct(editing.value.id, form)
    } else {
      await apiAdminCreateProduct(form)
    }
    show.value = false
    load(page.value)
  } catch (e) {
    error.value = e.message
  } finally {
    saving.value = false
  }
}

async function toggle(p, status) {
  try {
    await apiAdminProductStatus(p.id, status)
    load(page.value)
  } catch (e) {
    alert(e.message)
  }
}

onMounted(() => load(1))
</script>

<style scoped>
.thumb { width: 44px; height: 44px; object-fit: cover; border-radius: 8px; }
.thumb-ph { display: inline-flex; width: 44px; height: 44px; align-items: center; justify-content: center; background: #f0f1f3; border-radius: 8px; color: var(--muted); font-size: 12px; }
.pager { display: flex; gap: 14px; align-items: center; justify-content: center; margin-top: 16px; color: var(--muted); font-size: 13px; }
</style>
