import { defineStore } from 'pinia'
import { login, getUserInfo, logout } from '@/api/auth'
import { getToken, setToken, removeToken } from '@/utils/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: getToken(),
    user: null,
    roles: [],
    permissions: [],
    menus: []
  }),
  
  getters: {
    isLogin: state => !!state.token,
    isAdmin: state => state.roles.some(r => r.roleKey === 'admin'),
    isTeacher: state => state.roles.some(r => r.roleKey === 'teacher')
  },
  
  actions: {
    async login(username, password) {
      const res = await login({ username, password })
      this.token = res.data.token
      setToken(res.data.token)
      return res
    },
    
    async getUserInfo() {
      const res = await getUserInfo()
      this.user = res.data.user
      this.roles = res.data.roles || []
      this.permissions = res.data.permissions || []
      this.menus = res.data.menus || []
      return res
    },
    
    async logout() {
      try {
        await logout()
      } catch (e) {}
      this.token = null
      this.user = null
      this.roles = []
      this.permissions = []
      this.menus = []
      removeToken()
    },
    
    hasPermission(permission) {
      if (this.isAdmin) return true
      return this.permissions.includes(permission)
    }
  }
})








