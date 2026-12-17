// 购物车：响应式 items + ES getter（所有访问都直接是值，没有 ref 解包问题）
import { reactive, watch } from 'vue'

const KEY = 'campus_meal_cart'
function load() { try { return JSON.parse(localStorage.getItem(KEY)) || [] } catch { return [] } }

const state = reactive({ items: load() })

watch(() => state.items, (v) => { localStorage.setItem(KEY, JSON.stringify(v)) }, { deep: true })

export const cart = {
  items: state.items,
  get count() { return state.items.reduce((s, i) => s + i.quantity, 0) },
  get total() { return state.items.reduce((s, i) => s + i.price * i.quantity, 0) },
  add(product, quantity = 1) {
    const found = state.items.find(i => i.productId === product.id)
    if (found) found.quantity += quantity
    else state.items.push({ productId: product.id, name: product.name, price: Number(product.price), quantity, imageUrl: product.imageUrl })
  },
  setQuantity(productId, quantity) {
    const found = state.items.find(i => i.productId === productId)
    if (!found) return
    if (quantity <= 0) state.items.splice(state.items.indexOf(found), 1)
    else found.quantity = quantity
  },
  clear() { state.items.splice(0, state.items.length) }
}
