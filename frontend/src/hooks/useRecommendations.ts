import { useMutation } from '@tanstack/react-query'
import { getRecommendations } from '../api/movies'
import type { RecommendationRequest, RecommendationResponse } from '../types'

export function useRecommendations() {
  return useMutation<RecommendationResponse, Error, RecommendationRequest>({
    mutationFn: getRecommendations,
  })
}
