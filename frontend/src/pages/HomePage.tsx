import { Link } from 'react-router-dom'
import Button from '../components/ui/Button'

export default function HomePage() {
  return (
    <div className="min-h-screen bg-gradient-to-br from-brand-900 to-brand-700 flex flex-col items-center justify-center text-center px-4">
      <h1 className="text-5xl font-bold text-white mb-4">🎬 CineMatch</h1>
      <p className="text-brand-100 text-xl mb-8 max-w-lg">
        Describe what you want to watch in natural language. We'll find the perfect movies for you.
      </p>
      <div className="flex gap-4">
        <Link to="/search">
          <Button variant="primary">Find Movies</Button>
        </Link>
        <Link to="/register">
          <Button variant="secondary">Create Account</Button>
        </Link>
      </div>
    </div>
  )
}
