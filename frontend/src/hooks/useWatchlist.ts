import { useQuery } from '@tanstack/react-query'
import { getWatchlist } from '../api/movies'

export function useWatchlist(page = 0) {
  return useQuery({
    queryKey: ['watchlist', page],
    queryFn: () => getWatchlist(page),
  })
}
