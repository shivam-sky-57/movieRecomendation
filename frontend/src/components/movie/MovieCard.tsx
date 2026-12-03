import { useState } from 'react'
import { Link } from 'react-router-dom'
import type { Movie } from '../../types'

interface MovieCardProps {
  movie: Movie
  score?: number
  explanation?: string | null
}

const PLACEHOLDER = 'https://via.placeholder.com/300x450?text=No+Poster'

export default function MovieCard({ movie, score, explanation }: MovieCardProps) {
  const [showExplanation, setShowExplanation] = useState(false)
  const [imgError, setImgError] = useState(false)

  return (
    <div className="bg-white rounded-xl shadow-md overflow-hidden hover:shadow-lg transition-shadow">
      <Link to={`/movies/${movie.id}`}>
        <img
          src={imgError || !movie.posterUrl ? PLACEHOLDER : movie.posterUrl}
          alt={movie.title}
          className="w-full h-64 object-cover"
          onError={() => setImgError(true)}
        />
      </Link>

      <div className="p-4 flex flex-col gap-2">
        <div className="flex items-start justify-between gap-2">
          <Link to={`/movies/${movie.id}`} className="font-semibold text-gray-900 hover:text-brand-600 line-clamp-2">
            {movie.title}
          </Link>
          {movie.voteAverage != null && (
            <span className="shrink-0 bg-brand-100 text-brand-700 text-xs font-bold px-2 py-1 rounded-full">
              ⭐ {movie.voteAverage}
            </span>
          )}
        </div>

        <div className="flex flex-wrap gap-1 text-xs text-gray-500">
          {movie.releaseYear && <span>{movie.releaseYear}</span>}
          {movie.runtime && <span>· {movie.runtime}m</span>}
          {movie.language && <span>· {movie.language.toUpperCase()}</span>}
        </div>

        <div className="flex flex-wrap gap-1">
          {movie.genres.slice(0, 3).map((g) => (
            <span key={g} className="bg-gray-100 text-gray-600 text-xs px-2 py-0.5 rounded-full">
              {g}
            </span>
          ))}
        </div>

        {score != null && (
          <div className="text-xs text-gray-400">
            Match: {(score * 100).toFixed(0)}%
          </div>
        )}

        {explanation && (
          <div>
            <button
              onClick={() => setShowExplanation((v) => !v)}
              className="text-xs text-brand-600 hover:underline"
            >
              {showExplanation ? 'Hide' : 'Why this? ▾'}
            </button>
            {showExplanation && (
              <p className="mt-1 text-xs text-gray-600 bg-brand-50 rounded p-2">
                {explanation}
              </p>
            )}
          </div>
        )}
      </div>
    </div>
  )
}
