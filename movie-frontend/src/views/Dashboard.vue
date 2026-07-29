<template>
  <div class="dashboard-container">
    <div class="page-header">
      <h2>📊 数据可视化面板</h2>
      <p class="subtitle">电影推荐系统数据统计与分析</p>
    </div>

    <div class="overview-cards">
      <div class="overview-card">
        <div class="card-icon movie-icon">🎬</div>
        <div class="card-content">
          <div class="card-value">{{ overview.totalMovies }}</div>
          <div class="card-label">电影总数</div>
        </div>
      </div>
      <div class="overview-card">
        <div class="card-icon user-icon">👤</div>
        <div class="card-content">
          <div class="card-value">{{ overview.totalUsers }}</div>
          <div class="card-label">用户总数</div>
        </div>
      </div>
      <div class="overview-card">
        <div class="card-icon rating-icon">⭐</div>
        <div class="card-content">
          <div class="card-value">{{ overview.totalRatings }}</div>
          <div class="card-label">评价总数</div>
        </div>
      </div>
      <div class="overview-card">
        <div class="card-icon avg-icon">📈</div>
        <div class="card-content">
          <div class="card-value">{{ overview.averageScore }}</div>
          <div class="card-label">平均评分</div>
        </div>
      </div>
      <div class="overview-card">
        <div class="card-icon comment-icon">💬</div>
        <div class="card-content">
          <div class="card-value">{{ overview.commentCount }}</div>
          <div class="card-label">评论总数</div>
        </div>
      </div>
    </div>

    <div class="charts-grid">
      <div class="chart-card chart-wide">
        <h3 class="chart-title">电影类型分布</h3>
        <div ref="typeChart" class="chart-box"></div>
      </div>
      <div class="chart-card">
        <h3 class="chart-title">评分分布</h3>
        <div ref="scoreChart" class="chart-box"></div>
      </div>
      <div class="chart-card chart-wide">
        <h3 class="chart-title">高分电影 TOP10</h3>
        <div ref="topChart" class="chart-box"></div>
      </div>
      <div class="chart-card">
        <h3 class="chart-title">电影年份分布</h3>
        <div ref="yearChart" class="chart-box"></div>
      </div>
    </div>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import { statisticsApi } from '../api'

export default {
  name: 'Dashboard',
  data() {
    return {
      overview: {
        totalMovies: 0,
        totalUsers: 0,
        totalRatings: 0,
        averageScore: '0.0',
        commentCount: 0
      }
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    async loadData() {
      try {
        const [overviewRes, typeRes, scoreRes, topRes, yearRes] = await Promise.all([
          statisticsApi.getOverview(),
          statisticsApi.getTypeDistribution(),
          statisticsApi.getScoreDistribution(),
          statisticsApi.getTopMovies(),
          statisticsApi.getYearDistribution()
        ])

        this.overview = overviewRes.data

        this.$nextTick(() => {
          this.initTypeChart(typeRes.data)
          this.initScoreChart(scoreRes.data)
          this.initTopChart(topRes.data)
          this.initYearChart(yearRes.data)
        })
      } catch (error) {
        console.error('加载统计数据失败:', error)
      }
    },

    initTypeChart(data) {
      const chart = echarts.init(this.$refs.typeChart)
      chart.setOption({
        textStyle: { color: '#475569' },
        tooltip: { trigger: 'item', formatter: '{b}: {c} 部 ({d}%)' },
        series: [{
          type: 'pie',
          radius: ['40%', '70%'],
          center: ['50%', '50%'],
          avoidLabelOverlap: false,
          itemStyle: {
            borderRadius: 6,
            borderColor: '#fff',
            borderWidth: 2
          },
          label: { show: true, formatter: '{b}\n{d}%' },
          emphasis: {
            label: { show: true, fontSize: 16, fontWeight: 'bold' }
          },
          data: data
        }],
        color: ['#2563eb', '#0891b2', '#6366f1', '#0d9488', '#4f46e5', '#0284c7', '#7c3aed', '#059669', '#ea580c', '#db2777']
      })
      window.addEventListener('resize', () => chart.resize())
    },

    initScoreChart(data) {
      const chart = echarts.init(this.$refs.scoreChart)
      chart.setOption({
        textStyle: { color: '#475569' },
        tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
        grid: { left: '3%', right: '8%', bottom: '3%', containLabel: true },
        xAxis: {
          type: 'category',
          data: data.map(d => d.score),
          axisLabel: { fontSize: 12, color: '#64748b' },
          axisLine: { lineStyle: { color: '#e2e8f0' } }
        },
        yAxis: {
          type: 'value',
          name: '评价数',
          nameTextStyle: { color: '#64748b', fontSize: 12 },
          axisLabel: { color: '#64748b' },
          splitLine: { lineStyle: { color: '#f1f5f9' } }
        },
        series: [{
          type: 'bar',
          data: data.map(d => d.count),
          itemStyle: {
            borderRadius: [6, 6, 0, 0],
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#2563eb' },
              { offset: 1, color: '#6366f1' }
            ])
          },
          barWidth: '50%',
          label: { show: true, position: 'top', fontSize: 12 }
        }]
      })
      window.addEventListener('resize', () => chart.resize())
    },

    initTopChart(data) {
      const chart = echarts.init(this.$refs.topChart)
      const names = data.map(d => d.name).reverse()
      const scores = data.map(d => d.score).reverse()

      chart.setOption({
        textStyle: { color: '#475569' },
        tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
        grid: { left: '3%', right: '8%', bottom: '3%', containLabel: true },
        xAxis: {
          type: 'value',
          name: '评分',
          max: 5,
          nameTextStyle: { color: '#64748b', fontSize: 12 },
          axisLabel: { color: '#64748b' },
          splitLine: { lineStyle: { color: '#f1f5f9' } }
        },
        yAxis: {
          type: 'category',
          data: names,
          axisLabel: { fontSize: 11, width: 80, overflow: 'truncate', color: '#64748b' },
          axisLine: { lineStyle: { color: '#e2e8f0' } }
        },
        series: [{
          type: 'bar',
          data: scores,
          itemStyle: {
            borderRadius: [0, 6, 6, 0],
            color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
              { offset: 0, color: '#0891b2' },
              { offset: 1, color: '#2563eb' }
            ])
          },
          label: { show: true, position: 'right', fontSize: 12, formatter: '{c} 分' }
        }]
      })
      window.addEventListener('resize', () => chart.resize())
    },

    initYearChart(data) {
      const chart = echarts.init(this.$refs.yearChart)
      chart.setOption({
        textStyle: { color: '#475569' },
        tooltip: { trigger: 'axis' },
        grid: { left: '3%', right: '5%', bottom: '3%', containLabel: true },
        xAxis: {
          type: 'category',
          data: data.map(d => d.year),
          axisLabel: { rotate: 45, fontSize: 10, color: '#64748b' },
          axisLine: { lineStyle: { color: '#e2e8f0' } }
        },
        yAxis: {
          type: 'value',
          name: '电影数',
          nameTextStyle: { color: '#64748b', fontSize: 12 },
          axisLabel: { color: '#64748b' },
          splitLine: { lineStyle: { color: '#f1f5f9' } }
        },
        series: [{
          type: 'line',
          data: data.map(d => d.count),
          smooth: true,
          lineStyle: { color: '#2563eb', width: 2 },
          itemStyle: { color: '#2563eb' },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(37, 99, 235, 0.22)' },
              { offset: 1, color: 'rgba(37, 99, 235, 0.02)' }
            ])
          }
        }]
      })
      window.addEventListener('resize', () => chart.resize())
    }
  }
}
</script>

<style scoped>
.dashboard-container {
  max-width: 1300px;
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

.overview-cards {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.overview-card {
  background: var(--surface);
  border-radius: var(--radius-lg);
  padding: 18px;
  display: flex;
  align-items: center;
  gap: 14px;
  box-shadow: var(--shadow-card);
  border: 1px solid var(--edge);
  transition: transform 0.22s ease, box-shadow 0.22s ease, border-color 0.22s ease;
}

.overview-card:hover {
  transform: translateY(-3px);
  box-shadow: var(--shadow-card-hover);
  border-color: rgba(37, 99, 235, 0.12);
}

.card-icon {
  width: 50px;
  height: 50px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  flex-shrink: 0;
}

.movie-icon { background: linear-gradient(135deg, rgba(37, 99, 235, 0.12), rgba(37, 99, 235, 0.2)); }
.user-icon { background: linear-gradient(135deg, rgba(8, 145, 178, 0.12), rgba(8, 145, 178, 0.22)); }
.rating-icon { background: linear-gradient(135deg, rgba(245, 158, 11, 0.15), rgba(245, 158, 11, 0.28)); }
.avg-icon { background: linear-gradient(135deg, rgba(16, 185, 129, 0.12), rgba(16, 185, 129, 0.22)); }
.comment-icon { background: linear-gradient(135deg, rgba(236, 72, 153, 0.12), rgba(236, 72, 153, 0.22)); }

.card-content {
  flex: 1;
}

.card-value {
  font-size: 26px;
  font-weight: 700;
  color: var(--ink);
  line-height: 1.2;
}

.card-label {
  font-size: 13px;
  color: var(--ink-soft);
  margin-top: 4px;
}

.charts-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.chart-card {
  background: var(--surface);
  border-radius: var(--radius-lg);
  padding: 18px 20px;
  box-shadow: var(--shadow-card);
  border: 1px solid var(--edge);
}

.chart-title {
  margin: 0 0 14px 0;
  font-size: 15px;
  font-weight: 650;
  color: var(--ink);
  padding-bottom: 10px;
  border-bottom: 1px solid var(--edge);
}

.chart-box {
  width: 100%;
  height: 350px;
}

.chart-wide {
  grid-column: span 2;
}

@media (max-width: 900px) {
  .overview-cards {
    grid-template-columns: repeat(3, 1fr);
  }
  .charts-grid {
    grid-template-columns: 1fr;
  }
  .chart-wide {
    grid-column: span 1;
  }
}

@media (max-width: 600px) {
  .overview-cards {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
