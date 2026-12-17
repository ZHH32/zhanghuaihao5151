// 登录状态：响应式对象 + localStorage 持久化
import { reactive, watch } from 'vue'

const TOKEN_KEY = 'campus_meal_token'
const USER_KEY = 'campus_meal_user'

function readUser() {
  try { return JSON.parse(localStorage.getItem(USER_KEY)) || null } catch { return null }
}

// reactive 对象，界面直接绑定就会响应式更新
const state = reactive({
  token: localStorage.getItem(TOKEN_KEY) || '',
  user: readUser()
})

// 任何变化都写回 localStorage（深度监听 user 变化）
watch(
  () => ({ token: state.token, user: state.user }),
  (v) => {
    if (v.token) {
      localStorage.setItem(TOKEN_KEY, v.token)
      localStorage.setItem(USER_KEY, JSON.stringify(v.user))
    } else {
      localStorage.removeItem(TOKEN_KEY)
      localStorage.removeItem(USER_KEY)
    }
  },
  { deep: true }
)

export const auth = {
  get token() { return state.token },
  get user() { return state.user },
  get role() { return state.user?.role || '' },
  get nickname() { return state.user?.nickname || state.user?.username || '' },
  save(token, user) {
    state.token = token
    state.user = user
  },
  logout() {
    state.token = ''
    state.user = null
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USER_KEY)
  }
}
