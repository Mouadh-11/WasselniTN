// src/pages/CreatePostPage.jsx
import { useNavigate } from 'react-router-dom'
import { PageWrapper } from '../components/layout/PageWrapper'
import PostForm from '../components/posts/PostForm'
import { postsApi } from '../api/posts.api'
import { useState } from 'react'
import styles from './CreateEditPostPage.module.css'

export default function CreatePostPage() {
  const navigate = useNavigate()
  const [loading, setLoading] = useState(false)

  async function handleSubmit(data) {
    setLoading(true)
    try {
      const post = await postsApi.create(data)
      navigate(`/posts/${post.id}`)
    } catch (e) {
      const apiMsg = e.response?.data?.message
      const fieldErrors = e.response?.data?.errors
      const details = fieldErrors && typeof fieldErrors === 'object'
        ? Object.values(fieldErrors).join('\n')
        : ''
      alert(details || apiMsg || 'Erreur lors de la publication')
    } finally {
      setLoading(false)
    }
  }

  return (
    <PageWrapper title="Publier un trajet">
      <div className={styles.header}>
        <h1>Publier une annonce</h1>
        <p>Proposez ou recherchez un trajet partagé.</p>
      </div>
      <PostForm onSubmit={handleSubmit} loading={loading} />
    </PageWrapper>
  )
}
