// 登录状态：token 与用户信息存 localStorage，供各页面与路由守卫读取
const TOKEN_KEY = 'campus_meal_token'
const USER_KEY = 'campus_meal_user'

function loadUser() {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY)) || null
  } catch {
    return null
  }
}

export const auth = {
  get token() {
    return localStorage.getItem(TOKEN_KEY) || ''
  },
  get user() {
    return loadUser()
  },
  get role() {
    return loadUser()?.role || ''
  },
  get nickname() {
    return loadUser()?.nickname || ''
  },
  save(token, user) {
    localStorage.setItem(TOKEN_KEY, token)
    localStorage.setItem(USER_KEY, JSON.stringify(user))
  },
  logout() {
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USER_KEY)
  }
}
