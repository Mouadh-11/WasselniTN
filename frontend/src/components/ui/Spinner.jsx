import styles from './Spinner.module.css'
export default function Spinner({ size = 'md', centered = false }) {
  return (
    <div className={centered ? styles.centered : ''}>
      <div className={`${styles.spinner} ${styles[size]}`} role="status" aria-label="Chargement" />
    </div>
  )
}
