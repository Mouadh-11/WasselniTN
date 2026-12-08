import { useEffect, useState, useCallback, lazy, Suspense } from 'react'
import { useParams, useNavigate, Link } from 'react-router-dom'
import { PageWrapper } from '../components/layout/PageWrapper'
import Avatar from '../components/ui/Avatar'
import Badge from '../components/ui/Badge'
import Button from '../components/ui/Button'
import Spinner from '../components/ui/Spinner'
import TrackingPanel from '../components/tracking/TrackingPanel'
const TripMap = lazy(() => import('../components/ui/TripMap'))
import { postsApi } from '../api/posts.api'
import { reservationsApi } from '../api/reservations.api'
import { useAuthStore } from '../store/stores'
import { formatDepartureDate, formatTime, formatRelative } from '../utils/formatDate'
import { formatPrice } from '../utils/formatPrice'
import { STATUS_LABELS } from '../utils/constants'
import styles from './PostDetailPage.module.css'

export default function PostDetailPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const { user, isAuthenticated } = useAuthStore()

  const [post,         setPost]         = useState(null)
  const [loading,      setLoading]      = useState(true)
  const [reserving,    setReserving]    = useState(false)
  const [cancelling,   setCancelling]   = useState(false)
  const [joiningWl,    setJoiningWl]    = useState(false)
  const [leavingWl,    setLeavingWl]    = useState(false)

  // État réservation de l'utilisateur courant
  const [myReservation, setMyReservation] = useState(null) // { id, status, canCancel }
  const [myWlEntry,     setMyWlEntry]     = useState(null) // { id } si en liste d'attente
  const [feedback,      setFeedback]      = useState(null) // { type: 'success'|'error', msg }

  const isMine = post?.author?.id === user?.id

  // ── Chargement initial ──────────────────────────────────────────────────
  const loadPost = useCallback(() => {
    return postsApi.getById(id).then(setPost).catch(() => navigate('/browse'))
  }, [id, navigate])

  const loadMyReservation = useCallback(() => {
    if (!isAuthenticated || !user) return
    reservationsApi.myReservations().then(list => {
      const mine = list.find(r => r.postId === Number(id) && (r.status === 'CONFIRMED' || r.status === 'PENDING'))
      setMyReservation(mine ?? null)
    }).catch(() => {})

    reservationsApi.myWaitingList().then(list => {
      const entry = list.find(e => e.postId === Number(id))
      setMyWlEntry(entry ?? null)
    }).catch(() => {})
  }, [id, isAuthenticated, user])

  useEffect(() => {
    setLoading(true)
    loadPost().finally(() => {
      setLoading(false)
      loadMyReservation()
    })
  }, [loadPost, loadMyReservation])

  // ── Actions ──────────────────────────────────────────────────────────────

  function showFeedback(type, msg) {
    setFeedback({ type, msg })
    setTimeout(() => setFeedback(null), 4000)
  }

  async function handleReserve() {
    if (!isAuthenticated) { navigate('/login'); return }
    setReserving(true)
    try {
      const res = await reservationsApi.reserve(post.id)
      setMyReservation(res)
      // Mettre à jour le compteur de places localement
      setPost(p => ({
        ...p,
        seatsAvailable: Math.max(0, (p.seatsAvailable ?? 1) - 1),
        status: res.status === 'CONFIRMED' && (p.seatsAvailable - 1) === 0 ? 'FULL' : p.status,
      }))
      showFeedback('success', '✅ Réservation confirmée ! Bon voyage 🚗')
    } catch (err) {
      showFeedback('error', err?.response?.data?.message ?? 'Impossible de réserver ce trajet.')
    } finally {
      setReserving(false)
    }
  }

  async function handleCancelReservation() {
    if (!myReservation) return
    if (!confirm('Annuler votre réservation ?')) return
    setCancelling(true)
    try {
      await reservationsApi.cancel(myReservation.id)
      setMyReservation(null)
      setPost(p => ({
        ...p,
        seatsAvailable: (p.seatsAvailable ?? 0) + 1,
        status: p.status === 'FULL' ? 'ACTIVE' : p.status,
      }))
      showFeedback('success', 'Réservation annulée.')
    } catch (err) {
      showFeedback('error', err?.response?.data?.message ?? 'Impossible d\'annuler.')
    } finally {
      setCancelling(false)
    }
  }

  async function handleJoinWaitingList() {
    if (!isAuthenticated) { navigate('/login'); return }
    setJoiningWl(true)
    try {
      const entry = await reservationsApi.joinWaiting(post.id)
      setMyWlEntry(entry)
      showFeedback('success', `✅ Vous êtes en liste d'attente (position ${entry.position}). Vous serez notifié si une place se libère.`)
    } catch (err) {
      showFeedback('error', err?.response?.data?.message ?? 'Impossible de rejoindre la liste d\'attente.')
    } finally {
      setJoiningWl(false)
    }
  }

  async function handleLeaveWaitingList() {
    if (!confirm('Quitter la liste d\'attente ?')) return
    setLeavingWl(true)
    try {
      await reservationsApi.leaveWaiting(post.id)
      setMyWlEntry(null)
      showFeedback('success', 'Vous avez quitté la liste d\'attente.')
    } catch (err) {
      showFeedback('error', err?.response?.data?.message ?? 'Erreur.')
    } finally {
      setLeavingWl(false)
    }
  }

  async function handleDelete() {
    if (!confirm('Supprimer cette annonce ?')) return
    await postsApi.remove(id)
    navigate('/')
  }

  // ── Rendu ────────────────────────────────────────────────────────────────
  if (loading) return <Spinner size="lg" centered />
  if (!post)   return null

  const isOffer  = post.type === 'OFFER'
  const isActive = post.status === 'ACTIVE'
  const isFull   = post.status === 'FULL'

  return (
    <PageWrapper title={`${post.origin} → ${post.destination}`}>
      {/* Feedback toast */}
      {feedback && (
        <div className={styles.feedback} data-type={feedback.type}>
          {feedback.msg}
        </div>
      )}

      <div className={styles.layout}>
        {/* ── Contenu principal ── */}
        <article className={styles.main}>
          {/* Header */}
          <div className={styles.postHeader}>
            <div className={styles.postHeaderLeft}>
              <Badge variant={isOffer ? 'offer' : 'request'}>
                {isOffer ? '🚗 Offre de trajet' : '🙋 Demande de trajet'}
              </Badge>
              {post.status !== 'ACTIVE' && (
                <Badge variant={post.status === 'FULL' ? 'full' : post.status === 'CANCELLED' ? 'danger' : 'muted'}>
                  {STATUS_LABELS[post.status]}
                </Badge>
              )}
              {myReservation?.status === 'CONFIRMED' && (
                <Badge variant="success">✅ Réservé</Badge>
              )}
              {myReservation?.status === 'PENDING' && (
                <Badge variant="muted">⏳ En attente de confirmation</Badge>
              )}
              {myWlEntry && (
                <Badge variant="muted">⏳ Liste d'attente #{myWlEntry.position}</Badge>
              )}
            </div>
            {isMine && (
              <div className={styles.ownerActions}>
                <Button variant="ghost" size="sm" onClick={() => navigate(`/posts/${id}/edit`)}>Modifier</Button>
                <Button variant="danger" size="sm" onClick={handleDelete}>Supprimer</Button>
              </div>
            )}
          </div>

          {/* Route */}
          <div className={styles.route}>
            <div className={styles.routePoint}>
              <span className={styles.routeDot} data-type="origin" />
              <div>
                <p className={styles.routeCity}>{post.origin}</p>
                <p className={styles.routeLabel}>Départ</p>
              </div>
            </div>
            <div className={styles.routeLine} aria-hidden="true" />
            <div className={styles.routePoint}>
              <span className={styles.routeDot} data-type="dest" />
              <div>
                <p className={styles.routeCity}>{post.destination}</p>
                <p className={styles.routeLabel}>Arrivée</p>
              </div>
            </div>
          </div>

          {/* Détails */}
          <div className={styles.details}>
            <div className={styles.detail}>
              <span className={styles.detailIcon}>📅</span>
              <div>
                <p className={styles.detailLabel}>Date</p>
                <p className={styles.detailValue} style={{ textTransform: 'capitalize' }}>
                  {formatDepartureDate(post.departureDate)}
                </p>
              </div>
            </div>
            {post.departureTime && (
              <div className={styles.detail}>
                <span className={styles.detailIcon}>🕐</span>
                <div>
                  <p className={styles.detailLabel}>Heure de départ</p>
                  <p className={styles.detailValue}>{formatTime(post.departureTime)}</p>
                </div>
              </div>
            )}
            <div className={styles.detail}>
              <span className={styles.detailIcon}>💰</span>
              <div>
                <p className={styles.detailLabel}>Prix par personne</p>
                <p className={styles.detailValue}>{formatPrice(post.price)}</p>
              </div>
            </div>
            {isOffer && post.seatsAvailable != null && (
              <div className={styles.detail}>
                <span className={styles.detailIcon}>💺</span>
                <div>
                  <p className={styles.detailLabel}>Places disponibles</p>
                  <p className={styles.detailValue} data-empty={!post.seatsAvailable}>
                    {(!post.seatsAvailable || post.seatsAvailable <= 0 || post.status === 'FULL')
                      ? 'Complet'
                      : `${post.seatsAvailable} place${post.seatsAvailable > 1 ? 's' : ''}`}
                  </p>
                </div>
              </div>
            )}
          </div>

          {/* Description */}
          {post.description && (
            <div className={styles.description}>
              <h3>Description</h3>
              <p>{post.description}</p>
            </div>
          )}

          {/* Carte du trajet */}
          <div className={styles.mapSection}>
            <h3 className={styles.mapTitle}>🗺️ Itinéraire</h3>
            <Suspense fallback={
              <div style={{ height: 280, borderRadius: 16, background: 'var(--color-surface-raised)', border: '1px solid var(--color-border)', display: 'flex', alignItems: 'center', justifyContent: 'center', color: 'var(--color-text-muted)', fontSize: 14 }}>
                Chargement de la carte…
              </div>
            }>
              <TripMap origin={post.origin} destination={post.destination} />
            </Suspense>
          </div>

          <p className={styles.postedAt}>Publié {formatRelative(post.createdAt)}</p>
        </article>

        {/* ── Sidebar ── */}
        <aside className={styles.sidebar}>
          <div className={styles.authorCard}>
            <Link to={`/profile/${post.author?.id}`} className={styles.authorLink}>
              <Avatar user={post.author} size="lg" />
              <div>
                <p className={styles.authorName}>{post.author?.firstName} {post.author?.lastName}</p>
                <p className={styles.authorSub}>Voir le profil →</p>
              </div>
            </Link>

            {/* ── Actions passager ── */}
            {!isMine && (
              <div className={styles.passengerActions}>
                {/* Réservation */}
                {myReservation ? (
                  <div className={styles.reservedBlock} data-status={myReservation.status}>
                    <p className={styles.reservedLabel}>
                      {myReservation.status === 'PENDING'
                        ? '⏳ Réservation en attente de confirmation du conducteur'
                        : '✅ Votre réservation est confirmée !'}
                    </p>
                    {myReservation.canCancel ? (
                      <Button
                        variant="ghost"
                        size="sm"
                        loading={cancelling}
                        onClick={handleCancelReservation}
                        style={{ width: '100%', marginTop: 'var(--space-2)' }}
                      >
                        Annuler la réservation
                      </Button>
                    ) : (
                      <p className={styles.cantCancelNote}>
                        ⚠️ Annulation impossible à moins de 24h du départ
                      </p>
                    )}
                  </div>
                ) : myWlEntry ? (
                  /* Liste d'attente */
                  <div className={styles.waitingBlock}>
                    <p className={styles.waitingLabel}>⏳ En liste d'attente — position {myWlEntry.position}</p>
                    <Button
                      variant="ghost"
                      size="sm"
                      loading={leavingWl}
                      onClick={handleLeaveWaitingList}
                      style={{ width: '100%', marginTop: 'var(--space-2)' }}
                    >
                      Quitter la liste d'attente
                    </Button>
                  </div>
                ) : isActive ? (
                  /* Bouton principal : Réserver */
                  <Button
                    variant="solid"
                    size="md"
                    loading={reserving}
                    onClick={handleReserve}
                    style={{ width: '100%', marginTop: 'var(--space-4)' }}
                  >
                    {isAuthenticated ? '🎟️ Réserver une place' : 'Se connecter pour réserver'}
                  </Button>
                ) : isFull ? (
                  /* Trajet complet → liste d'attente */
                  <Button
                    variant="ghost"
                    size="md"
                    loading={joiningWl}
                    onClick={handleJoinWaitingList}
                    style={{ width: '100%', marginTop: 'var(--space-4)' }}
                  >
                    {isAuthenticated ? "📋 Rejoindre la liste d'attente" : "Se connecter"}
                  </Button>
                ) : null}

              </div>
            )}

            {/* ── Actions conducteur ── */}
            {isMine && isActive && (
              <div className={styles.statusActions}>
                <p className={styles.statusActionsTitle}>Changer le statut</p>
                {['FULL', 'CANCELLED', 'COMPLETED'].map(s => (
                  <Button
                    key={s}
                    variant="ghost"
                    size="sm"
                    onClick={async () => {
                      await postsApi.changeStatus(id, s)
                      setPost(p => ({ ...p, status: s }))
                    }}
                  >
                    → {STATUS_LABELS[s]}
                  </Button>
                ))}
              </div>
            )}
          </div>

          {isAuthenticated && post && (
            <TrackingPanel
              trip={post}
              isDriver={isMine}
              isPassengerConfirmed={myReservation?.status === 'CONFIRMED'}
              onStatusChange={(status) => setPost(p => ({ ...p, status }))}
            />
          )}

          <button className={styles.backLink} onClick={() => navigate(-1)}>
            ← Retour aux résultats
          </button>
        </aside>
      </div>
    </PageWrapper>
  )
}
