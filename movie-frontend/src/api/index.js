import request from '../utils/request'

export const userApi = {
  login: (data) => request.post('/api/user/login', data),
  register: (data) => request.post('/api/user/register', data),
  logout: () => request.get('/api/user/logout'),
  getCurrent: () => request.get('/api/user/current')
}

export const movieApi = {
  getList: (params) => request.get('/api/movie/list', { params }),
  getById: (id) => request.get(`/api/movie/${id}`),
  add: (data) => request.post('/api/movie', data),
  update: (data) => request.put('/api/movie', data),
  delete: (id) => request.delete(`/api/movie/${id}`),
  getAverageRating: (id) => request.get(`/api/movie/${id}/rating`),
  getSimilarMovies: (id, params) => request.get(`/api/movie/${id}/similar`, { params })
}

export const favoriteApi = {
  add: (movieId) => request.post(`/api/favorite/${movieId}`),
  remove: (movieId) => request.delete(`/api/favorite/${movieId}`),
  check: (movieId) => request.get(`/api/favorite/check/${movieId}`),
  getList: (params) => request.get('/api/favorite/list', { params })
}

export const ratingApi = {
  rate: (data) => request.post('/api/rating', data),
  getUserRating: (movieId) => request.get(`/api/rating/user/${movieId}`),
  getMovieComments: (movieId) => request.get(`/api/rating/movie/${movieId}/comments`),
  toggleCommentLike: (ratingId) => request.post(`/api/rating/${ratingId}/like/toggle`),
  getHistory: () => request.get('/api/rating/history'),
  updateRating: (id, data) => request.put(`/api/rating/${id}`, data),
  deleteRating: (id) => request.delete(`/api/rating/${id}`),
  getAll: (params) => request.get('/api/rating/all', { params }),
  adminDeleteRating: (id) => request.delete(`/api/rating/admin/${id}`)
}

export const recommendApi = {
  getRecommendations: () => request.get('/api/recommend'),
  /** LLM 推理较慢，单独放宽超时（毫秒） */
  aiRecommend: (data) =>
    request.post('/api/ai/recommend', data, { timeout: 120000 })
}

export const statisticsApi = {
  getOverview: () => request.get('/api/statistics/overview'),
  getTypeDistribution: () => request.get('/api/statistics/type-distribution'),
  getScoreDistribution: () => request.get('/api/statistics/score-distribution'),
  getTopMovies: () => request.get('/api/statistics/top-movies'),
  getYearDistribution: () => request.get('/api/statistics/year-distribution')
}