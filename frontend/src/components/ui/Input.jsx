import { forwardRef, useState } from 'react'
import styles from './Input.module.css'

const Input = forwardRef(function Input(
  { label, error, type = 'text', className = '', suffix, ...rest },
  ref
) {
  const [showPwd, setShowPwd] = useState(false)
  const isPassword = type === 'password'
  const inputType  = isPassword ? (showPwd ? 'text' : 'password') : type

  return (
    <div className={`${styles.wrapper} ${error ? styles.hasError : ''} ${className}`}>
      <div className={styles.field}>
        <input
          ref={ref}
          type={inputType}
          className={styles.input}
          placeholder=" "
          {...rest}
        />
        {label && <label className={styles.label}>{label}</label>}

        {isPassword && (
          <button
            type="button"
            className={styles.toggle}
            onClick={() => setShowPwd(v => !v)}
            aria-label={showPwd ? 'Masquer le mot de passe' : 'Afficher le mot de passe'}
          >
            {showPwd ? '🙈' : '👁'}
          </button>
        )}

        {suffix && !isPassword && (
          <span className={styles.suffix}>{suffix}</span>
        )}
      </div>
      {error && <span className={styles.error} role="alert">{error}</span>}
    </div>
  )
})

export default Input
