import { useState } from 'react'
import SearchBar from '../components/search/SearchBar'
import FilterPanel, { type Filters } from '../components/search/FilterPanel'
import RecommendationList from '../components/movie/RecommendationList'
import { useRecommendations } from '../hooks/useRecommendations'

export default function SearchPage() {
  const [filters, setFilters] = useState<Filters>({})
  const { mutate, data, isPending } = useRecommendations()

  const handleSearch = (query: string) => {
    mutate({ query, ...filters, topN: 10 })
  }

  return (
    <div className="min-h-screen bg-gray-50">
      <div className="bg-brand-700 py-12 px-4">
        <h1 className="text-3xl font-bold text-white text-center mb-2">CineMatch</h1>
        <p className="text-brand-100 text-center mb-8">Describe what you want to watch</p>
        <SearchBar onSearch={handleSearch} isLoading={isPending} />
        <div className="mt-4">
          <FilterPanel onChange={setFilters} />
        </div>
      </div>

      <div className="max-w-7xl mx-auto px-4 py-8">
        <RecommendationList
          items={data?.items ?? []}
          isLoading={isPending}
          message={data?.message}
        />
      </div>
    </div>
  )
}
