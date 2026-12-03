import { useQuery } from '@tanstack/react-query'
import { getWatchHistory } from '../api/movies'

export function useHistory(page = 0) {
  return useQuery({
    queryKey: ['history', page],
    queryFn: () => getWatchHistory(page),
  })
}
