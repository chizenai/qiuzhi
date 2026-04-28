import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import api from '@/api'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('user') || 'null'))

  const isLoggedIn = computed(() => !!token.value)
  
  const isAdmin = computed(() => userInfo.value?.roles?.includes('ADMIN') || false)
  const isJobSeeker = computed(() => userInfo.value?.roles?.includes('JOB_SEEKER') || false)
  const isRecruiter = computed(() => userInfo.value?.roles?.includes('RECRUITER') || false)

  async function login(credentials) {
    const response = await api.post('/auth/login', credentials)
    const data = response.data
    token.value = data.token
    userInfo.value = data.user
    localStorage.setItem('token', data.token)
    localStorage.setItem('user', JSON.stringify(data.user))
    return data
  }

  async function register(userData) {
    const response = await api.post('/auth/register', userData)
    return response.data
  }

  async function fetchCurrentUser() {
    try {
      const response = await api.get('/auth/me')
      userInfo.value = response.data
      localStorage.setItem('user', JSON.stringify(response.data))
      return response.data
    } catch (error) {
      console.error('Failed to fetch user:', error)
      throw error
    }
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  function hasRole(role) {
    return userInfo.value?.roles?.includes(role) || false
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    isAdmin,
    isJobSeeker,
    isRecruiter,
    login,
    register,
    fetchCurrentUser,
    logout,
    hasRole
  }
})
