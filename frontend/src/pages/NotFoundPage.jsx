import { Link } from 'react-router-dom'
import { PageWrapper } from '../components/layout/PageWrapper'
import styles from './NotFoundPage.module.css'

export default function NotFoundPage() {
  return (
    <PageWrapper title="Page introuvable">
      <div className={styles.wrap}>
        <span className={styles.code}>404</span>
        <h1>Page introuvable</h1>
        <p>Cette page n'existe pas ou a été déplacée.</p>
        <Link to="/" className={styles.homeLink}>← Retour à l'accueil</Link>
      </div>
    </PageWrapper>
  )
}
