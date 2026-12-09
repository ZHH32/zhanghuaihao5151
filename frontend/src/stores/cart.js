// 购物车：存 localStorage，结构 [{ productId, name, price, quantity }]
const KEY = 'campus_meal_cart'

function load() {
  try {
    return JSON.parse(localStorage.getItem(KEY)) || []
  } catch {
    return []
  }
}

function save(items) {
  localStorage.setItem(KEY, JSON.stringify(items))
}

export const cart = {
  get items() {
    return load()
  },
  get count() {
    return load().reduce((sum, i) => sum + i.quantity, 0)
  },
  add(product, quantity = 1) {
    const items = load()
    const found = items.find((i) => i.productId === product.id)
    if (found) {
      found.quantity += quantity
    } else {
      items.push({ productId: product.id, name: product.name, price: Number(product.price), quantity })
    }
    save(items)
  },
  setQuantity(productId, quantity) {
    let items = load()
    if (quantity <= 0) {
      items = items.filter((i) => i.productId !== productId)
    } else {
      const found = items.find((i) => i.productId === productId)
      if (found) found.quantity = quantity
    }
    save(items)
  },
  clear() {
    save([])
  }
}
