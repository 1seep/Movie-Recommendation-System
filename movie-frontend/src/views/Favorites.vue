<template>
  <div class="favorites-container">
    <div class="page-header">
      <h2>❤️ 我的收藏</h2>
      <p class="subtitle">收藏您喜欢的电影</p>
    </div>

    <div v-if="loading" class="loading-wrapper">
      <el-icon class="loading-icon" :size="40"><Loading /></el-icon>
      <p>加载中...</p>
    </div>

    <div v-else-if="movies.length === 0" class="empty-wrapper">
      <el-empty description="还没有收藏任何电影" />
      <el-button type="primary" @click="$router.push('/home')">去首页看看</el-button>
    </div>

    <div v-else>
      <div class="movie-grid">
        <div v-for="movie in movies" :key="movie.id" class="movie-card">
          <img :src="getImageUrl(movie.posterUrl)" :alt="movie.title" class="movie-poster" @click="goToMovie(movie.id)">
          <div class="movie-info">
            <h3 class="movie-title" @click="goToMovie(movie.id)">{{ movie.title }}</h3>
            <p class="movie-type">{{ movie.type }} · {{ movie.year }}</p>
            <div class="movie-actions">
              <el-button size="small" type="primary" @click="goToMovie(movie.id)">查看详情</el-button>
              <el-button size="small" type="danger" @click="removeFavorite(movie.id)">取消收藏</el-button>
            </div>
          </div>
        </div>
      </div>

      <div class="pagination-wrapper" v-if="total > pageSize">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[8, 12, 16, 24]"
          layout="total, sizes, prev, pager, next"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </div>
  </div>
</template>

<script>
import { favoriteApi } from '../api'
import { Loading } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'Favorites',
  components: { Loading },
  data() {
    return {
      movies: [],
      loading: false,
      currentPage: 1,
      pageSize: 12,
      total: 0
    }
  },
  mounted() {
    this.loadFavorites()
  },
  methods: {
    async loadFavorites() {
      this.loading = true
      try {
        const res = await favoriteApi.getList({
          page: this.currentPage,
          size: this.pageSize
        })
        this.movies = res.data.records
        this.total = res.data.total
      } catch (error) {
        console.error('获取收藏列表失败:', error)
        ElMessage.error('获取收藏列表失败')
      } finally {
        this.loading = false
      }
    },
    async removeFavorite(movieId) {
      try {
        await ElMessageBox.confirm('确定要取消收藏这部电影吗？', '确认取消', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await favoriteApi.remove(movieId)
        ElMessage.success('已取消收藏')
        this.loadFavorites()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('取消收藏失败:', error)
        }
      }
    },
    handlePageChange(page) {
      this.currentPage = page
      this.loadFavorites()
    },
    handleSizeChange(size) {
      this.pageSize = size
      this.currentPage = 1
      this.loadFavorites()
    },
    goToMovie(movieId) {
      this.$router.push(`/movie/${movieId}`)
    },
    getImageUrl(posterUrl) {
      if (!posterUrl) return '/placeholder-movie.jpg'
      if (posterUrl.startsWith('http')) return posterUrl
      return `http://localhost:8080${posterUrl}`
    }
  }
}
</script>

<style scoped>
.favorites-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  text-align: center;
  margin-bottom: 24px;
}

.page-header h2 {
  margin: 0 0 8px 0;
  font-size: 26px;
  font-weight: 700;
  color: var(--ink);
  letter-spacing: -0.02em;
}

.subtitle {
  color: var(--ink-soft);
  margin: 0;
  font-size: 14px;
}

.loading-wrapper,
.empty-wrapper {
  text-align: center;
  padding: 60px 0;
}

.loading-icon {
  animation: spin 1s linear infinite;
  color: var(--primary);
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.movie-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}

.movie-card {
  background: var(--surface);
  border-radius: var(--radius-lg);
  overflow: hidden;
  box-shadow: var(--shadow-card);
  border: 1px solid var(--edge);
  transition: transform 0.22s ease, box-shadow 0.22s ease, border-color 0.22s ease;
}

.movie-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-card-hover);
  border-color: rgba(37, 99, 235, 0.12);
}

.movie-poster {
  width: 100%;
  height: 320px;
  object-fit: cover;
  cursor: pointer;
}

.movie-info {
  padding: 16px;
}

.movie-title {
  margin: 0 0 8px 0;
  font-size: 16px;
  font-weight: 650;
  color: var(--ink);
  cursor: pointer;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color 0.2s;
}

.movie-title:hover {
  color: var(--primary);
}

.movie-type {
  margin: 0 0 12px 0;
  font-size: 13px;
  color: var(--ink-soft);
}

.movie-actions {
  display: flex;
  gap: 8px;
}

.pagination-wrapper {
  margin-top: 30px;
  display: flex;
  justify-content: center;
}

@media (max-width: 900px) {
  .movie-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
  }

  .movie-poster {
    height: 240px;
  }
}

@media (max-width: 600px) {
  .movie-grid {
    grid-template-columns: 1fr;
  }
}
</style>
