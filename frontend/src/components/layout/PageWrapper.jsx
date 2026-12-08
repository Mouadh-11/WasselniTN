// src/components/layout/PageWrapper.jsx
import { useEffect } from 'react'
import styles from './PageWrapper.module.css'

export function PageWrapper({ children, title, wide = false }) {
  useEffect(() => {
    if (title) document.title = `${title} — Covoiturage`
  }, [title])

  return (
    <main className={`${styles.main} ${wide ? styles.wide : ''} page-enter`}>
      {children}
    </main>
  )
}
