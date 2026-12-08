import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { PageWrapper } from '../components/layout/PageWrapper'
import PostCard from '../components/posts/PostCard'
import Button from '../components/ui/Button'
import { usePosts } from '../hooks'
import styles from './HomePage.module.css'

export default function HomePage() {
  const navigate = useNavigate()
  const [origin, setOrigin] = useState('')
  const [dest,   setDest]   = useState('')

  const { posts, loading, error } = usePosts({ size: 6, sort: 'createdAt,desc', status: 'ACTIVE' })
  const isBackendOffline = !loading && error?.isNetworkError
  const isBackendError = !loading && error && !error.isNetworkError

  function handleSearch(e) {
    e.preventDefault()
    const q = new URLSearchParams()
    if (origin) q.set('origin', origin)
    if (dest)   q.set('destination', dest)
    navigate(`/browse?${q}`)
  }

  return (
    <>
      {/* Hero section */}
      <section className={styles.hero}>
        <div className={styles.heroContent}>
          <h1 className={styles.heroHeadline}>
            Voyagez ensemble,<br />
            <em>dépensez moins.</em>
          </h1>
          <p className={styles.heroSub}>
            Trouvez ou proposez un trajet partagé entre particuliers — simple, économique, humain.
          </p>

          <form className={styles.heroSearch} onSubmit={handleSearch}>
            <div className={styles.heroInputs}>
              <input
                className={styles.heroInput}
                placeholder="Ville de départ"
                value={origin}
                onChange={e => setOrigin(e.target.value)}
                aria-label="Ville de départ"
              />
              <span className={styles.heroArrow} aria-hidden="true">→</span>
              <input
                className={styles.heroInput}
                placeholder="Ville d'arrivée"
                value={dest}
                onChange={e => setDest(e.target.value)}
                aria-label="Ville d'arrivée"
              />
            </div>
            <Button type="submit" variant="solid" size="md">Rechercher</Button>
          </form>

          <div className={styles.heroStats}>
            {[
              ['100%', 'Gratuit'],
              ['Sécurisé', 'Profils vérifiés'],
              ['Instantané', 'Suivi en temps réel'],
            ].map(([n, l]) => (
              <div key={l} className={styles.stat}>
                <span className={styles.statNum}>{n}</span>
                <span className={styles.statLabel}>{l}</span>
              </div>
            ))}
          </div>
        </div>

        <div className={styles.heroDecor} aria-hidden="true">
          <div className={styles.decor1} />
          <div className={styles.decor2} />
          <div className={styles.decor3} />
        </div>
      </section>

      {/* Recent posts section */}
      <PageWrapper>
        <section>
          <div className={styles.sectionHead}>
            <h2>Trajets récents</h2>
            <Button variant="ghost" size="sm" onClick={() => navigate('/browse')}>
              Voir tout →
            </Button>
          </div>

          {/* Loading skeleton */}
          {loading && (
            <div className={styles.grid}>
              {Array.from({ length: 6 }).map((_, i) => (
                <div key={i} className={`skeleton ${styles.cardSkeleton}`} />
              ))}
            </div>
          )}

          {/* Backend offline banner */}
          {isBackendOffline && (
            <div className={styles.offlineBanner}>
              <span>🔌</span>
              <div>
                <p className={styles.offlineTitle}>Backend non disponible</p>
                <p className={styles.offlineSub}>
                  Démarrez le serveur Spring Boot sur le port 8080 pour voir les trajets.
                </p>
              </div>
            </div>
          )}

          {!loading && isBackendError && (
            <div className={styles.offlineBanner}>
              <span>⚠️</span>
              <div>
                <p className={styles.offlineTitle}>Impossible de charger les trajets</p>
                <p className={styles.offlineSub}>
                  {error?.message ?? 'Le serveur a renvoyé une erreur inattendue.'}
                </p>
              </div>
            </div>
          )}

          {/* Posts grid */}
          {!loading && !error && posts.length > 0 && (
            <div className={styles.grid}>
              {posts.map(post => (
                <PostCard key={post.id} post={post} />
              ))}
            </div>
          )}

          {!loading && !error && posts.length === 0 && (
            <p className={styles.empty}>Aucun trajet publié pour le moment.</p>
          )}
        </section>

        {/* How it works */}
        <section className={styles.howSection}>
          <h2 className={styles.howTitle}>Comment ça marche</h2>
          <div className={styles.steps}>
            {[
              { icon: '🔍', title: 'Cherchez', desc: 'Entrez votre trajet et trouvez des conducteurs disponibles sur la route.' },
              { icon: '🎟️', title: 'Réservez', desc: 'Réservez votre place : le conducteur confirme, le paiement est enregistré et vous recevez votre facture.' },
              { icon: '🚗', title: 'Voyagez', desc: 'Partagez le trajet, divisez les frais et réduisez votre empreinte carbone.' },
            ].map((step) => (
              <div key={step.title} className={styles.step}>
                <span className={styles.stepIcon}>{step.icon}</span>
                <h3>{step.title}</h3>
                <p>{step.desc}</p>
              </div>
            ))}
          </div>
        </section>
      </PageWrapper>
    </>
  )
}
