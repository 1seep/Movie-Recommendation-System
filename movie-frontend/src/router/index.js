import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Home from '../views/Home.vue'
import MovieDetail from '../views/MovieDetail.vue'
import Admin from '../views/Admin.vue'
import AIRecommend from '../views/AIRecommend.vue'

import RatingHistory from '../views/RatingHistory.vue'
import AdminRating from '../views/AdminRating.vue'
import Dashboard from '../views/Dashboard.vue'
import Favorites from '../views/Favorites.vue'
import Ranking from '../views/Ranking.vue'

const routes = [
  {
    path: '/',
    redirect: '/home'
  },
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  {
    path: '/home',
    name: 'Home',
    component: Home
  },
  {
    path: '/movie/:id',
    name: 'MovieDetail',
    component: MovieDetail
  },
  {
    path: '/admin',
    name: 'Admin',
    component: Admin
  },
  {
    path: '/ai-recommend',
    name: 'AIRecommend',
    component: AIRecommend
  },
  {
    path: '/my-ratings',
    name: 'RatingHistory',
    component: RatingHistory
  },
  {
    path: '/admin/ratings',
    name: 'AdminRating',
    component: AdminRating
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: Dashboard
  },
  {
    path: '/favorites',
    name: 'Favorites',
    component: Favorites
  },
  {
    path: '/ranking',
    name: 'Ranking',
    component: Ranking
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const user = localStorage.getItem('user')
  if (to.path !== '/login' && !user) {
    next('/login')
  } else {
    next()
  }
})

export default router