import type { RecommendationItem } from '../../types'
import MovieCard from './MovieCard'

interface RecommendationListProps {
  items: RecommendationItem[]
  isLoading?: boolean
  message?: string | null
}

export default function RecommendationList({ items, isLoading, message }: RecommendationListProps) {
  if (isLoading) {
    return (
      <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-6">
        {Array.from({ length: 8 }).map((_, i) => (
          <div key={i} className="bg-gray-100 rounded-xl h-96 animate-pulse" />
        ))}
      </div>
    )
  }

  if (message && items.length === 0) {
    return (
      <div className="text-center py-16 text-gray-500">
        <p className="text-lg">{message}</p>
      </div>
    )
  }

  if (items.length === 0) return null

  return (
    <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-6">
      {items.map((item) => (
        <MovieCard
          key={item.movie.id}
          movie={item.movie}
          score={item.score}
          explanation={item.explanation}
        />
      ))}
    </div>
  )
}
