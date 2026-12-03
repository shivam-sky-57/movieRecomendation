import apiClient from './client'
import type { AuthResponse } from '../types'

export const register = (email: string, password: string, name: string): Promise<AuthResponse> =>
  apiClient.post('/api/auth/register', { email, password, name }).then((r) => r.data)

export const login = (email: string, password: string): Promise<AuthResponse> =>
  apiClient.post('/api/auth/login', { email, password }).then((r) => r.data)
