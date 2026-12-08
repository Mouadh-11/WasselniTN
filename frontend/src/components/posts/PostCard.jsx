import { Link } from 'react-router-dom'
import Avatar from '../ui/Avatar'
import Badge from '../ui/Badge'
import { formatDepartureDate, formatTime } from '../../utils/formatDate'
import { formatPrice } from '../../utils/formatPrice'
import { STATUS_LABELS } from '../../utils/constants'
import styles from './PostCard.module.css'

function SeatDots({ count = 0, max = 8 }) {
  return (
    <div className={styles.seats} aria-label={`${count} place${count > 1 ? 's' : ''} disponible${count > 1 ? 's' : ''}`}>
      {Array.from({ length: Math.min(max, 8) }).map((_, i) => (
        <span key={i} className={`${styles.seat} ${i < count ? styles.seatFilled : styles.seatEmpty}`} />
      ))}
    </div>
  )
}

export default function PostCard({ post, onContact }) {
  const isOffer = post.type === 'OFFER'
  const statusVariant = {
    ACTIVE: 'active', FULL: 'full', CANCELLED: 'danger', COMPLETED: 'muted'
  }[post.status] ?? 'default'

  return (
    <article className={styles.card} data-type={post.type.toLowerCase()}>
      {/* Left accent bar */}
      <div className={styles.accentBar} />

      {/* Status badge — top right */}
      {post.status !== 'ACTIVE' && (
        <Badge variant={statusVariant} className={styles.statusBadge}>
          {STATUS_LABELS[post.status]}
        </Badge>
      )}

      <div className={styles.body}>
        {/* Type badge */}
        <Badge variant={isOffer ? 'offer' : 'request'} className={styles.typeBadge}>
          {isOffer ? '🚗 Offre' : '🙋 Demande'}
        </Badge>

        {/* Route */}
        <div className={styles.route}>
          <span className={styles.city}>{post.origin}</span>
          <span className={styles.arrow} aria-hidden="true">→</span>
          <span className={styles.city}>{post.destination}</span>
        </div>

        {/* Date + time */}
        <div className={styles.meta}>
          <span className={styles.date}>
            {formatDepartureDate(post.departureDate)}
            {post.departureTime && (
              <span className={styles.time}> · {formatTime(post.departureTime)}</span>
            )}
          </span>
        </div>

        {/* Bottom row: author | price | seats */}
        <div className={styles.footer}>
          <Link to={`/profile/${post.author?.id}`} className={styles.author} onClick={e => e.stopPropagation()}>
            <Avatar user={post.author} size="sm" />
            <span>{post.author?.firstName}</span>
          </Link>

          <div className={styles.right}>
            {isOffer && post.seatsAvailable != null && (
              <SeatDots count={post.seatsAvailable} />
            )}
            <span className={styles.price}>{formatPrice(post.price)}</span>
          </div>
        </div>
      </div>

      {/* Contact button — appears on hover */}
      <Link to={`/posts/${post.id}`} className={styles.overlay} aria-label={`Voir le trajet ${post.origin} → ${post.destination}`} />
    </article>
  )
}
