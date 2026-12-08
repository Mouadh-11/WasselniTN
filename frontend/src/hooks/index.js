import { useCallback, useEffect, useRef, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuthStore, useNotificationStore } from '../store/stores'
import { postsApi } from '../api/posts.api'

export function useAuth() {
  const store = useAuthStore()
  const navigate = useNavigate()
  const signOut = useCallback(() => { store.logout(); navigate('/') }, [store, navigate])
  return { ...store, signOut }
}

export function useDebounce(value, delay = 300) {
  const [debounced, setDebounced] = useState(value)
  useEffect(() => {
    const t = setTimeout(() => setDebounced(value), delay)
    return () => clearTimeout(t)
  }, [value, delay])
  return debounced
}

export function usePosts(filters = {}) {
  const [posts,         setPosts]         = useState([])
  const [totalPages,    setTotalPages]    = useState(0)
  const [totalElements, setTotalElements] = useState(0)
  const [loading,       setLoading]       = useState(false)
  const [error,         setError]         = useState(null)
  const key = JSON.stringify(filters)

  useEffect(() => {
    let active = true
    setLoading(true)
    setError(null)
    postsApi.getAll(filters)
      .then(data => {
        if (!active) return
        setPosts(data.content ?? [])
        setTotalPages(data.totalPages ?? 0)
        setTotalElements(data.totalElements ?? 0)
      })
      .catch(e => { if (active) setError(e) })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [key]) // eslint-disable-line

  return { posts, totalPages, totalElements, loading, error }
}

export function useClickOutside(ref, callback) {
  const cb = useRef(callback)
  cb.current = callback
  useEffect(() => {
    const fn = e => { if (ref.current && !ref.current.contains(e.target)) cb.current() }
    document.addEventListener('mousedown', fn)
    return () => document.removeEventListener('mousedown', fn)
  }, [ref])
}
