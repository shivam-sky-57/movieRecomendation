import { useNavigate } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import { useInteraction } from '../../hooks/useInteraction'
import Button from '../ui/Button'

interface InteractionButtonsProps {
  movieId: number
}

export default function InteractionButtons({ movieId }: InteractionButtonsProps) {
  const { isAuthenticated } = useAuth()
  const navigate = useNavigate()
  const { mutate, isPending } = useInteraction(movieId)

  const handleAction = (action: 'WATCHED' | 'LIKED' | 'DISLIKED' | 'ADDED_TO_WATCHLIST') => {
    if (!isAuthenticated) {
      navigate('/login')
      return
    }
    mutate({ action })
  }

  return (
    <div className="flex flex-wrap gap-2">
      <Button variant="secondary" onClick={() => handleAction('WATCHED')} isLoading={isPending}>
        ✓ Watched
      </Button>
      <Button variant="secondary" onClick={() => handleAction('LIKED')} isLoading={isPending}>
        👍 Like
      </Button>
      <Button variant="secondary" onClick={() => handleAction('DISLIKED')} isLoading={isPending}>
        👎 Dislike
      </Button>
      <Button variant="primary" onClick={() => handleAction('ADDED_TO_WATCHLIST')} isLoading={isPending}>
        + Watchlist
      </Button>
    </div>
  )
}
