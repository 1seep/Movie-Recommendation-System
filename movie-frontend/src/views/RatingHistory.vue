<template>
  <div class="rating-history-container">
    <div class="page-header">
      <h2>📝 我的评价记录</h2>
      <p class="subtitle">查看和修改您对电影的评价和评论</p>
    </div>

    <div v-if="loading" class="loading-wrapper">
      <el-icon class="loading-icon" :size="40"><Loading /></el-icon>
      <p>加载中...</p>
    </div>

    <div v-else-if="ratingList.length === 0" class="empty-wrapper">
      <el-empty description="还没有评价记录" />
      <el-button type="primary" @click="$router.push('/home')">去评分</el-button>
    </div>

    <div v-else class="rating-list">
      <div v-for="item in ratingList" :key="item.ratingId" class="rating-card">
        <div class="card-left" @click="goToMovie(item.movieId)">
          <img :src="getImageUrl(item.posterUrl)" :alt="item.movieTitle" class="poster" />
        </div>
        <div class="card-right">
          <div class="movie-info" @click="goToMovie(item.movieId)">
            <h3 class="movie-title">{{ item.movieTitle }}</h3>
            <p class="movie-type">{{ item.movieType }}</p>
          </div>
          <div class="rating-section">
            <span class="rating-label">我的评分：</span>
            <el-rate
              v-model="item.score"
              :max="5"
              @change="handleRatingChange(item)"
              class="rating-stars"
            />
          </div>
          <div class="comment-section">
            <span class="comment-label">我的评论：</span>
            <el-input
              v-model="item.comment"
              type="textarea"
              :rows="2"
              placeholder="写下你的观影感受..."
              maxlength="500"
              show-word-limit
            />
            <el-button size="small" type="primary" @click="saveComment(item)" style="margin-top: 8px">
              保存评论
            </el-button>
          </div>
          <div class="card-footer">
            <div class="rating-time">评价时间：{{ formatTime(item.ratingTime) }}</div>
            <el-button size="small" type="danger" @click="deleteRating(item)">删除评价</el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ratingApi } from '../api'
import { Loading } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'RatingHistory',
  components: { Loading },
  data() {
    return {
      ratingList: [],
      loading: false
    }
  },
  mounted() {
    this.loadRatingHistory()
  },
  methods: {
    async loadRatingHistory() {
      this.loading = true
      try {
        const res = await ratingApi.getHistory()
        this.ratingList = res.data
      } catch (error) {
        console.error('获取评价记录失败:', error)
        ElMessage.error('获取评价记录失败')
      } finally {
        this.loading = false
      }
    },
    async handleRatingChange(item) {
      try {
        await ratingApi.updateRating(item.ratingId, { score: item.score, comment: item.comment })
        ElMessage.success('评分已更新')
      } catch (error) {
        console.error('修改评分失败:', error)
        ElMessage.error('修改评分失败')
        this.loadRatingHistory()
      }
    },
    async saveComment(item) {
      try {
        await ratingApi.updateRating(item.ratingId, { score: item.score, comment: item.comment })
        ElMessage.success('评论已保存')
      } catch (error) {
        console.error('保存评论失败:', error)
        ElMessage.error('保存评论失败')
        this.loadRatingHistory()
      }
    },
    async deleteRating(item) {
      try {
        await ElMessageBox.confirm('确定要删除这条评价吗？', '确认删除', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await ratingApi.deleteRating(item.ratingId)
        ElMessage.success('评价已删除')
        this.loadRatingHistory()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除评价失败:', error)
          ElMessage.error('删除评价失败')
        }
      }
    },
    goToMovie(movieId) {
      this.$router.push(`/movie/${movieId}`)
    },
    formatTime(time) {
      if (!time) return ''
      const date = new Date(time)
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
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
.rating-history-container {
  max-width: 900px;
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

.rating-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.rating-card {
  display: flex;
  background: var(--surface);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-card);
  overflow: hidden;
  border: 1px solid var(--edge);
  transition: transform 0.22s ease, box-shadow 0.22s ease, border-color 0.22s ease;
}

.rating-card:hover {
  transform: translateY(-3px);
  box-shadow: var(--shadow-card-hover);
  border-color: rgba(37, 99, 235, 0.12);
}

.card-left {
  flex-shrink: 0;
  cursor: pointer;
}

.poster {
  width: 120px;
  height: 160px;
  object-fit: cover;
  border-right: 1px solid var(--edge);
}

.card-right {
  flex: 1;
  padding: 20px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.movie-info {
  cursor: pointer;
  margin-bottom: 12px;
}

.movie-title {
  margin: 0 0 8px 0;
  font-size: 20px;
  font-weight: 650;
  color: var(--ink);
}

.movie-type {
  margin: 0;
  color: var(--ink-muted);
  font-size: 14px;
}

.rating-section {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.rating-label {
  font-size: 14px;
  color: var(--ink-muted);
  white-space: nowrap;
}

.rating-stars {
  --el-rate-icon-size: 24px;
}

.comment-section {
  margin-bottom: 12px;
}

.comment-label {
  font-size: 14px;
  color: var(--ink-muted);
  display: block;
  margin-bottom: 8px;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.rating-time {
  font-size: 12px;
  color: var(--ink-faint);
}
</style>
