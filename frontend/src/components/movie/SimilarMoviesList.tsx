import type { Movie } from '../../types'
import MovieCard from './MovieCard'

interface SimilarMoviesListProps {
  movies: Movie[]
  isLoading?: boolean
}

export default function SimilarMoviesList({ movies, isLoading }: SimilarMoviesListProps) {
  if (isLoading) {
    return (
      <div className="flex gap-4 overflow-x-auto pb-4">
        {Array.from({ length: 5 }).map((_, i) => (
          <div key={i} className="shrink-0 w-48 h-72 bg-gray-100 rounded-xl animate-pulse" />
        ))}
      </div>
    )
  }

  if (movies.length === 0) return <p className="text-gray-500 text-sm">No similar movies found.</p>

  return (
    <div className="flex gap-4 overflow-x-auto pb-4">
      {movies.map((movie) => (
        <div key={movie.id} className="shrink-0 w-48">
          <MovieCard movie={movie} />
        </div>
      ))}
    </div>
  )
}
