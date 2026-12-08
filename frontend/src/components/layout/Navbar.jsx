import { useRef, useState, useCallback, useEffect } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuthStore, useThemeStore } from '../../store/stores'
import { reservationsApi } from '../../api/reservations.api'
import Avatar from '../ui/Avatar'
import styles from './Navbar.module.css'

export default function Navbar() {
  const { user, isAuthenticated, logout } = useAuthStore()
  const { theme, toggle } = useThemeStore()
  const navigate = useNavigate()

  const [menuOpen,      setMenuOpen]      = useState(false)
  const [mobileOpen,    setMobileOpen]    = useState(false)
  const [origin,        setOrigin]        = useState('')
  const [dest,          setDest]          = useState('')
  const [toast,         setToast]         = useState(null)    // { msg, id }
  const [pendingCount,  setPendingCount]  = useState(0)       // réservations PENDING conducteur

  const menuRef    = useRef(null)
  const toastTimer = useRef(null)

  const handleConfirm = useCallback(async (reservationId) => {
    if (!reservationId) return
    try {
      await reservationsApi.confirm(reservationId)
      setToast({ msg: '✅ Réservation confirmée !', action: null, autoDismiss: true, id: Date.now() })
      clearTimeout(toastTimer.current)
      toastTimer.current = setTimeout(() => setToast(null), 4000)
      // Décrémenter le badge
      setPendingCount(c => Math.max(0, c - 1))
    } catch {
      setToast({ msg: '❌ Impossible de confirmer', action: null, autoDismiss: true, id: Date.now() })
      clearTimeout(toastTimer.current)
      toastTimer.current = setTimeout(() => setToast(null), 4000)
    }
  }, [])

  // Pas de WebSocket dans l'architecture microservices : on interroge Booking toutes les 20 s
  useEffect(() => {
    if (!isAuthenticated) return
    const timer = setInterval(() => {
      reservationsApi.driverPendingCount().then(c => setPendingCount(Number(c))).catch(() => {})
    }, 20000)
    return () => clearInterval(timer)
  }, [isAuthenticated])

  // Charger le nombre de réservations PENDING (badge conducteur)
  useEffect(() => {
    if (!isAuthenticated) return
    reservationsApi.driverPendingCount()
      .then(count => setPendingCount(Number(count)))
      .catch(() => {})
  }, [isAuthenticated])

  // Rafraîchir le badge après confirmation d'une réservation via toast
  const refreshPendingCount = useCallback(() => {
    reservationsApi.driverPendingCount()
      .then(count => setPendingCount(Number(count)))
      .catch(() => {})
  }, [])

  // Close dropdown on outside click
  function onMenuBlur(e) {
    if (menuRef.current && !menuRef.current.contains(e.relatedTarget)) {
      setMenuOpen(false)
    }
  }

  function handleSearch(e) {
    e.preventDefault()
    const q = new URLSearchParams()
    if (origin) q.set('origin', origin)
    if (dest)   q.set('destination', dest)
    navigate('/browse?' + q.toString())
    setMobileOpen(false)
  }

  function handleSignOut() {
    logout()
    setMenuOpen(false)
    navigate('/')
  }

  return (
    <header className={styles.header}>
      {/* Toast de notification temps réel */}
      {toast && (
        <div key={toast.id} className={styles.notifToast}>
          <span className={styles.toastMsg}>{toast.msg}</span>
          <div className={styles.toastActions}>
            {toast.action === 'confirm' && (
              <button
                className={styles.toastConfirmBtn}
                onClick={() => handleConfirm(toast.reservationId)}
              >
                ✓ Confirmer
              </button>
            )}
            <button className={styles.toastCloseBtn} onClick={() => setToast(null)}>✕</button>
          </div>
        </div>
      )}

      <nav className={styles.nav}>
        {/* Brand */}
        <Link to="/" className={styles.brand}>Covoiturage</Link>

        {/* Search — desktop */}
        <form className={styles.search} onSubmit={handleSearch}>
          <input
            className={styles.searchInput}
            placeholder="Départ..."
            value={origin}
            onChange={e => setOrigin(e.target.value)}
            aria-label="Ville de départ"
          />
          <span className={styles.searchArrow} aria-hidden="true">→</span>
          <input
            className={styles.searchInput}
            placeholder="Arrivée..."
            value={dest}
            onChange={e => setDest(e.target.value)}
            aria-label="Ville d'arrivée"
          />
          <button type="submit" className={styles.searchBtn} aria-label="Rechercher">
            <svg width="14" height="14" viewBox="0 0 20 20" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round">
              <circle cx="9" cy="9" r="6"/><path d="M15 15l3 3"/>
            </svg>
          </button>
        </form>

        {/* Right side */}
        <div className={styles.actions}>
          {/* Theme toggle */}
          <button
            className={styles.iconBtn}
            onClick={toggle}
            aria-label={theme === 'light' ? 'Mode sombre' : 'Mode clair'}
          >
            {theme === 'light' ? '🌙' : '☀️'}
          </button>

          {isAuthenticated ? (
            <>
              {/* Notifications */}
              <Link to="/reservations" className={styles.iconBtn} aria-label="Réservations">
                🔔
                {pendingCount > 0 && (
                  <span className={styles.badge}>{pendingCount > 9 ? '9+' : pendingCount}</span>
                )}
              </Link>

              {/* Publish */}
              <Link to="/posts/new" className={styles.postBtn}>Publier</Link>

              {/* Avatar menu */}
              <div ref={menuRef} className={styles.avatarWrap} onBlur={onMenuBlur}>
                <button
                  className={styles.avatarBtn}
                  onClick={() => setMenuOpen(v => !v)}
                  aria-expanded={menuOpen}
                  aria-label="Menu utilisateur"
                >
                  <Avatar user={user} size="sm" />
                </button>
                {menuOpen && (
                  <div className={styles.dropdown} role="menu">
                    <div className={styles.dropdownHeader}>
                      <p className={styles.dropdownName}>{user?.firstName} {user?.lastName}</p>
                      <p className={styles.dropdownEmail}>{user?.email}</p>
                    </div>
                    <div className={styles.dropdownDivider} />
                    {[
                      { to: '/profile/' + user?.id, label: 'Mon profil'        },
                      { to: '/reservations',         label: '🎟️ Mes réservations', badge: pendingCount },
                      { to: '/posts/new',            label: 'Publier un trajet' },
                      { to: '/profile/edit',         label: 'Paramètres'        },
                    ].map(item => (
                      <Link
                        key={item.to}
                        to={item.to}
                        className={styles.dropdownItem}
                        role="menuitem"
                        onClick={() => setMenuOpen(false)}
                      >
                        <span className={styles.dropdownItemInner}>
                          {item.label}
                          {item.badge > 0 && (
                            <span className={styles.pendingBadge}>{item.badge}</span>
                          )}
                        </span>
                      </Link>
                    ))}
                    <div className={styles.dropdownDivider} />
                    <button
                      className={styles.dropdownItem + ' ' + styles.signOut}
                      onClick={handleSignOut}
                      role="menuitem"
                    >
                      Se déconnecter
                    </button>
                  </div>
                )}
              </div>
            </>
          ) : (
            <div className={styles.authLinks}>
              <Link to="/login"    className={styles.loginLink}>Connexion</Link>
              <Link to="/register" className={styles.registerBtn}>S'inscrire</Link>
            </div>
          )}

          {/* Hamburger */}
          <button
            className={styles.hamburger}
            onClick={() => setMobileOpen(v => !v)}
            aria-label="Menu"
            aria-expanded={mobileOpen}
          >
            <span /><span /><span />
          </button>
        </div>
      </nav>

      {/* Mobile panel */}
      {mobileOpen && (
        <div className={styles.mobilePanel}>
          <form className={styles.mobileSearch} onSubmit={handleSearch}>
            <input className={styles.mobileInput} placeholder="Départ..."  value={origin} onChange={e => setOrigin(e.target.value)} />
            <input className={styles.mobileInput} placeholder="Arrivée..." value={dest}   onChange={e => setDest(e.target.value)} />
            <button type="submit" className={styles.mobileSearchBtn}>Rechercher</button>
          </form>
          <nav className={styles.mobileNav}>
            <Link to="/browse" onClick={() => setMobileOpen(false)}>Parcourir les trajets</Link>
            {isAuthenticated ? (
              <>
                <Link to="/reservations" onClick={() => setMobileOpen(false)}>Mes réservations</Link>
                <Link to="/posts/new"    onClick={() => setMobileOpen(false)}>Publier un trajet</Link>
                <button onClick={handleSignOut} className={styles.mobileSignOut}>Se déconnecter</button>
              </>
            ) : (
              <>
                <Link to="/login"    onClick={() => setMobileOpen(false)}>Connexion</Link>
                <Link to="/register" onClick={() => setMobileOpen(false)}>S'inscrire</Link>
              </>
            )}
          </nav>
        </div>
      )}
    </header>
  )
}
