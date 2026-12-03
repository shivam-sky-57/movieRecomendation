import { useState } from 'react'
import { useHistory } from '../hooks/useHistory'
import MovieCard from '../components/movie/MovieCard'
import Pagination from '../components/ui/Pagination'

export default function HistoryPage() {
  const [page, setPage] = useState(0)
  const { data, isLoading } = useHistory(page)

  return (
    <div className="max-w-7xl mx-auto px-4 py-8">
      <h1 className="text-2xl font-bold text-gray-900 mb-6">Watch History</h1>

      {isLoading && (
        <div className="grid grid-cols-2 md:grid-cols-4 gap-6">
          {Array.from({ length: 8 }).map((_, i) => (
            <div key={i} className="h-80 bg-gray-100 rounded-xl animate-pulse" />
          ))}
        </div>
      )}

      {data?.content.length === 0 && !isLoading && (
        <p className="text-gray-500 text-center py-16">No watch history yet. Start marking movies as watched!</p>
      )}

      {data && data.content.length > 0 && (
        <>
          <div className="grid grid-cols-2 md:grid-cols-4 gap-6">
            {data.content.map((movie) => (
              <MovieCard key={movie.id} movie={movie} />
            ))}
          </div>
          <Pagination
            currentPage={data.currentPage}
            totalPages={data.totalPages}
            onPageChange={setPage}
          />
        </>
      )}
    </div>
  )
}
