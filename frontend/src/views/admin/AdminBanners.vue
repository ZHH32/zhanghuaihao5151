<template>
  <h1 class="page-title">轮播图管理 <button class="btn sm" style="float:right" @click="openNew">＋ 新增轮播图</button></h1>
  <div class="card">
    <table class="grid">
      <thead><tr><th>ID</th><th>预览</th><th>标题</th><th>跳转菜品</th><th>排序</th><th>状态</th><th>操作</th></tr></thead>
      <tbody>
        <tr v-for="b in banners" :key="b.id">
          <td>{{ b.id }}</td>
          <td><img :src="withImageVersion(b.imageUrl)" class="thumb" /></td>
          <td>{{ b.title }}</td>
          <td>{{ b.linkUrl || '—' }}</td>
          <td>{{ b.sort }}</td>
          <td><span :class="['tag', b.status === 'SHOW' ? 'on' : 'off']">{{ b.status === 'SHOW' ? '显示' : '隐藏' }}</span></td>
          <td>
            <button class="btn sm plain" @click="openEdit(b)">编辑</button>
            <button class="btn sm danger" @click="del(b)">删除</button>
          </td>
        </tr>
      </tbody>
    </table>
  </div>

  <div v-if="show" class="dialog-mask" @click.self="show = false">
    <div class="dialog">
      <h3>{{ editing ? '编辑轮播图' : '新增轮播图' }}</h3>
      <div class="field"><label>标题</label><input v-model="form.title" /></div>
      <div class="field"><label>图片（PNG/JPG，不超过 2MB）</label>
        <input type="file" accept=".png,.jpg,.jpeg" @change="onFile" />
        <img v-if="form.imageUrl" :src="form.imageUrl + '?v=' + (form.id || Date.now())" class="preview" style="margin-top:8px" />
      </div>
      <div class="field"><label>跳转菜品 ID（可空）</label><input v-model="form.linkUrl" type="number" /></div>
      <div class="field"><label>排序（小的在前）</label><input v-model="form.sort" type="number" /></div>
      <div class="field"><label>状态</label>
        <select v-model="form.status"><option value="SHOW">显示</option><option value="HIDE">隐藏</option></select>
      </div>
      <button class="btn" :disabled="saving" @click="save">保 存</button>
      <div class="error-msg" v-if="error">{{ error }}</div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref, reactive } from 'vue'
import { apiAdminBanners, apiAdminCreateBanner, apiAdminUpdateBanner, apiAdminDeleteBanner, apiAdminUpload } from '../../api'
import { withImageVersion } from '../../utils/image'

const banners = ref([])
const show = ref(false)
const editing = ref(null)
const saving = ref(false)
const error = ref('')
const form = reactive({ title: '', imageUrl: '', linkUrl: null, sort: 1, status: 'SHOW' })

async function load() {
  banners.value = await apiAdminBanners()
}

function openNew() {
  error.value = ''
  editing.value = null
  Object.assign(form, { title: '', imageUrl: '', linkUrl: null, sort: 1, status: 'SHOW' })
  show.value = true
}

function openEdit(b) {
  error.value = ''
  editing.value = b
  Object.assign(form, { title: b.title, imageUrl: b.imageUrl, linkUrl: b.linkUrl, sort: b.sort, status: b.status })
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
    const payload = { ...form, linkUrl: form.linkUrl || null, sort: Number(form.sort) }
    if (editing.value) {
      await apiAdminUpdateBanner(editing.value.id, payload)
    } else {
      await apiAdminCreateBanner(payload)
    }
    show.value = false
    load()
  } catch (e) {
    error.value = e.message
  } finally {
    saving.value = false
  }
}

async function del(b) {
  if (!confirm(`确认删除轮播图「${b.title}」？`)) return
  try {
    await apiAdminDeleteBanner(b.id)
    load()
  } catch (e) {
    alert(e.message)
  }
}

onMounted(load)
</script>

<style scoped>
.thumb { width: 120px; height: 44px; object-fit: cover; border-radius: 8px; }
.preview { width: 100%; height: 120px; object-fit: cover; border-radius: 8px; }
</style>
