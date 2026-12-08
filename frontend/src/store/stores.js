import { create } from 'zustand'
import { persist } from 'zustand/middleware'

// ── Auth Store (persisted to localStorage) ───────────────────────
export const useAuthStore = create(
  persist(
    (set) => ({
      user:            null,
      token:           null,
      isAuthenticated: false,
      login:       (token, user) => set({ token, user, isAuthenticated: true }),
      logout:      ()            => set({ token: null, user: null, isAuthenticated: false }),
      updateUser:  (partial)     => set(s => ({ user: s.user ? { ...s.user, ...partial } : null })),
    }),
    {
      name: 'cov-auth',
      partialize: s => ({ token: s.token, user: s.user, isAuthenticated: s.isAuthenticated }),
    }
  )
)

// ── Theme Store (persisted to localStorage) ───────────────────────
export const useThemeStore = create(
  persist(
    (set, get) => ({
      theme: 'light',
      toggle: () => {
        const next = get().theme === 'light' ? 'dark' : 'light'
        document.documentElement.setAttribute('data-theme', next)
        set({ theme: next })
      },
    }),
    { name: 'cov-theme' }
  )
)

// ── Notification Store (in-memory only) ──────────────────────────
export const useNotificationStore = create(set => ({
  unreadCount: 0,
  increment:   () => set(s => ({ unreadCount: s.unreadCount + 1 })),
  reset:       () => set({ unreadCount: 0 }),
  setCount:    n  => set({ unreadCount: n }),
}))
