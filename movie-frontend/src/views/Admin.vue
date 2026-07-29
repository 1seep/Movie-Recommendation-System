<template>
  <div class="admin-container">
    <div class="admin-header">
      <h2>电影管理</h2>
      <el-button type="primary" @click="showAddDialog">
        <el-icon><Plus /></el-icon>
        添加电影
      </el-button>
    </div>

    <div class="search-section">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="搜索电影名称" clearable />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="searchForm.type" placeholder="选择类型" clearable>
            <el-option label="剧情" value="剧情" />
            <el-option label="科幻" value="科幻" />
            <el-option label="爱情" value="爱情" />
            <el-option label="动作" value="动作" />
            <el-option label="动画" value="动画" />
            <el-option label="犯罪" value="犯罪" />
            <el-option label="喜剧" value="喜剧" />
            <el-option label="历史" value="历史" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-table :data="movieList" v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="title" label="电影名称" min-width="150" />
      <el-table-column prop="type" label="类型" width="100" />
      <el-table-column prop="director" label="导演" width="120" />
      <el-table-column prop="year" label="年份" width="80" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="showEditDialog(row)">编辑</el-button>
          <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑电影' : '添加电影'" width="600px">
      <el-form :model="movieForm" :rules="movieRules" ref="movieFormRef" label-width="80px">
        <el-form-item label="电影名称" prop="title">
          <el-input v-model="movieForm.title" placeholder="请输入电影名称" />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-select v-model="movieForm.type" placeholder="选择类型" style="width: 100%">
            <el-option label="剧情" value="剧情" />
            <el-option label="科幻" value="科幻" />
            <el-option label="爱情" value="爱情" />
            <el-option label="动作" value="动作" />
            <el-option label="动画" value="动画" />
            <el-option label="犯罪" value="犯罪" />
            <el-option label="喜剧" value="喜剧" />
            <el-option label="历史" value="历史" />
          </el-select>
        </el-form-item>
        <el-form-item label="导演" prop="director">
          <el-input v-model="movieForm.director" placeholder="请输入导演" />
        </el-form-item>
        <el-form-item label="年份" prop="year">
          <el-input-number v-model="movieForm.year" :min="1900" :max="2030" style="width: 100%" />
        </el-form-item>
        <el-form-item label="海报URL" prop="posterUrl">
          <el-input v-model="movieForm.posterUrl" placeholder="请输入海报URL" />
        </el-form-item>
        <el-form-item label="简介" prop="description">
          <el-input v-model="movieForm.description" type="textarea" :rows="4" placeholder="请输入电影简介" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { movieApi } from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

export default {
  name: 'Admin',
  components: { Plus },
  data() {
    return {
      movieList: [],
      loading: false,
      currentPage: 1,
      pageSize: 10,
      total: 0,
      searchForm: {
        keyword: '',
        type: ''
      },
      dialogVisible: false,
      isEdit: false,
      movieForm: {
        id: null,
        title: '',
        type: '',
        director: '',
        year: new Date().getFullYear(),
        posterUrl: '',
        description: ''
      },
      movieRules: {
        title: [{ required: true, message: '请输入电影名称', trigger: 'blur' }],
        type: [{ required: true, message: '请选择类型', trigger: 'change' }],
        director: [{ required: true, message: '请输入导演', trigger: 'blur' }],
        year: [{ required: true, message: '请输入年份', trigger: 'blur' }]
      }
    }
  },
  mounted() {
    this.loadMovies()
  },
  methods: {
    async loadMovies() {
      this.loading = true
      try {
        const res = await movieApi.getList({
          page: this.currentPage,
          size: this.pageSize,
          keyword: this.searchForm.keyword,
          type: this.searchForm.type
        })
        this.movieList = res.data.records
        this.total = res.data.total
      } catch (error) {
        console.error('加载电影列表失败:', error)
      } finally {
        this.loading = false
      }
    },
    handleSearch() {
      this.currentPage = 1
      this.loadMovies()
    },
    resetSearch() {
      this.searchForm = { keyword: '', type: '' }
      this.currentPage = 1
      this.loadMovies()
    },
    handleSizeChange(size) {
      this.pageSize = size
      this.currentPage = 1
      this.loadMovies()
    },
    handlePageChange(page) {
      this.currentPage = page
      this.loadMovies()
    },
    showAddDialog() {
      this.isEdit = false
      this.movieForm = {
        id: null,
        title: '',
        type: '',
        director: '',
        year: new Date().getFullYear(),
        posterUrl: '',
        description: ''
      }
      this.dialogVisible = true
    },
    showEditDialog(row) {
      this.isEdit = true
      this.movieForm = { ...row }
      this.dialogVisible = true
    },
    async handleSubmit() {
      try {
        await this.$refs.movieFormRef.validate()
        if (this.isEdit) {
          await movieApi.update(this.movieForm)
          ElMessage.success('更新成功')
        } else {
          await movieApi.add(this.movieForm)
          ElMessage.success('添加成功')
        }
        this.dialogVisible = false
        this.loadMovies()
      } catch (error) {
        console.error('提交失败:', error)
      }
    },
    async handleDelete(row) {
      try {
        await ElMessageBox.confirm(`确定要删除电影《${row.title}》吗？`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await movieApi.delete(row.id)
        ElMessage.success('删除成功')
        this.loadMovies()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除失败:', error)
        }
      }
    }
  }
}
</script>

<style scoped>
.admin-container {
  padding: 20px;
}

.admin-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.admin-header h2 {
  margin: 0;
}

.search-section {
  margin-bottom: 24px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}
</style>
