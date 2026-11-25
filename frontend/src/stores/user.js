import { defineStore } from 'pinia'
import request from '@/utils/request'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: '',
    user: {},
    roles: [],
    menus: [],
    perms: []
  }),
  actions: {
    async login(payload) {
      const r = await request.post('/auth/login', payload)
      this.token = r.data.token
      this.user = r.data.user
      await this.fetchInfo()
      return r
    },
    async fetchInfo() {
      const r = await request.get('/auth/info')
      this.user = r.data.user
      this.roles = r.data.roles || []
      this.menus = r.data.menus || []
      this.perms = r.data.perms || []
      return r
    },
    setAvatar(url) { this.user.avatar = url },
    clear() {
      this.token = ''; this.user = {}; this.roles = []; this.menus = []; this.perms = []
    }
  },
  persist: { paths: ['token', 'user'] }
})
