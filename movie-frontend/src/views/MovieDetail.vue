<template>
  <div class="movie-detail" v-if="movie">
    <div class="movie-detail-header">
      <img :src="getImageUrl(movie.posterUrl)" :alt="movie.title" class="movie-detail-poster">
      <div class="movie-detail-info">
        <h1 class="movie-detail-title">{{ movie.title }}</h1>
        <div class="movie-detail-meta">
          <p><strong>类型：</strong>{{ movie.type }}</p>
          <p><strong>导演：</strong>{{ movie.director }}</p>
          <p><strong>年份：</strong>{{ movie.year }}</p>
          <p><strong>平均评分：</strong>{{ averageRating }} 分</p>
        </div>

        <div class="action-buttons">
          <el-button
            :type="isFavorited ? 'danger' : 'warning'"
            @click="toggleFavorite"
            size="large"
          >
            {{ isFavorited ? '❤️ 已收藏' : '🤍 收藏' }}
          </el-button>
        </div>

        <div class="rating-section">
          <h3>我的评分</h3>
          <div class="star-rating">
            <span
              v-for="star in 5"
              :key="star"
              class="star"
              :class="{ active: star <= currentRating }"
              @click="rateMovie(star)"
            >
              ★
            </span>
          </div>
          <p v-if="userRating">您已评分：{{ userRating.score }} 分</p>
          <p v-else>请点击星星进行评分</p>
        </div>

        <div class="comment-section">
          <h3>我的评论</h3>
          <el-input
            v-model="userComment"
            type="textarea"
            :rows="3"
            placeholder="写下你的观影感受..."
            maxlength="500"
            show-word-limit
          />
          <el-button type="primary" @click="saveComment" :disabled="!userRating" style="margin-top: 12px">
            {{ userRating ? '保存评论' : '请先评分' }}
          </el-button>
        </div>

        <div class="public-comments-section">
          <h3>观众评论</h3>
          <p v-if="publicComments.length === 0" class="no-comments-hint">暂无公开评论，发表第一条吧</p>
          <ul v-else class="public-comment-list">
            <li v-for="c in publicComments" :key="c.ratingId" class="public-comment-item">
              <div class="public-comment-meta">
                <span class="public-comment-author">{{ c.displayName }}</span>
                <span class="public-comment-score">{{ c.score }} 分</span>
                <span class="public-comment-time">{{ formatCommentTime(c.ratingTime) }}</span>
              </div>
              <p class="public-comment-text">{{ c.comment }}</p>
              <div class="public-comment-actions">
                <el-button
                  size="small"
                  :type="c.likedByMe ? 'danger' : 'default'"
                  :disabled="c.ownComment"
                  @click="toggleCommentLike(c)"
                >
                  {{ c.likedByMe ? '已赞' : '点赞' }} {{ c.likeCount ?? 0 }}
                </el-button>
                <span v-if="c.ownComment" class="own-comment-tag">我的评论</span>
              </div>
            </li>
          </ul>
        </div>

        <el-button type="primary" @click="$router.go(-1)" style="margin-top: 20px">
          返回
        </el-button>
      </div>
    </div>

    <div class="movie-detail-description">
      <h3>剧情简介</h3>
      <p>{{ movie.description || '暂无剧情简介' }}</p>
    </div>

    <div class="similar-movies-section" v-if="similarMovies.length > 0">
      <h3>🎬 同类型电影推荐</h3>
      <div class="similar-movies-grid">
        <div
          v-for="item in similarMovies"
          :key="item.id"
          class="similar-movie-card"
          @click="goToMovie(item.id)"
        >
          <img :src="getImageUrl(item.posterUrl)" :alt="item.title" class="similar-poster" />
          <div class="similar-info">
            <h4 class="similar-title">{{ item.title }}</h4>
            <p class="similar-type">{{ item.type }}</p>
          </div>
        </div>
      </div>
    </div>
  </div>

  <div v-else style="text-align: center; padding: 100px;">
    <p>加载中...</p>
  </div>
</template>

<script>
import { movieApi, ratingApi, favoriteApi } from '../api'
import { ElMessage } from 'element-plus'

export default {
  name: 'MovieDetail',
  data() {
    return {
      movie: null,
      averageRating: '0.0',
      userRating: null,
      currentRating: 0,
      userComment: '',
      isFavorited: false,
      similarMovies: [],
      publicComments: []
    }
  },
  async mounted() {
    await this.loadAllForMovie()
  },
  watch: {
    '$route.params.id'(newId, oldId) {
      if (newId == null || newId === oldId) return
      this.loadAllForMovie()
      window.scrollTo({ top: 0, behavior: 'smooth' })
    }
  },
  methods: {
    async loadAllForMovie() {
      await this.loadMovieDetail()
      await this.loadUserRating()
      await this.loadAverageRating()
      await this.loadFavoriteStatus()
      await this.loadSimilarMovies()
      await this.loadPublicComments()
    },
    async loadMovieDetail() {
      try {
        const movieId = this.$route.params.id
        const res = await movieApi.getById(movieId)
        this.movie = res.data
      } catch (error) {
        console.error('获取电影详情失败:', error)
        ElMessage.error('电影不存在')
        this.$router.push('/home')
      }
    },

    async loadUserRating() {
      try {
        const movieId = this.$route.params.id
        const res = await ratingApi.getUserRating(movieId)
        this.userRating = res.data
        this.currentRating = this.userRating?.score || 0
        this.userComment = this.userRating?.comment || ''
      } catch (error) {
        this.userRating = null
        this.currentRating = 0
        this.userComment = ''
      }
    },

    async loadAverageRating() {
      try {
        const movieId = this.$route.params.id
        const res = await movieApi.getAverageRating(movieId)
        this.averageRating = res.data.toFixed(1)
      } catch (error) {
        this.averageRating = '0.0'
      }
    },

    async loadFavoriteStatus() {
      try {
        const movieId = this.$route.params.id
        const res = await favoriteApi.check(movieId)
        this.isFavorited = res.data
      } catch (error) {
        this.isFavorited = false
      }
    },

    async loadSimilarMovies() {
      try {
        const movieId = this.$route.params.id
        const res = await movieApi.getSimilarMovies(movieId, { page: 1, size: 6 })
        this.similarMovies = res.data.records
      } catch (error) {
        this.similarMovies = []
      }
    },

    async loadPublicComments() {
      try {
        const movieId = this.$route.params.id
        const res = await ratingApi.getMovieComments(movieId)
        this.publicComments = res.data || []
      } catch (error) {
        this.publicComments = []
      }
    },

    formatCommentTime(t) {
      if (!t) return ''
      const d = typeof t === 'string' ? new Date(t.replace(/-/g, '/')) : new Date(t)
      if (Number.isNaN(d.getTime())) return t
      return d.toLocaleString('zh-CN', { month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
    },

    async toggleCommentLike(row) {
      if (row.ownComment) return
      try {
        const res = await ratingApi.toggleCommentLike(row.ratingId)
        row.likedByMe = res.data.liked
        row.likeCount = res.data.likeCount
      } catch (error) {
        console.error('点赞失败:', error)
      }
    },

    async toggleFavorite() {
      try {
        if (this.isFavorited) {
          await favoriteApi.remove(this.movie.id)
          this.isFavorited = false
          ElMessage.success('已取消收藏')
        } else {
          await favoriteApi.add(this.movie.id)
          this.isFavorited = true
          ElMessage.success('收藏成功')
        }
      } catch (error) {
        console.error('收藏操作失败:', error)
        ElMessage.error('操作失败，请重试')
      }
    },

    async rateMovie(score) {
      try {
        const ratingData = {
          movieId: this.movie.id,
          score: score,
          comment: this.userComment
        }
        await ratingApi.rate(ratingData)
        this.currentRating = score
        await this.loadUserRating()
        await this.loadAverageRating()
        await this.loadPublicComments()
        ElMessage.success('评分成功')
      } catch (error) {
        console.error('评分失败:', error)
        ElMessage.error('评分失败')
      }
    },

    async saveComment() {
      if (!this.userRating) {
        ElMessage.warning('请先评分')
        return
      }
      try {
        const ratingData = {
          movieId: this.movie.id,
          score: this.currentRating,
          comment: this.userComment
        }
        await ratingApi.rate(ratingData)
        await this.loadUserRating()
        await this.loadPublicComments()
        ElMessage.success('评论保存成功')
      } catch (error) {
        console.error('保存评论失败:', error)
        ElMessage.error('保存评论失败')
      }
    },

    goToMovie(movieId) {
      const id = movieId != null ? String(movieId) : ''
      if (!id || id === String(this.$route.params.id)) return
      this.$router.push({ name: 'MovieDetail', params: { id } })
    },

    getImageUrl(posterUrl) {
      if (!posterUrl) {
        return '/placeholder-movie.jpg'
      }
      if (posterUrl.startsWith('http')) {
        return posterUrl
      }
      return `http://localhost:8080${posterUrl}`
    }
  }
}
</script>

<style scoped>
.movie-detail {
  max-width: 1100px;
  margin: 0 auto;
  padding: 12px 0 24px;
}

.movie-detail-header {
  display: flex;
  gap: 40px;
  background: var(--surface);
  border-radius: var(--radius-lg);
  padding: 24px 28px;
  box-shadow: var(--shadow-card);
  border: 1px solid var(--edge);
  margin-bottom: 20px;
}

.movie-detail-poster {
  width: 280px;
  height: 400px;
  object-fit: cover;
  border-radius: var(--radius-md);
  flex-shrink: 0;
  border: 1px solid var(--edge);
  box-shadow: var(--shadow-card);
}

.movie-detail-info {
  flex: 1;
}

.movie-detail-title {
  font-size: 28px;
  margin: 0 0 16px 0;
  font-weight: 700;
  color: var(--ink);
  letter-spacing: -0.02em;
}

.movie-detail-meta p {
  margin: 10px 0;
  font-size: 15px;
  color: var(--ink-muted);
}

.movie-detail-meta strong {
  color: var(--ink);
}

.action-buttons {
  margin: 20px 0;
}

.rating-section,
.comment-section {
  margin: 24px 0;
}

.public-comments-section {
  margin: 24px 0;
  background: var(--surface);
  border: 1px solid var(--edge);
  border-radius: var(--radius-lg);
  padding: 18px 20px;
  box-shadow: var(--shadow-card);
}

.public-comments-section h3 {
  margin: 0 0 12px 0;
  font-size: 15px;
  font-weight: 650;
  color: var(--ink);
}

.no-comments-hint {
  color: var(--ink-soft);
  font-size: 14px;
  margin: 0;
}

.public-comment-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.public-comment-item {
  padding: 14px 0;
  border-bottom: 1px solid var(--edge);
}

.public-comment-item:last-child {
  border-bottom: none;
}

.public-comment-meta {
  display: flex;
  flex-wrap: wrap;
  align-items: baseline;
  gap: 10px;
  margin-bottom: 8px;
}

.public-comment-author {
  font-weight: 600;
  color: var(--ink);
}

.public-comment-score {
  font-size: 13px;
  color: #d97706;
}

.public-comment-time {
  font-size: 12px;
  color: var(--ink-faint);
  margin-left: auto;
}

.public-comment-text {
  margin: 0 0 10px 0;
  font-size: 14px;
  line-height: 1.6;
  color: var(--ink-muted);
  white-space: pre-wrap;
  word-break: break-word;
}

.public-comment-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.own-comment-tag {
  font-size: 12px;
  color: var(--ink-soft);
}

.rating-section h3,
.comment-section h3 {
  margin: 0 0 12px 0;
  font-size: 15px;
  font-weight: 650;
  color: var(--ink);
}

.star-rating {
  font-size: 32px;
  cursor: pointer;
}

.star {
  color: #e2e8f0;
  transition: color 0.2s, transform 0.2s;
}

.star:hover {
  transform: scale(1.1);
}

.star.active {
  color: #f59e0b;
}

.movie-detail-description {
  background: var(--surface);
  border-radius: var(--radius-lg);
  padding: 22px 24px;
  box-shadow: var(--shadow-card);
  border: 1px solid var(--edge);
  margin-bottom: 20px;
}

.movie-detail-description h3 {
  margin: 0 0 14px 0;
  font-size: 17px;
  font-weight: 650;
  color: var(--ink);
}

.movie-detail-description p {
  font-size: 15px;
  line-height: 1.8;
  color: var(--ink-muted);
  margin: 0;
}

.similar-movies-section {
  background: var(--surface);
  border-radius: var(--radius-lg);
  padding: 22px 24px;
  box-shadow: var(--shadow-card);
  border: 1px solid var(--edge);
}

.similar-movies-section h3 {
  margin: 0 0 18px 0;
  font-size: 17px;
  font-weight: 650;
  color: var(--ink);
}

.similar-movies-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 16px;
}

.similar-movie-card {
  background: var(--surface-muted);
  border-radius: var(--radius-md);
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.25s ease, box-shadow 0.25s ease;
  border: 1px solid var(--edge);
  box-shadow: var(--shadow-xs);
}

.similar-movie-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-card-hover);
  border-color: rgba(37, 99, 235, 0.15);
}

.similar-poster {
  width: 100%;
  height: 200px;
  object-fit: cover;
}

.similar-info {
  padding: 10px;
}

.similar-title {
  margin: 0 0 4px 0;
  font-size: 13px;
  color: var(--ink);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.similar-type {
  margin: 0;
  font-size: 11px;
  color: var(--ink-soft);
}

@media (max-width: 900px) {
  .movie-detail-header {
    flex-direction: column;
    align-items: center;
  }

  .movie-detail-poster {
    width: 200px;
    height: 280px;
  }

  .similar-movies-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}
</style>
