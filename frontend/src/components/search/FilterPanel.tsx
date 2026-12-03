import { useState } from 'react'

export interface Filters {
  genre?: string
  language?: string
  yearFrom?: number
  yearTo?: number
  maxRuntime?: number
  minRating?: number
}

interface FilterPanelProps {
  onChange: (filters: Filters) => void
}

const GENRES = ['Action', 'Adventure', 'Animation', 'Comedy', 'Crime', 'Documentary',
  'Drama', 'Fantasy', 'Horror', 'Mystery', 'Romance', 'Science Fiction', 'Thriller', 'Western']

const LANGUAGES = [
  { code: '', label: 'Any' },
  { code: 'en', label: 'English' },
  { code: 'fr', label: 'French' },
  { code: 'de', label: 'German' },
  { code: 'es', label: 'Spanish' },
  { code: 'it', label: 'Italian' },
  { code: 'ja', label: 'Japanese' },
  { code: 'ko', label: 'Korean' },
]

export default function FilterPanel({ onChange }: FilterPanelProps) {
  const [open, setOpen] = useState(false)
  const [filters, setFilters] = useState<Filters>({})

  const update = (patch: Partial<Filters>) => {
    const updated = { ...filters, ...patch }
    setFilters(updated)
    onChange(updated)
  }

  return (
    <div className="w-full max-w-3xl mx-auto">
      <button
        onClick={() => setOpen((v) => !v)}
        className="text-sm text-brand-600 hover:underline"
      >
        {open ? '▲ Hide filters' : '▼ Filters'}
      </button>

      {open && (
        <div className="mt-3 grid grid-cols-2 md:grid-cols-3 gap-4 p-4 border border-gray-200 rounded-xl bg-gray-50">
          <div>
            <label className="block text-xs font-medium text-gray-600 mb-1">Genre</label>
            <select
              className="w-full border rounded-lg px-2 py-1.5 text-sm"
              value={filters.genre ?? ''}
              onChange={(e) => update({ genre: e.target.value || undefined })}
            >
              <option value="">Any</option>
              {GENRES.map((g) => <option key={g} value={g}>{g}</option>)}
            </select>
          </div>

          <div>
            <label className="block text-xs font-medium text-gray-600 mb-1">Language</label>
            <select
              className="w-full border rounded-lg px-2 py-1.5 text-sm"
              value={filters.language ?? ''}
              onChange={(e) => update({ language: e.target.value || undefined })}
            >
              {LANGUAGES.map((l) => <option key={l.code} value={l.code}>{l.label}</option>)}
            </select>
          </div>

          <div>
            <label className="block text-xs font-medium text-gray-600 mb-1">Year from</label>
            <input
              type="number"
              className="w-full border rounded-lg px-2 py-1.5 text-sm"
              placeholder="e.g. 2000"
              value={filters.yearFrom ?? ''}
              onChange={(e) => update({ yearFrom: e.target.value ? Number(e.target.value) : undefined })}
            />
          </div>

          <div>
            <label className="block text-xs font-medium text-gray-600 mb-1">Year to</label>
            <input
              type="number"
              className="w-full border rounded-lg px-2 py-1.5 text-sm"
              placeholder="e.g. 2024"
              value={filters.yearTo ?? ''}
              onChange={(e) => update({ yearTo: e.target.value ? Number(e.target.value) : undefined })}
            />
          </div>

          <div>
            <label className="block text-xs font-medium text-gray-600 mb-1">Max runtime (min)</label>
            <input
              type="number"
              className="w-full border rounded-lg px-2 py-1.5 text-sm"
              placeholder="e.g. 150"
              value={filters.maxRuntime ?? ''}
              onChange={(e) => update({ maxRuntime: e.target.value ? Number(e.target.value) : undefined })}
            />
          </div>

          <div>
            <label className="block text-xs font-medium text-gray-600 mb-1">Min rating</label>
            <input
              type="number"
              min={0}
              max={10}
              step={0.5}
              className="w-full border rounded-lg px-2 py-1.5 text-sm"
              placeholder="e.g. 7.0"
              value={filters.minRating ?? ''}
              onChange={(e) => update({ minRating: e.target.value ? Number(e.target.value) : undefined })}
            />
          </div>
        </div>
      )}
    </div>
  )
}
