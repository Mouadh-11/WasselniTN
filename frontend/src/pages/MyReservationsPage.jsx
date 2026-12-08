import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { PageWrapper } from '../components/layout/PageWrapper'
import Avatar from '../components/ui/Avatar'
import Badge from '../components/ui/Badge'
import Button from '../components/ui/Button'
import Spinner from '../components/ui/Spinner'
import { reservationsApi } from '../api/reservations.api'
import { formatDepartureDate, formatTime } from '../utils/formatDate'
import { formatPrice } from '../utils/formatPrice'
import styles from './MyReservationsPage.module.css'

const STATUS_MAP = {
  PENDING:   { label: '⏳ En attente', variant: 'muted'   },
  CONFIRMED: { label: '✅ Confirmée',  variant: 'success' },
  CANCELLED: { label: '❌ Annulée',    variant: 'danger'  },
}

export default function MyReservationsPage() {
  const navigate = useNavigate()

  const [tab,          setTab]          = useState('passenger') // 'passenger' | 'driver' | 'waiting'
  const [reservations, setReservations] = useState([])
  const [driverRes,    setDriverRes]    = useState([])
  const [waitingList,  setWaitingList]  = useState([])
  const [loading,      setLoading]      = useState(true)
  const [feedback,     setFeedback]     = useState(null)

  useEffect(() => {
    setLoading(true)
    Promise.all([
      reservationsApi.myReservations(),
      reservationsApi.driverReservations(),
      reservationsApi.myWaitingList(),
    ]).then(([res, drv, wl]) => {
      setReservations(res)
      setDriverRes(drv)
      setWaitingList(wl)
    }).finally(() => setLoading(false))
  }, [])

  function showFeedback(type, msg) {
    setFeedback({ type, msg })
    setTimeout(() => setFeedback(null), 4000)
  }

  async function handleConfirm(resId) {
    try {
      const updated = await reservationsApi.confirm(resId)
      setDriverRes(prev => prev.map(r => r.id === resId ? { ...r, status: 'CONFIRMED' } : r))
      showFeedback('success', '✅ Réservation confirmée !')
    } catch (err) {
      showFeedback('error', err?.response?.data?.message ?? 'Impossible de confirmer.')
    }
  }

  async function handleCancel(resId) {
    if (!confirm('Annuler cette réservation ?')) return
    try {
      await reservationsApi.cancel(resId)
      setReservations(prev => prev.map(r =>
        r.id === resId ? { ...r, status: 'CANCELLED', canCancel: false } : r
      ))
      showFeedback('success', 'Réservation annulée.')
    } catch (err) {
      showFeedback('error', err?.response?.data?.message ?? 'Impossible d\'annuler.')
    }
  }

  async function handleLeaveWaiting(postId) {
    if (!confirm('Quitter la liste d\'attente ?')) return
    try {
      await reservationsApi.leaveWaiting(postId)
      setWaitingList(prev => prev.filter(e => e.postId !== postId))
      showFeedback('success', 'Retiré de la liste d\'attente.')
    } catch (err) {
      showFeedback('error', 'Erreur.')
    }
  }

  // ── Stats rapides ────────────────────────────────────────────────────────
  const confirmed  = reservations.filter(r => r.status === 'CONFIRMED')
  const pending    = reservations.filter(r => r.status === 'PENDING')
  const totalSpent = confirmed.reduce((sum, r) => sum + (r.price ?? 0), 0)

  const driverConfirmed = driverRes.filter(r => r.status === 'CONFIRMED')
  const driverPending   = driverRes.filter(r => r.status === 'PENDING')
  const totalEarned     = driverConfirmed.reduce((sum, r) => sum + (r.price ?? 0), 0)

  if (loading) return <Spinner size="lg" centered />

  return (
    <PageWrapper title="Mes Réservations">
      {/* Feedback */}
      {feedback && (
        <div className={styles.feedback} data-type={feedback.type}>{feedback.msg}</div>
      )}


      {/* ── Stats ── */}
      <div className={styles.stats}>
        <div className={styles.statCard}>
          <p className={styles.statValue}>{confirmed.length + pending.length}</p>
          <p className={styles.statLabel}>Trajets réservés</p>
        </div>
        <div className={styles.statCard}>
          <p className={styles.statValue}>{driverConfirmed.length + driverPending.length}</p>
          <p className={styles.statLabel}>Passagers sur mes trajets</p>
        </div>
        <div className={styles.statCard}>
          <p className={styles.statValue}>{formatPrice(totalSpent)}</p>
          <p className={styles.statLabel}>Total dépensé</p>
        </div>
        <div className={styles.statCard}>
          <p className={styles.statValue}>{formatPrice(totalEarned)}</p>
          <p className={styles.statLabel}>Total gagné (conducteur)</p>
        </div>
      </div>

      {/* ── Onglets ── */}
      <div className={styles.tabs}>
        <button
          className={styles.tab}
          data-active={tab === 'passenger'}
          onClick={() => setTab('passenger')}
        >
          🎟️ Mes réservations
          {confirmed.length > 0 && <span className={styles.tabBadge}>{confirmed.length}</span>}
        </button>
        <button
          className={styles.tab}
          data-active={tab === 'driver'}
          onClick={() => setTab('driver')}
        >
          🚗 Sur mes trajets
          {driverConfirmed.length > 0 && <span className={styles.tabBadge}>{driverConfirmed.length}</span>}
        </button>
        <button
          className={styles.tab}
          data-active={tab === 'waiting'}
          onClick={() => setTab('waiting')}
        >
          ⏳ Liste d'attente
          {waitingList.length > 0 && <span className={styles.tabBadge}>{waitingList.length}</span>}
        </button>
      </div>

      {/* ── Contenu ── */}
      <div className={styles.content}>

        {/* Passager : mes réservations */}
        {tab === 'passenger' && (
          reservations.length === 0 ? (
            <EmptyState
              icon="🎟️"
              title="Aucune réservation"
              text="Parcourez les trajets disponibles pour réserver votre première place."
              action={<Button variant="solid" size="sm" onClick={() => navigate('/browse')}>Parcourir les trajets</Button>}
            />
          ) : (
            <div className={styles.list}>
              {reservations.map(r => (
                <ReservationCard
                  key={r.id}
                  reservation={r}
                  role="passenger"
                  onCancel={() => handleCancel(r.id)}
                />
              ))}
            </div>
          )
        )}

        {/* Conducteur : réservations reçues */}
        {tab === 'driver' && (
          driverRes.length === 0 ? (
            <EmptyState
              icon="🚗"
              title="Aucune réservation reçue"
              text="Publiez un trajet pour recevoir des réservations."
              action={<Button variant="solid" size="sm" onClick={() => navigate('/posts/new')}>Publier un trajet</Button>}
            />
          ) : (
            <div className={styles.list}>
              {driverRes.map(r => (
                <ReservationCard
                  key={r.id}
                  reservation={r}
                  role="driver"
                  onConfirm={r.status === 'PENDING' ? () => handleConfirm(r.id) : undefined}
                />
              ))}
            </div>
          )
        )}

        {/* Liste d'attente */}
        {tab === 'waiting' && (
          waitingList.length === 0 ? (
            <EmptyState
              icon="⏳"
              title="Aucune liste d'attente"
              text="Vous n'êtes en attente sur aucun trajet pour le moment."
            />
          ) : (
            <div className={styles.list}>
              {waitingList.map(entry => (
                <WaitingCard
                  key={entry.id}
                  entry={entry}
                  onLeave={() => handleLeaveWaiting(entry.postId)}
                />
              ))}
            </div>
          )
        )}
      </div>
    </PageWrapper>
  )
}

// ── Sous-composants ──────────────────────────────────────────────────────────

function ReservationCard({ reservation: r, role, onCancel, onConfirm }) {
  const statusInfo = STATUS_MAP[r.status] ?? { label: r.status, variant: 'muted' }
  const person = role === 'passenger'
    ? { name: r.driverName,    avatar: r.driverAvatarUrl,    label: 'Conducteur',  id: r.driverId }
    : { name: r.passengerName, avatar: r.passengerAvatarUrl, label: 'Passager',    id: r.passengerId }

  const isPending = r.status === 'PENDING'

  return (
    <div className={`${styles.card} ${isPending && role === 'driver' ? styles.cardPending : ''}`}>
      {isPending && role === 'driver' && (
        <div className={styles.pendingBanner}>🔔 En attente de confirmation</div>
      )}
      <div className={styles.cardTop}>
        <div className={styles.cardRoute}>
          <span className={styles.cardOrigin}>{r.origin}</span>
          <span className={styles.cardArrow}>→</span>
          <span className={styles.cardDest}>{r.destination}</span>
        </div>
        <Badge variant={statusInfo.variant}>{statusInfo.label}</Badge>
      </div>

      <div className={styles.cardMeta}>
        <span>📅 {formatDepartureDate(r.departureDate)}</span>
        {r.departureTime && <span>🕐 {formatTime(r.departureTime)}</span>}
        {r.price != null && <span>💰 {formatPrice(r.price)}</span>}
        {r.invoiceNumber && <span>🧾 {r.invoiceNumber}</span>}
        {r.paymentStatus === 'REFUNDED' && <span>↩️ Remboursé</span>}
      </div>

      <div className={styles.cardFooter}>
        <Link to={`/profile/${person.id}`} className={styles.personLink}>
          <Avatar user={{ firstName: person.name?.split(' ')[0], avatarUrl: person.avatar }} size="xs" />
          <span>{person.label} : <strong>{person.name}</strong></span>
        </Link>

        <div className={styles.cardActions}>
          <Link to={`/posts/${r.postId}`} className={styles.viewLink}>
            Voir le trajet →
          </Link>
          {role === 'driver' && onConfirm && (
            <Button variant="solid" size="xs" onClick={onConfirm}>✓ Confirmer</Button>
          )}
          {role === 'passenger' && r.status === 'CONFIRMED' && (
            r.canCancel
              ? <Button variant="ghost" size="xs" onClick={onCancel}>Annuler</Button>
              : <span className={styles.noCancel} title="Annulation impossible à moins de 24h">⚠️ Non annulable</span>
          )}
        </div>
      </div>
    </div>
  )
}

function WaitingCard({ entry: e, onLeave }) {
  return (
    <div className={styles.card}>
      <div className={styles.cardTop}>
        <div className={styles.cardRoute}>
          <span className={styles.cardOrigin}>{e.origin}</span>
          <span className={styles.cardArrow}>→</span>
          <span className={styles.cardDest}>{e.destination}</span>
        </div>
        <Badge variant="muted">Position #{e.position}</Badge>
      </div>

      <div className={styles.cardMeta}>
        <span>📅 {formatDepartureDate(e.departureDate)}</span>
        {e.departureTime && <span>🕐 {formatTime(e.departureTime)}</span>}
        <span>🚗 {e.driverName}</span>
      </div>

      <div className={styles.cardFooter}>
        <Link to={`/posts/${e.postId}`} className={styles.viewLink}>Voir le trajet →</Link>
        <Button variant="ghost" size="xs" onClick={onLeave}>Quitter la file</Button>
      </div>
    </div>
  )
}

function EmptyState({ icon, title, text, action }) {
  return (
    <div className={styles.empty}>
      <span className={styles.emptyIcon}>{icon}</span>
      <p className={styles.emptyTitle}>{title}</p>
      <p className={styles.emptyText}>{text}</p>
      {action}
    </div>
  )
}
