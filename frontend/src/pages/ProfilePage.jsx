// src/pages/ProfilePage.jsx
import { useEffect, useState } from 'react'
import { useParams, useNavigate, Link } from 'react-router-dom'
import { PageWrapper } from '../components/layout/PageWrapper'
import PostCard from '../components/posts/PostCard'
import Avatar from '../components/ui/Avatar'
import Button from '../components/ui/Button'
import Badge from '../components/ui/Badge'
import Spinner from '../components/ui/Spinner'
import { usersApi } from '../api/users.api'
import { postsApi } from '../api/posts.api'
import { useAuthStore } from '../store/stores'
import { formatFullDate } from '../utils/formatDate'
import styles from './ProfilePage.module.css'

export default function ProfilePage() {
  const { userId } = useParams()
  const { user: me, isAuthenticated } = useAuthStore()
  const navigate = useNavigate()

  const [profile, setProfile] = useState(null)
  const [posts,   setPosts]   = useState([])
  const [tab,     setTab]     = useState('posts')
  const [loading, setLoading] = useState(true)

  const isSelf = me?.id === Number(userId)

  useEffect(() => {
    Promise.all([
      usersApi.getById(userId),
      postsApi.getByUser(userId),
    ])
      .then(([p, ps]) => { setProfile(p); setPosts(ps) })
      .finally(() => setLoading(false))
  }, [userId])

  if (loading) return <Spinner size="lg" centered />
  if (!profile) return <div style={{ textAlign: 'center', padding: '4rem' }}>Profil introuvable</div>

  const offerCount   = posts.filter(p => p.type === 'OFFER').length

  return (
    <PageWrapper title={`${profile.firstName} ${profile.lastName}`}>
      {/* Hero */}
      <div className={styles.hero}>
        <Avatar user={profile} size="xl" />
        <div className={styles.heroInfo}>
          <h1 className={styles.name}>{profile.firstName} {profile.lastName}</h1>
          {profile.bio && <p className={styles.bio}>{profile.bio}</p>}
          <p className={styles.joined}>Membre depuis {formatFullDate(profile.createdAt)}</p>

          {/* Stats */}
          <div className={styles.stats}>
            <div className={styles.stat}><span>{offerCount}</span><span>Offres</span></div>
            {profile.hasVehicle && (
              <Badge variant="offer">🚗 Conducteur</Badge>
            )}
          </div>
        </div>

        <div className={styles.heroActions}>
          {isSelf && (
            <Button variant="outline" onClick={() => navigate('/profile/edit')}>Modifier le profil</Button>
          )}
        </div>
      </div>

      {/* Vehicle card */}
      {profile.hasVehicle && profile.vehicle && (
        <div className={styles.vehicleCard}>
          <span className={styles.vehicleIcon}>🚗</span>
          <div>
            <p className={styles.vehicleName}>{profile.vehicle.brand} {profile.vehicle.model}</p>
            <p className={styles.vehicleMeta}>{profile.vehicle.color} · {profile.vehicle.seats} places</p>
          </div>
        </div>
      )}

      {/* Tabs */}
      <div className={styles.tabs}>
        {[['posts', 'Annonces'], ['about', 'À propos']].map(([key, label]) => (
          <button
            key={key}
            className={`${styles.tab} ${tab === key ? styles.tabActive : ''}`}
            onClick={() => setTab(key)}
          >
            {label}
          </button>
        ))}
      </div>

      {tab === 'posts' && (
        posts.length === 0 ? (
          <p className={styles.empty}>Aucune annonce publiée.</p>
        ) : (
          <div className={styles.grid}>
            {posts.map(post => (
              <PostCard key={post.id} post={post} />
            ))}
          </div>
        )
      )}

      {tab === 'about' && (
        <div className={styles.about}>
          {profile.bio ? <p>{profile.bio}</p> : <p className={styles.empty}>Pas de biographie.</p>}
          {profile.phone && <p>📞 {profile.phone}</p>}
        </div>
      )}
    </PageWrapper>
  )
}
