import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { UserVO } from '@/types/user'
import { getCurrentUser } from '@/api/auth'

export const useAuthStore = defineStore('auth', () => {
  const user = ref<UserVO | null>(JSON.parse(localStorage.getItem('user') || 'null'))

  const isLoggedIn = computed(() => !!user.value)
  const isAdmin = computed(() => user.value?.role === 'ADMIN')

  function setUser(userData: UserVO) {
    user.value = userData
    localStorage.setItem('user', JSON.stringify(userData))
  }

  function setTokens(accessToken: string, refreshToken: string) {
    localStorage.setItem('accessToken', accessToken)
    localStorage.setItem('refreshToken', refreshToken)
  }

  async function fetchUser() {
    try {
      const userData = await getCurrentUser()
      setUser(userData)
    } catch {
      logout()
    }
  }

  function logout() {
    user.value = null
    localStorage.removeItem('accessToken')
    localStorage.removeItem('refreshToken')
    localStorage.removeItem('user')
  }

  return { user, isLoggedIn, isAdmin, setUser, setTokens, fetchUser, logout }
})
