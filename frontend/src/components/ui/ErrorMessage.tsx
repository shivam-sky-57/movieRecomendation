interface ErrorMessageProps {
  message: string | null | undefined
}

export default function ErrorMessage({ message }: ErrorMessageProps) {
  if (!message) return null
  return (
    <div className="rounded-lg bg-red-50 border border-red-200 p-3 text-sm text-red-700">
      {message}
    </div>
  )
}
