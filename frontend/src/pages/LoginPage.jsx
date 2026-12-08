import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { authApi } from '../api/auth.api'
import { useAuthStore } from '../store/stores'
import Input from '../components/ui/Input'
import Button from '../components/ui/Button'
import styles from './AuthPages.module.css'

const loginSchema = z.object({
  email:    z.string().email('Email invalide'),
  password: z.string().min(1, 'Mot de passe requis'),
})

export default function LoginPage() {
  const { login } = useAuthStore()
  const navigate  = useNavigate()
  const [serverError, setServerError] = useState('')

  const { register, handleSubmit, formState: { errors, isSubmitting } } = useForm({
    resolver: zodResolver(loginSchema),
  })

  async function onSubmit(data) {
    setServerError('')
    try {
      const res = await authApi.login(data)
      login(res.accessToken, res.user)
      navigate('/')
    } catch (e) {
      const fieldErrors = e?.response?.data?.errors
      const firstFieldError = fieldErrors && typeof fieldErrors === 'object'
        ? Object.values(fieldErrors)[0]
        : null
      setServerError(
        e?.response?.data?.message
        ?? firstFieldError
        ?? e?.message
        ?? 'Identifiants incorrects'
      )
    }
  }

  return (
    <div className={styles.page}>
      {/* Decorative panel */}
      <aside className={styles.panel} aria-hidden="true">
        <div className={styles.panelContent}>
          <h2 className={styles.panelQuote}>
            "Chaque trajet partagé est un geste pour la planète."
          </h2>
          <div className={styles.panelDecor}>
            {Array.from({ length: 6 }).map((_, i) => (
              <div key={i} className={styles.dot} style={{ animationDelay: `${i * 0.3}s` }} />
            ))}
          </div>
        </div>
      </aside>

      {/* Form panel */}
      <main className={styles.formPanel}>
        <div className={styles.formWrap}>
          <Link to="/" className={styles.brand}>Covoiturage</Link>

          <div className={styles.formHeader}>
            <h1>Bon retour</h1>
            <p>Connectez-vous pour continuer vos trajets.</p>
          </div>

          {serverError && (
            <div className={styles.serverError} role="alert">{serverError}</div>
          )}

          <form className={styles.form} onSubmit={handleSubmit(onSubmit)} noValidate>
            <Input
              label="Adresse email"
              type="email"
              autoComplete="email"
              {...register('email')}
              error={errors.email?.message}
            />
            <Input
              label="Mot de passe"
              type="password"
              autoComplete="current-password"
              {...register('password')}
              error={errors.password?.message}
            />
            <Button type="submit" variant="solid" size="md" loading={isSubmitting} style={{ width: '100%' }}>
              Se connecter
            </Button>
          </form>

          <p className={styles.switchText}>
            Pas encore de compte ?{' '}
            <Link to="/register" className={styles.switchLink}>S'inscrire</Link>
          </p>
        </div>
      </main>
    </div>
  )
}
