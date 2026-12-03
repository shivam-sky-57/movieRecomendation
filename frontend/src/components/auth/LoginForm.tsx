import { useState } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import InputField from '../ui/InputField'
import Button from '../ui/Button'
import ErrorMessage from '../ui/ErrorMessage'
import type { AxiosError } from 'axios'
import type { ErrorResponse } from '../../types'

export default function LoginForm() {
  const { login } = useAuth()
  const navigate = useNavigate()

  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    setError(null)
    setLoading(true)
    try {
      await login(email, password)
      navigate('/search')
    } catch (err) {
      const axiosErr = err as AxiosError<ErrorResponse>
      setError(axiosErr.response?.data?.message ?? 'Login failed. Please try again.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <form onSubmit={handleSubmit} className="flex flex-col gap-4 w-full max-w-sm">
      <h1 className="text-2xl font-bold text-gray-900">Sign in to CineMatch</h1>
      <ErrorMessage message={error} />
      <InputField label="Email" type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
      <InputField label="Password" type="password" value={password} onChange={(e) => setPassword(e.target.value)} required />
      <Button type="submit" isLoading={loading}>Sign in</Button>
      <p className="text-sm text-center text-gray-500">
        Don't have an account?{' '}
        <Link to="/register" className="text-brand-600 hover:underline">Register</Link>
      </p>
    </form>
  )
}
