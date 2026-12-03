import apiClient from './client'
import type {
  Movie,
  PagedMovieResponse,
  RecommendationRequest,
  RecommendationResponse,
  SimilarMoviesResponse,
  InteractionRequest,
} from '../types'

export const getMovies = (params?: Record<string, unknown>): Promise<PagedMovieResponse> =>
  apiClient.get('/api/movies', { params }).then((r) => r.data)

export const getMovieById = (id: number): Promise<Movie> =>
  apiClient.get(`/api/movies/${id}`).then((r) => r.data)

export const getSimilarMovies = (id: number): Promise<SimilarMoviesResponse> =>
  apiClient.get(`/api/movies/${id}/similar`).then((r) => r.data)

export const getRecommendations = (request: RecommendationRequest): Promise<RecommendationResponse> =>
  apiClient.post('/api/recommendations', request).then((r) => r.data)

export const recordInteraction = (movieId: number, request: InteractionRequest) =>
  apiClient.post(`/api/movies/${movieId}/interactions`, request).then((r) => r.data)

export const getWatchHistory = (page = 0, size = 20): Promise<PagedMovieResponse> =>
  apiClient.get('/api/users/me/history', { params: { page, size } }).then((r) => r.data)

export const getWatchlist = (page = 0, size = 20): Promise<PagedMovieResponse> =>
  apiClient.get('/api/users/me/watchlist', { params: { page, size } }).then((r) => r.data)
