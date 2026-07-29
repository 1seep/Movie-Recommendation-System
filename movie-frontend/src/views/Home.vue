<template>
  <div>
    <div class="search-section">
      <el-row :gutter="20">
        <el-col :span="8">
          <el-input v-model="searchKeyword" placeholder="搜索电影名称" @input="handleSearch" clearable>
            <template #prefix>
              <el-icon><search /></el-icon>
            </template>
          </el-input>
        </el-col>
        <el-col :span="8">
          <el-select v-model="selectedType" placeholder="选择电影类型" @change="handleSearch" clearable style="width: 100%">
            <el-option v-for="type in movieTypes" :key="type" :label="type" :value="type" />
          </el-select>
        </el-col>
        <el-col :span="8">
          <el-button type="primary" @click="getRecommendations" style="width: 100%">
            获取推荐电影
          </el-button>
        </el-col>
      </el-row>
    </div>

    <h2 v-if="isRecommendation">为您推荐</h2>
    <h2 v-else>电影列表</h2>

    <div class="movie-grid">
      <div v-for="movie in movies" :key="movie.id" class="movie-card" @click="goToMovieDetail(movie.id)">
        <img :src="getImageUrl(movie.posterUrl)" :alt="movie.title" class="movie-poster">
        <div class="movie-info">
          <h3 class="movie-title">{{ movie.title }}</h3>
          <div class="movie-meta">
            <div>{{ movie.type }} · {{ movie.year }}</div>
            <div>导演：{{ movie.director }}</div>
          </div>
          <div class="rating-section">
            <span>评分：{{ getAverageRating(movie.id) }}</span>
          </div>
        </div>
      </div>
    </div>

    <div v-if="!isRecommendation" class="pagination">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        layout="prev, pager, next, jumper"
        @current-change="handlePageChange"
      />
    </div>

    <div v-if="movies.length === 0" class="empty-state-box">
      <p>暂无电影数据</p>
    </div>
  </div>
</template>

<script>
import { movieApi, recommendApi } from '../api'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'

export default {
  name: 'Home',
  components: { Search },
  data() {
    return {
      movies: [],
      currentPage: 1,
      pageSize: 12,
      total: 0,
      searchKeyword: '',
      selectedType: '',
      movieTypes: ['剧情', '爱情', '科幻', '动作', '喜剧', '动画', '犯罪', '历史'],
      isRecommendation: false,
      movieRatings: {}
    }
  },
  async mounted() {
    await this.getMovieList()
  },
  methods: {
    async getMovieList() {
      try {
        const params = {
          page: this.currentPage,
          size: this.pageSize,
          keyword: this.searchKeyword || undefined,
          type: this.selectedType || undefined
        }
        const res = await movieApi.getList(params)
        this.movies = res.data.records
        this.total = res.data.total
        this.isRecommendation = false
        
        await this.loadMovieRatings()
      } catch (error) {
        console.error('获取电影列表失败:', error)
      }
    },
    
    async getRecommendations() {
      try {
        const res = await recommendApi.getRecommendations()
        this.movies = res.data
        this.isRecommendation = true
        
        await this.loadMovieRatings()
        ElMessage.success('推荐电影加载完成')
      } catch (error) {
        console.error('获取推荐失败:', error)
        ElMessage.error('获取推荐失败，显示热门电影')
        this.getMovieList()
      }
    },
    
    async loadMovieRatings() {
      for (const movie of this.movies) {
        try {
          const res = await movieApi.getAverageRating(movie.id)
          this.movieRatings[movie.id] = res.data.toFixed(1)
        } catch (error) {
          this.movieRatings[movie.id] = '0.0'
        }
      }
    },
    
    getAverageRating(movieId) {
      return this.movieRatings[movieId] || '0.0'
    },
    
    getImageUrl(posterUrl) {
      if (!posterUrl) {
        return '/placeholder-movie.jpg'
      }
      // 如果是以http开头的完整URL，直接返回
      if (posterUrl.startsWith('http')) {
        return posterUrl
      }
      // 否则拼接后端基础URL
      return `http://localhost:8080${posterUrl}`
    },
    
    handleSearch() {
      this.currentPage = 1
      this.getMovieList()
    },
    
    handlePageChange() {
      this.getMovieList()
    },
    
    goToMovieDetail(movieId) {
      this.$router.push(`/movie/${movieId}`)
    }
  }
}
</script>