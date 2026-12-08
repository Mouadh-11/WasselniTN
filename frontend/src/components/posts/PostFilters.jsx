import { useEffect, useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { useDebounce } from '../../hooks'
import styles from './PostFilters.module.css'

export default function PostFilters({ totalElements }) {
  const [params, setParams] = useSearchParams()

  const [origin, setOrigin]      = useState(params.get('origin') ?? '')
  const [dest, setDest]          = useState(params.get('destination') ?? '')
  const [date, setDate]          = useState(params.get('date') ?? '')
  const [type, setType]          = useState(params.get('type') ?? '')
  const [minSeats, setMinSeats]  = useState(params.get('minSeats') ?? '')

  const dOrigin  = useDebounce(origin, 350)
  const dDest    = useDebounce(dest,   350)

  useEffect(() => {
    const next = new URLSearchParams()
    if (type)    next.set('type', type)
    if (dOrigin) next.set('origin', dOrigin)
    if (dDest)   next.set('destination', dDest)
    if (date)    next.set('date', date)
    if (minSeats) next.set('minSeats', minSeats)
    next.set('page', '0')
    setParams(next, { replace: true })
  }, [type, dOrigin, dDest, date, minSeats]) // eslint-disable-line

  function clearAll() {
    setOrigin(''); setDest(''); setDate(''); setType(''); setMinSeats('')
    setParams({ page: '0' }, { replace: true })
  }

  const hasFilters = type || origin || dest || date || minSeats

  return (
    <div className={styles.wrapper}>
      <div className={styles.bar}>
        <input
          className={styles.input}
          placeholder="Départ"
          value={origin}
          onChange={e => setOrigin(e.target.value)}
          aria-label="Ville de départ"
        />
        <input
          className={styles.input}
          placeholder="Arrivée"
          value={dest}
          onChange={e => setDest(e.target.value)}
          aria-label="Ville d'arrivée"
        />
        <input
          className={`${styles.input} ${styles.dateInput}`}
          type="date"
          value={date}
          onChange={e => setDate(e.target.value)}
          aria-label="Date de départ"
        />
        <select
          className={styles.select}
          value={minSeats}
          onChange={e => setMinSeats(e.target.value)}
          aria-label="Places minimum"
        >
          <option value="">Places</option>
          {[1,2,3,4,5,6].map(n => (
            <option key={n} value={n}>{n}+ place{n > 1 ? 's' : ''}</option>
          ))}
        </select>
      </div>

      <div className={styles.meta}>
        <span className={styles.count}>
          {totalElements != null ? `${totalElements} trajet${totalElements !== 1 ? 's' : ''} trouvé${totalElements !== 1 ? 's' : ''}` : ''}
        </span>
        {hasFilters && (
          <button className={styles.clear} onClick={clearAll}>
            Effacer les filtres
          </button>
        )}
      </div>
    </div>
  )
}
