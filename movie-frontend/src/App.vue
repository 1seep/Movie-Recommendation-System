<template>
  <div id="app">
    <div class="header" v-if="$route.path !== '/login'">
      <div class="header-bar">
        <h1 class="brand" @click="goToHome" title="返回首页">🎬 电影推荐</h1>
        <nav class="nav-toolbar" aria-label="主导航">
          <el-button text class="nav-btn" @click="goToHome">首页</el-button>

          <el-dropdown trigger="click" placement="bottom-end">
            <span class="nav-dd-trigger">发现</span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="goToRanking">热门榜单</el-dropdown-item>
                <el-dropdown-item @click="goToAIRecommend">AI 推荐</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>

          <el-button text class="nav-btn" @click="goToDashboard">数据面板</el-button>

          <el-dropdown trigger="click" placement="bottom-end">
            <span class="nav-dd-trigger">我的</span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="goToRatingHistory">我的评价</el-dropdown-item>
                <el-dropdown-item @click="goToFavorites">我的收藏</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>

          <el-dropdown v-if="isAdmin" trigger="click" placement="bottom-end">
            <span class="nav-dd-trigger">管理</span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="goToAdmin">管理电影</el-dropdown-item>
                <el-dropdown-item @click="goToAdminRating">管理评价</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>

          <span class="nav-user" :title="currentUser?.nickname || currentUser?.username">
            {{ currentUser?.nickname || currentUser?.username }}
          </span>
          <el-button text type="danger" class="nav-btn nav-btn-exit" @click="logout">退出</el-button>
        </nav>
      </div>
    </div>
    <div class="container main-wrap">
      <router-view @user-login="handleUserLogin" />
    </div>
  </div>
</template>

<script>
import { userApi } from './api'

export default {
  name: 'App',
  data() {
    return {
      currentUser: null
    }
  },
  computed: {
    isAdmin() {
      return this.currentUser?.role === 'admin'
    }
  },
  watch: {
    '$route'(to, from) {
      if (to.path !== '/login' && to.path !== from.path) {
        this.getCurrentUser()
      }
    }
  },
  async mounted() {
    await this.getCurrentUser()
  },
  methods: {
    async getCurrentUser() {
      this.currentUser = null
      try {
        const res = await userApi.getCurrent()
        this.currentUser = res.data
        localStorage.setItem('user', JSON.stringify(res.data))
      } catch (error) {
        console.error('获取用户信息失败:', error)
        this.currentUser = null
        localStorage.removeItem('user')
        if (this.$route.path !== '/login') {
          this.$router.push('/login')
        }
      }
    },
    goToHome() {
      this.$router.push('/home')
    },
    goToRanking() {
      this.$router.push('/ranking')
    },
    goToDashboard() {
      this.$router.push('/dashboard')
    },
    goToAdmin() {
      this.$router.push('/admin')
    },
    goToAdminRating() {
      this.$router.push('/admin/ratings')
    },
    goToAIRecommend() {
      this.$router.push('/ai-recommend')
    },
    goToRatingHistory() {
      this.$router.push('/my-ratings')
    },
    goToFavorites() {
      this.$router.push('/favorites')
    },
    handleUserLogin(userData) {
      this.currentUser = userData
    },
    async logout() {
      try {
        await userApi.logout()
        localStorage.removeItem('user')
        this.$router.push('/login')
      } catch (error) {
        console.error('退出失败:', error)
      }
    }
  }
}
</script>
