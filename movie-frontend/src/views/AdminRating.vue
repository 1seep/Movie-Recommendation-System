<template>
  <div class="admin-rating-container">
    <div class="page-header">
      <h2>📊 评价管理</h2>
      <p class="subtitle">管理所有用户的评分和评论</p>
    </div>

    <div v-if="loading" class="loading-wrapper">
      <el-icon class="loading-icon" :size="40"><Loading /></el-icon>
      <p>加载中...</p>
    </div>

    <div v-else class="rating-table-wrapper">
      <el-table :data="ratingList" style="width: 100%" stripe>
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="movieTitle" label="电影名称" min-width="150" />
        <el-table-column prop="movieType" label="类型" width="100" />
        <el-table-column label="评分" width="120">
          <template #default="scope">
            <el-rate v-model="scope.row.score" disabled :max="5" />
          </template>
        </el-table-column>
        <el-table-column prop="comment" label="评论" min-width="200">
          <template #default="scope">
            <span class="comment-text">{{ scope.row.comment || '无评论' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="评价时间" width="180">
          <template #default="scope">
            {{ formatTime(scope.row.ratingTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="scope">
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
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
import { ratingApi } from '../api'
import { Loading } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'AdminRating',
  components: { Loading },
  data() {
    return {
      ratingList: [],
      loading: false,
      currentPage: 1,
      pageSize: 10,
      total: 0
    }
  },
  mounted() {
    this.loadRatings()
  },
  methods: {
    async loadRatings() {
      this.loading = true
      try {
        const res = await ratingApi.getAll({
          page: this.currentPage,
          size: this.pageSize
        })
        this.ratingList = res.data.records
        this.total = res.data.total
      } catch (error) {
        console.error('获取评价列表失败:', error)
        ElMessage.error('获取评价列表失败')
      } finally {
        this.loading = false
      }
    },
    async handleDelete(row) {
      try {
        await ElMessageBox.confirm(`确定要删除 ${row.nickname} 对《${row.movieTitle}》的评价吗？`, '确认删除', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await ratingApi.adminDeleteRating(row.ratingId)
        ElMessage.success('评价已删除')
        this.loadRatings()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除评价失败:', error)
          ElMessage.error('删除评价失败')
        }
      }
    },
    handlePageChange(page) {
      this.currentPage = page
      this.loadRatings()
    },
    handleSizeChange(size) {
      this.pageSize = size
      this.currentPage = 1
      this.loadRatings()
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
    }
  }
}
</script>

<style scoped>
.admin-rating-container {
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

.loading-wrapper {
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

.rating-table-wrapper {
  background: var(--surface);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-card);
  padding: 18px;
  border: 1px solid var(--edge);
}

.comment-text {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  color: var(--ink-muted);
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>
