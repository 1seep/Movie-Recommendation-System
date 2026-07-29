<template>
  <div class="ranking-container">
    <div class="page-header">
      <h2>🏆 热门榜单</h2>
      <p class="subtitle">根据用户评分评选出的高分电影</p>
    </div>

    <div v-if="loading" class="loading-wrapper">
      <el-icon class="loading-icon" :size="40"><Loading /></el-icon>
      <p>加载中...</p>
    </div>

    <div v-else-if="movies.length === 0" class="empty-wrapper">
      <el-empty description="暂无评分数据" />
    </div>

    <div v-else class="ranking-list">
      <div
        v-for="(movie, index) in movies"
        :key="movie.id"
        class="ranking-card"
        :class="{ 'top-three': index < 3 }"
        @click="goToMovie(movie.id)"
      >
        <div class="rank-number" :class="getRankClass(index)">
          {{ index + 1 }}
        </div>
        <div class="movie-poster-wrapper">
          <img :src="getImageUrl(movie.posterUrl)" :alt="movie.name" class="movie-poster" />
        </div>
        <div class="movie-info">
          <h3 class="movie-title">{{ movie.name }}</h3>
          <p class="movie-type">{{ movie.type }}</p>
          <div class="movie-meta">
            <span class="director">{{ movie.director }}</span>
          </div>
        </div>
        <div class="movie-score">
          <span class="score-value">{{ movie.score }}</span>
          <span class="score-label">分</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { statisticsApi } from '../api'
import { Loading } from '@element-plus/icons-vue'

export default {
  name: 'Ranking',
  components: { Loading },
  data() {
    return {
      movies: [],
      loading: false
    }
  },
  mounted() {
    this.loadTopMovies()
  },
  methods: {
    async loadTopMovies() {
      this.loading = true
      try {
        const res = await statisticsApi.getTopMovies()
        this.movies = res.data
      } catch (error) {
        console.error('获取热门榜单失败:', error)
      } finally {
        this.loading = false
      }
    },
    getRankClass(index) {
      if (index === 0) return 'gold'
      if (index === 1) return 'silver'
      if (index === 2) return 'bronze'
      return ''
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
.ranking-container {
  max-width: 900px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  text-align: center;
  margin-bottom: 30px;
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

.ranking-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.ranking-card {
  display: flex;
  align-items: center;
  background: var(--surface);
  border-radius: var(--radius-lg);
  padding: 14px 18px;
  box-shadow: var(--shadow-card);
  border: 1px solid var(--edge);
  cursor: pointer;
  transition: transform 0.22s ease, box-shadow 0.22s ease, border-color 0.22s ease;
}

.ranking-card:hover {
  transform: translateX(4px);
  box-shadow: var(--shadow-card-hover);
  border-color: rgba(37, 99, 235, 0.15);
}

.ranking-card.top-three {
  background: linear-gradient(135deg, #fff 0%, var(--surface-muted) 100%);
  border-color: rgba(37, 99, 235, 0.12);
}

.rank-number {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: var(--surface-muted);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  font-weight: 700;
  color: var(--ink-muted);
  flex-shrink: 0;
  margin-right: 16px;
  border: 1px solid var(--edge);
}

.rank-number.gold {
  background: linear-gradient(135deg, #ffd700 0%, #ffb300 100%);
  color: #fff;
  font-size: 22px;
  box-shadow: 0 4px 15px rgba(255, 179, 0, 0.4);
}

.rank-number.silver {
  background: linear-gradient(135deg, #c0c0c0 0%, #a0a0a0 100%);
  color: #fff;
  font-size: 20px;
  box-shadow: 0 4px 15px rgba(160, 160, 160, 0.4);
}

.rank-number.bronze {
  background: linear-gradient(135deg, #cd7f32 0%, #a0522d 100%);
  color: #fff;
  font-size: 20px;
  box-shadow: 0 4px 15px rgba(160, 82, 45, 0.4);
}

.movie-poster-wrapper {
  flex-shrink: 0;
}

.movie-poster {
  width: 70px;
  height: 100px;
  object-fit: cover;
  border-radius: var(--radius-sm);
  border: 1px solid var(--edge);
  box-shadow: var(--shadow-xs);
}

.movie-info {
  flex: 1;
  margin: 0 16px;
  min-width: 0;
}

.movie-title {
  margin: 0 0 4px 0;
  font-size: 17px;
  font-weight: 650;
  color: var(--ink);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.movie-type {
  margin: 0 0 4px 0;
  font-size: 13px;
  font-weight: 600;
  color: var(--primary);
}

.movie-meta {
  font-size: 12px;
  color: var(--ink-soft);
}

.director {
  display: inline-block;
}

.movie-score {
  text-align: center;
  flex-shrink: 0;
  margin-left: 16px;
}

.score-value {
  display: block;
  font-size: 30px;
  font-weight: 700;
  color: var(--primary);
  line-height: 1;
}

.score-label {
  font-size: 13px;
  color: var(--ink-soft);
}
</style>
