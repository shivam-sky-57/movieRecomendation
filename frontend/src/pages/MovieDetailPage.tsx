import { useParams, Link } from 'react-router-dom'
import { useMovieDetail } from '../hooks/useMovieDetail'
import { useSimilarMovies } from '../hooks/useSimilarMovies'
import InteractionButtons from '../components/movie/InteractionButtons'
import SimilarMoviesList from '../components/movie/SimilarMoviesList'

const PLACEHOLDER = 'https://via.placeholder.com/300x450?text=No+Poster'

export default function MovieDetailPage() {
  const { id } = useParams<{ id: string }>()
  const movieId = Number(id)
  const { data: movie, isLoading, error } = useMovieDetail(movieId)
  const { data: similar, isLoading: simLoading } = useSimilarMovies(movieId)

  if (isLoading) return <div className="p-8 text-center animate-pulse text-gray-500">Loading…</div>
  if (error || !movie) return <div className="p-8 text-center text-red-500">Movie not found.</div>

  return (
    <div className="max-w-5xl mx-auto px-4 py-8">
      <Link to="/search" className="text-brand-600 hover:underline text-sm mb-4 inline-block">← Back to search</Link>

      <div className="flex flex-col md:flex-row gap-8">
        <img
          src={movie.posterUrl ?? PLACEHOLDER}
          alt={movie.title}
          className="w-56 rounded-xl shadow-lg self-start"
        />

        <div className="flex flex-col gap-4 flex-1">
          <h1 className="text-3xl font-bold text-gray-900">{movie.title}</h1>

          <div className="flex flex-wrap gap-3 text-sm text-gray-500">
            {movie.releaseYear && <span>{movie.releaseYear}</span>}
            {movie.runtime && <span>· {movie.runtime} min</span>}
            {movie.language && <span>· {movie.language.toUpperCase()}</span>}
            {movie.voteAverage != null && (
              <span className="bg-brand-100 text-brand-700 font-bold px-2 py-0.5 rounded-full">
                ⭐ {movie.voteAverage}
              </span>
            )}
          </div>

          <div className="flex flex-wrap gap-2">
            {movie.genres.map((g) => (
              <span key={g} className="bg-gray-100 text-gray-700 text-sm px-3 py-1 rounded-full">{g}</span>
            ))}
          </div>

          {movie.overview && (
            <p className="text-gray-700 leading-relaxed">{movie.overview}</p>
          )}

          <InteractionButtons movieId={movie.id} />
        </div>
      </div>

      <div className="mt-12">
        <h2 className="text-xl font-semibold text-gray-900 mb-4">More like this</h2>
        <SimilarMoviesList movies={similar?.movies ?? []} isLoading={simLoading} />
      </div>
    </div>
  )
}
