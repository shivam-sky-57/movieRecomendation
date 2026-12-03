import { useMutation } from '@tanstack/react-query'
import { recordInteraction } from '../api/movies'
import type { InteractionRequest } from '../types'

export function useInteraction(movieId: number) {
  return useMutation({
    mutationFn: (request: InteractionRequest) => recordInteraction(movieId, request),
  })
}
