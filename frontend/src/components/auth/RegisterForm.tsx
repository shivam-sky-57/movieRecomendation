import { useState } from 'react'
import { useNavigate, Link } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import InputField from '../ui/InputField'
import Button from '../ui/Button'
import ErrorMessage from '../ui/ErrorMessage'
import type { AxiosError } from 'axios'
import type { ErrorResponse } from '../../types'

export default function RegisterForm() {
  const { register } = useAuth()
  const navigate = useNavigate()

  const [name, setName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({})
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    setError(null)
    setFieldErrors({})
    setLoading(true)
    try {
      await register(email, password, name)
      navigate('/search')
    } catch (err) {
      const axiosErr = err as AxiosError<ErrorResponse>
      if (axiosErr.response?.status === 400 && axiosErr.response.data.fieldErrors) {
        setFieldErrors(axiosErr.response.data.fieldErrors)
      } else {
        setError(axiosErr.response?.data?.message ?? 'Registration failed. Please try again.')
      }
    } finally {
      setLoading(false)
    }
  }

  return (
    <form onSubmit={handleSubmit} className="flex flex-col gap-4 w-full max-w-sm">
      <h1 className="text-2xl font-bold text-gray-900">Create your account</h1>
      <ErrorMessage message={error} />
      <InputField label="Name" type="text" value={name} onChange={(e) => setName(e.target.value)} error={fieldErrors.name} required />
      <InputField label="Email" type="email" value={email} onChange={(e) => setEmail(e.target.value)} error={fieldErrors.email} required />
      <InputField
        label="Password"
        type="password"
        value={password}
        onChange={(e) => setPassword(e.target.value)}
        error={fieldErrors.password}
        required
      />
      <p className="text-xs text-gray-500">At least 8 characters, one digit, one uppercase letter.</p>
      <Button type="submit" isLoading={loading}>Create account</Button>
      <p className="text-sm text-center text-gray-500">
        Already have an account?{' '}
        <Link to="/login" className="text-brand-600 hover:underline">Sign in</Link>
      </p>
    </form>
  )
}
