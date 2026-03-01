import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(null)
  const saved = localStorage.getItem('userInfo')
  if (saved) {
    try {
      userInfo.value = JSON.parse(saved)
    } catch (_) {}
  }

  function setAuth(t, info) {
    token.value = t || ''
    userInfo.value = info || null
    if (t) localStorage.setItem('token', t)
    else localStorage.removeItem('token')
    if (info) localStorage.setItem('userInfo', JSON.stringify(info))
    else localStorage.removeItem('userInfo')
  }

  function logout() {
    setAuth('', null)
  }

  return { token, userInfo, setAuth, logout }
})
