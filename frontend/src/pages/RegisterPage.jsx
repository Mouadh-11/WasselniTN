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

const schema = z.object({
  firstName: z.string().min(2, 'Prénom requis'),
  lastName:  z.string().min(2, 'Nom requis'),
  email:     z.string().email('Email invalide'),
  password:  z.string().min(8, '8 caractères minimum'),
  phone:     z.string().optional(),
})

export default function RegisterPage() {
  const { login } = useAuthStore()
  const navigate  = useNavigate()
  const [serverError, setServerError] = useState('')

  const { register, handleSubmit, watch, formState: { errors, isSubmitting } } = useForm({
    resolver: zodResolver(schema),
  })

  const password = watch('password', '')
  const strength = !password ? 0 : password.length < 8 ? 1 : password.length < 12 ? 2 : 3

  async function onSubmit(data) {
    setServerError('')
    try {
      const res = await authApi.register(data)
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
        ?? 'Erreur lors de l\'inscription'
      )
    }
  }

  return (
    <div className={styles.page}>
      <aside className={styles.panel} aria-hidden="true">
        <div className={styles.panelContent}>
          <h2 className={styles.panelQuote}>
            "Rejoignez une communauté de voyageurs solidaires."
          </h2>
          <div className={styles.panelDecor}>
            {Array.from({ length: 6 }).map((_, i) => (
              <div key={i} className={styles.dot} style={{ animationDelay: `${i * 0.3}s` }} />
            ))}
          </div>
        </div>
      </aside>

      <main className={styles.formPanel}>
        <div className={styles.formWrap}>
          <Link to="/" className={styles.brand}>Covoiturage</Link>

          <div className={styles.formHeader}>
            <h1>Créer un compte</h1>
            <p>Rejoignez la communauté et commencez à partager vos trajets.</p>
          </div>

          {serverError && (
            <div className={styles.serverError} role="alert">{serverError}</div>
          )}

          <form className={styles.form} onSubmit={handleSubmit(onSubmit)} noValidate>
            <div className={styles.nameRow}>
              <Input label="Prénom" autoComplete="given-name"  {...register('firstName')} error={errors.firstName?.message} />
              <Input label="Nom"    autoComplete="family-name" {...register('lastName')}  error={errors.lastName?.message} />
            </div>
            <Input label="Adresse email" type="email" autoComplete="email" {...register('email')} error={errors.email?.message} />
            <Input label="Téléphone (optionnel)" type="tel" autoComplete="tel" {...register('phone')} />

            <div>
              <Input
                label="Mot de passe"
                type="password"
                autoComplete="new-password"
                {...register('password')}
                error={errors.password?.message}
              />
              {password && (
                <div className={styles.strengthBar}>
                  {[1, 2, 3].map(n => (
                    <div
                      key={n}
                      className={`${styles.strengthSegment} ${n <= strength ? styles[`strength${strength}`] : ''}`}
                    />
                  ))}
                  <span className={styles.strengthLabel}>
                    {['', 'Faible', 'Correct', 'Fort'][strength]}
                  </span>
                </div>
              )}
            </div>

            <Button type="submit" variant="solid" size="md" loading={isSubmitting} style={{ width: '100%' }}>
              Créer mon compte
            </Button>
          </form>

          <p className={styles.switchText}>
            Déjà un compte ?{' '}
            <Link to="/login" className={styles.switchLink}>Se connecter</Link>
          </p>
        </div>
      </main>
    </div>
  )
}
