import axios from 'axios'
import { useAuthStore } from '../store/stores'

const api = axios.create({
  baseURL: '/api',
  headers: { 'Content-Type': 'application/json' },
  withCredentials: true,
  timeout: 10000,
})

// Attach JWT to every request
api.interceptors.request.use((config) => {
  const token = useAuthStore.getState().token
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

// Handle responses and errors globally
api.interceptors.response.use(
  (res) => res,
  (err) => {
    if (err.response?.status === 401) {
      useAuthStore.getState().logout()
      if (!window.location.pathname.includes('/login')) {
        window.location.href = '/login'
      }
    }
    // Network error (backend offline) — rethrow with a clear message
    if (!err.response) {
      const networkErr = new Error('Serveur indisponible. Vérifiez que le backend est démarré.')
      networkErr.isNetworkError = true
      return Promise.reject(networkErr)
    }
    return Promise.reject(err)
  }
)

export default api
