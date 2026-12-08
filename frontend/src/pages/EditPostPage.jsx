import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { PageWrapper } from '../components/layout/PageWrapper'
import PostForm from '../components/posts/PostForm'
import Spinner from '../components/ui/Spinner'
import { postsApi } from '../api/posts.api'
import { useAuthStore } from '../store/stores'
import styles from './CreateEditPostPage.module.css'

export default function EditPostPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const { user } = useAuthStore()
  const [post,    setPost]    = useState(null)
  const [loading, setLoading] = useState(true)
  const [saving,  setSaving]  = useState(false)

  useEffect(() => {
    postsApi.getById(id).then(p => {
      if (p.author?.id !== user?.id) { navigate(`/posts/${id}`); return }
      setPost(p)
    }).finally(() => setLoading(false))
  }, [id, user, navigate])

  async function handleSubmit(data) {
    setSaving(true)
    try {
      await postsApi.update(id, data)
      navigate(`/posts/${id}`)
    } catch (e) {
      alert(e.response?.data?.message ?? 'Erreur lors de la mise à jour')
    } finally {
      setSaving(false)
    }
  }

  if (loading) return <Spinner size="lg" centered />

  return (
    <PageWrapper title="Modifier l'annonce">
      <div className={styles.header}>
        <h1>Modifier l'annonce</h1>
        <p>Mettez à jour les informations de votre trajet.</p>
      </div>
      {post && (
        <PostForm
          defaultValues={{
            type:           post.type,
            origin:         post.origin,
            destination:    post.destination,
            departureDate:  post.departureDate,
            departureTime:  post.departureTime,
            seatsAvailable: post.seatsTotal ?? post.seatsAvailable,
            price:          post.price,
            description:    post.description,
          }}
          onSubmit={handleSubmit}
          loading={saving}
        />
      )}
    </PageWrapper>
  )
}
