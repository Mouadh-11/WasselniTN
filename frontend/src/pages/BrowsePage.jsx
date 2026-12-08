import { useSearchParams, useNavigate } from 'react-router-dom'
import { PageWrapper } from '../components/layout/PageWrapper'
import PostCard from '../components/posts/PostCard'
import PostFilters from '../components/posts/PostFilters'
import Spinner from '../components/ui/Spinner'
import Button from '../components/ui/Button'
import { usePosts } from '../hooks'
import { useAuthStore } from '../store/stores'
import styles from './BrowsePage.module.css'

export default function BrowsePage() {
  const [params] = useSearchParams()
  const navigate = useNavigate()
  const { isAuthenticated } = useAuthStore()

  const filters = {
    origin:      params.get('origin')      || undefined,
    destination: params.get('destination') || undefined,
    date:        params.get('date')        || undefined,
    minSeats:    params.get('minSeats')    || undefined,
    status:      'ACTIVE',
    page:        params.get('page')        || 0,
    size:        12,
    sort:        'createdAt,desc',
  }

  const { posts, totalPages, totalElements, loading, error } = usePosts(filters)
  const currentPage = Number(params.get('page') ?? 0)

  function goPage(n) {
    const next = new URLSearchParams(params)
    next.set('page', String(n))
    navigate(`/browse?${next}`)
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  return (
    <PageWrapper title="Parcourir les trajets">
      <h1 className={styles.pageTitle}>Trajets disponibles</h1>

      <PostFilters totalElements={totalElements} />

      {loading && <Spinner size="lg" centered />}

      {error && (
        <div className={styles.error}>
          <p>{error.message ?? 'Erreur de chargement'}</p>
        </div>
      )}

      {!loading && !error && posts.length === 0 && (
        <div className={styles.empty}>
          <span>🔍</span>
          <h3>Aucun trajet trouvé</h3>
          <p>Essayez d'autres dates ou villes, ou publiez votre propre trajet.</p>
          <Button variant="outline" onClick={() => navigate('/posts/new')}>
            Publier un trajet
          </Button>
        </div>
      )}

      {!loading && posts.length > 0 && (
        <>
          <div className={styles.grid}>
            {posts.map(post => (
              <PostCard key={post.id} post={post} />
            ))}
          </div>

          {totalPages > 1 && (
            <div className={styles.pagination} aria-label="Pagination">
              <button
                className={styles.pageBtn}
                onClick={() => goPage(currentPage - 1)}
                disabled={currentPage === 0}
                aria-label="Page précédente"
              >
                ←
              </button>

              {Array.from({ length: totalPages }, (_, i) => (
                <button
                  key={i}
                  className={`${styles.pageBtn} ${i === currentPage ? styles.pageBtnActive : ''}`}
                  onClick={() => goPage(i)}
                  aria-current={i === currentPage ? 'page' : undefined}
                >
                  {i + 1}
                </button>
              ))}

              <button
                className={styles.pageBtn}
                onClick={() => goPage(currentPage + 1)}
                disabled={currentPage >= totalPages - 1}
                aria-label="Page suivante"
              >
                →
              </button>
            </div>
          )}
        </>
      )}
    </PageWrapper>
  )
}
