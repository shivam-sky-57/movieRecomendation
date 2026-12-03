export interface Movie {
  id: number
  tmdbId: number
  title: string
  overview: string | null
  genres: string[]
  releaseYear: number | null
  runtime: number | null
  language: string | null
  voteAverage: number | null
  posterUrl: string | null
}

export interface RecommendationItem {
  movie: Movie
  score: number
  explanation: string | null
}

export interface RecommendationResponse {
  items: RecommendationItem[]
  message: string | null
}

export interface RecommendationRequest {
  query: string
  genre?: string
  language?: string
  yearFrom?: number
  yearTo?: number
  maxRuntime?: number
  minRating?: number
  topN?: number
}

export interface PagedMovieResponse {
  content: Movie[]
  currentPage: number
  totalPages: number
  totalElements: number
}

export interface AuthResponse {
  accessToken: string
  refreshToken: string
  tokenType: string
  expiresIn: number
}

export interface UserProfile {
  id: string
  email: string
  name: string
  role: string
  createdAt: string
}

export interface InteractionRequest {
  action: 'WATCHED' | 'LIKED' | 'DISLIKED' | 'SKIPPED' | 'ADDED_TO_WATCHLIST'
  rating?: number
}

export interface SimilarMoviesResponse {
  movies: Movie[]
}

export interface ErrorResponse {
  timestamp: string
  status: number
  error: string
  message: string
  fieldErrors?: Record<string, string>
}
