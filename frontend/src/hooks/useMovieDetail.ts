import { useQuery } from '@tanstack/react-query'
import { getMovieById } from '../api/movies'

export function useMovieDetail(id: number) {
  return useQuery({
    queryKey: ['movie', id],
    queryFn: () => getMovieById(id),
    enabled: !!id,
  })
}
