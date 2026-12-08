import { useEffect, useRef, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useForm } from 'react-hook-form'
import { PageWrapper } from '../components/layout/PageWrapper'
import Avatar from '../components/ui/Avatar'
import Button from '../components/ui/Button'
import Input from '../components/ui/Input'
import { usersApi } from '../api/users.api'
import { useAuthStore } from '../store/stores'
import styles from './EditProfilePage.module.css'

export default function EditProfilePage() {
  const { user, updateUser } = useAuthStore()
  const navigate = useNavigate()
  const fileRef  = useRef(null)

  const [avatar,         setAvatar]         = useState(null)
  const [avatarPreview,  setAvatarPreview]  = useState(user?.avatarUrl ?? null)
  const [savingProfile,  setSavingProfile]  = useState(false)
  const [savingVehicle,  setSavingVehicle]  = useState(false)
  const [profileMsg,     setProfileMsg]     = useState('')
  const [vehicleMsg,     setVehicleMsg]     = useState('')

  const { register: regProfile, handleSubmit: handleProfile, reset: resetProfile } = useForm({
    defaultValues: {
      firstName: user?.firstName ?? '',
      lastName:  user?.lastName  ?? '',
      phone:     user?.phone     ?? '',
      bio:       user?.bio       ?? '',
    },
  })

  const { register: regVehicle, handleSubmit: handleVehicle, reset: resetVehicle } = useForm({
    defaultValues: {
      brand:        user?.vehicle?.brand        ?? '',
      model:        user?.vehicle?.model        ?? '',
      color:        user?.vehicle?.color        ?? '',
      licensePlate: user?.vehicle?.licensePlate ?? '',
      seats:        user?.vehicle?.seats        ?? 4,
    },
  })

  function handleAvatarChange(e) {
    const file = e.target.files?.[0]
    if (!file) return
    setAvatar(file)
    setAvatarPreview(URL.createObjectURL(file))
  }

  async function submitProfile(data) {
    setSavingProfile(true)
    setProfileMsg('')
    try {
      const form = new FormData()
      const blob = new Blob([JSON.stringify(data)], { type: 'application/json' })
      form.append('data', blob)
      if (avatar) form.append('avatar', avatar)
      const updated = await usersApi.updateProfile(form)
      updateUser(updated)
      setProfileMsg('Profil mis à jour ✓')
    } catch (e) {
      setProfileMsg(e.response?.data?.message ?? 'Erreur')
    } finally {
      setSavingProfile(false)
    }
  }

  async function submitVehicle(data) {
    setSavingVehicle(true)
    setVehicleMsg('')
    try {
      const updated = await usersApi.updateVehicle({ ...data, seats: Number(data.seats) })
      updateUser(updated)
      setVehicleMsg('Véhicule mis à jour ✓')
    } catch (e) {
      setVehicleMsg(e.response?.data?.message ?? 'Erreur')
    } finally {
      setSavingVehicle(false)
    }
  }

  return (
    <PageWrapper title="Modifier le profil">
      <div className={styles.page}>
        <h1>Paramètres du profil</h1>

        {/* Profile section */}
        <section className={styles.section}>
          <h2 className={styles.sectionTitle}>Informations personnelles</h2>

          <div className={styles.avatarRow}>
            <div className={styles.avatarPreview}>
              {avatarPreview
                ? <img src={avatarPreview} alt="Aperçu avatar" className={styles.avatarImg} />
                : <Avatar user={user} size="xl" />
              }
            </div>
            <div className={styles.avatarActions}>
              <input
                ref={fileRef}
                type="file"
                accept="image/*"
                className={styles.fileInput}
                onChange={handleAvatarChange}
                aria-label="Choisir une photo"
              />
              <Button variant="outline" size="sm" onClick={() => fileRef.current?.click()}>
                Changer la photo
              </Button>
              <p className={styles.avatarHint}>JPG, PNG — max 5 Mo</p>
            </div>
          </div>

          <form onSubmit={handleProfile(submitProfile)} className={styles.form} noValidate>
            <div className={styles.row}>
              <Input label="Prénom"     {...regProfile('firstName')} />
              <Input label="Nom"        {...regProfile('lastName')}  />
            </div>
            <Input label="Téléphone"  {...regProfile('phone')} />
            <div className={styles.textareaWrap}>
              <label className={styles.textareaLabel}>Bio</label>
              <textarea
                className={styles.textarea}
                placeholder="Parlez un peu de vous..."
                maxLength={500}
                {...regProfile('bio')}
              />
            </div>

            <div className={styles.actions}>
              <Button type="submit" variant="solid" size="md" loading={savingProfile}>Enregistrer</Button>
              {profileMsg && <span className={styles.successMsg}>{profileMsg}</span>}
            </div>
          </form>
        </section>

        {/* Vehicle section */}
        <section className={styles.section}>
          <h2 className={styles.sectionTitle}>Mon véhicule</h2>
          <p className={styles.sectionSub}>
            Ajoutez votre véhicule pour proposer des trajets en tant que conducteur.
          </p>

          <form onSubmit={handleVehicle(submitVehicle)} className={styles.form} noValidate>
            <div className={styles.row}>
              <Input label="Marque" {...regVehicle('brand')} />
              <Input label="Modèle" {...regVehicle('model')} />
            </div>
            <div className={styles.row}>
              <Input label="Couleur"      {...regVehicle('color')} />
              <Input label="Immatriculation" {...regVehicle('licensePlate')} />
            </div>
            <Input
              label="Nombre de places"
              type="number"
              min="1" max="9"
              {...regVehicle('seats')}
            />

            <div className={styles.actions}>
              <Button type="submit" variant="solid" size="md" loading={savingVehicle}>
                {user?.hasVehicle ? 'Mettre à jour' : 'Ajouter le véhicule'}
              </Button>
              {vehicleMsg && <span className={styles.successMsg}>{vehicleMsg}</span>}
            </div>
          </form>
        </section>

        {/* Danger zone */}
        <div className={styles.backRow}>
          <Button variant="ghost" onClick={() => navigate(`/profile/${user?.id}`)}>
            ← Retour au profil
          </Button>
        </div>
      </div>
    </PageWrapper>
  )
}
