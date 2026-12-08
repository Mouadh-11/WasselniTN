import { BrowserRouter, Routes, Route } from 'react-router-dom'
import { useEffect } from 'react'
import { useThemeStore } from './store/stores'
import Navbar from './components/layout/Navbar'
import { ProtectedRoute, GuestRoute } from './components/layout/ProtectedRoute'
import ErrorBoundary from './components/ui/ErrorBoundary'

// Direct imports — no lazy loading (eliminates Suspense as a failure point)
import HomePage         from './pages/HomePage'
import BrowsePage       from './pages/BrowsePage'
import PostDetailPage   from './pages/PostDetailPage'
import CreatePostPage   from './pages/CreatePostPage'
import EditPostPage     from './pages/EditPostPage'
import ProfilePage      from './pages/ProfilePage'
import EditProfilePage  from './pages/EditProfilePage'
import LoginPage        from './pages/LoginPage'
import RegisterPage     from './pages/RegisterPage'
import NotFoundPage        from './pages/NotFoundPage'
import MyReservationsPage from './pages/MyReservationsPage'

export default function App() {
  const theme = useThemeStore(s => s.theme)

  useEffect(() => {
    document.documentElement.setAttribute('data-theme', theme)
  }, [theme])

  return (
    <BrowserRouter>
      <ErrorBoundary>
        <Navbar />
      </ErrorBoundary>
      <ErrorBoundary>
        <Routes>
          <Route path="/"                element={<HomePage />} />
          <Route path="/browse"          element={<BrowsePage />} />
          <Route path="/posts/:id"       element={<PostDetailPage />} />
          <Route path="/profile/:userId" element={<ProfilePage />} />

          <Route element={<ProtectedRoute />}>
            <Route path="/posts/new"                element={<CreatePostPage />} />
            <Route path="/posts/:id/edit"           element={<EditPostPage />} />
            <Route path="/profile/edit"             element={<EditProfilePage />} />
            <Route path="/reservations"             element={<MyReservationsPage />} />
          </Route>

          <Route element={<GuestRoute />}>
            <Route path="/login"    element={<LoginPage />} />
            <Route path="/register" element={<RegisterPage />} />
          </Route>

          <Route path="*" element={<NotFoundPage />} />
        </Routes>
      </ErrorBoundary>
    </BrowserRouter>
  )
}
