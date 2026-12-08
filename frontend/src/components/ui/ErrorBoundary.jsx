import { Component } from 'react'
import styles from './ErrorBoundary.module.css'

export default class ErrorBoundary extends Component {
  constructor(props) {
    super(props)
    this.state = { hasError: false, error: null }
  }

  static getDerivedStateFromError(error) {
    return { hasError: true, error }
  }

  componentDidCatch(error, info) {
    console.error('[ErrorBoundary]', error, info.componentStack)
  }

  render() {
    if (this.state.hasError) {
      return (
        <div className={styles.wrap}>
          <div className={styles.card}>
            <span className={styles.icon}>⚠️</span>
            <h2>Quelque chose s&apos;est mal passé</h2>
            <p>Une erreur inattendue est survenue sur cette page.</p>
            <pre className={styles.detail}>
              {this.state.error?.message ?? 'Erreur inconnue'}
            </pre>
            <button
              className={styles.retry}
              onClick={() => {
                this.setState({ hasError: false, error: null })
                window.location.href = '/'
              }}
            >
              Retour à l&apos;accueil
            </button>
          </div>
        </div>
      )
    }
    return this.props.children
  }
}
