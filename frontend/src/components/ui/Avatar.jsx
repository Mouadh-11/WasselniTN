import styles from './Avatar.module.css'

const SIZES = { sm: 32, md: 40, lg: 56, xl: 80 }

function initials(firstName, lastName) {
  return `${(firstName?.[0] ?? '').toUpperCase()}${(lastName?.[0] ?? '').toUpperCase()}`
}

export default function Avatar({ user, size = 'md', className = '' }) {
  const px = SIZES[size] ?? 40
  if (user?.avatarUrl) {
    return (
      <img
        src={user.avatarUrl}
        alt={`${user.firstName} ${user.lastName}`}
        className={`${styles.avatar} ${styles[size]} ${className}`}
        style={{ width: px, height: px }}
      />
    )
  }
  return (
    <div
      className={`${styles.avatar} ${styles.fallback} ${styles[size]} ${className}`}
      style={{ width: px, height: px, fontSize: px * 0.36 }}
      aria-label={user ? `${user.firstName} ${user.lastName}` : 'Utilisateur'}
    >
      {initials(user?.firstName, user?.lastName)}
    </div>
  )
}
