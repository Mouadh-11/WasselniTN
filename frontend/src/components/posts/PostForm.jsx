import { Controller, useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import Button from '../ui/Button'
import Input from '../ui/Input'
import styles from './PostForm.module.css'

const schema = z.object({
  type:           z.enum(['OFFER']).default('OFFER'),
  origin:         z.string().min(2, 'Ville de depart requise'),
  destination:    z.string().min(2, "Ville d'arrivee requise"),
  departureDate:  z.string().min(1, 'Date requise'),
  departureTime:  z.string().optional(),
  seatsAvailable: z.coerce.number({ invalid_type_error: 'Nombre de places requis' }).min(1, 'Au moins 1 place').max(8, '8 places maximum'),
  price:          z.coerce.number().min(0).optional().nullable(),
  description:    z.string().max(1000).optional(),
})

const TYPE_OPTIONS = [
  { value: 'OFFER',   icon: '🚗', label: "J'ai une voiture",     sub: 'Je propose un trajet'    },
]

export default function PostForm({ defaultValues, onSubmit, loading }) {
  const { register, handleSubmit, watch, control, formState: { errors } } = useForm({
    resolver: zodResolver(schema),
    defaultValues: defaultValues ?? { type: 'OFFER' },
    shouldUnregister: true, // efface les champs cachés (ex: seatsAvailable quand REQUEST)
  })

  const type = watch('type')

  function submit(data) {
    onSubmit({
      ...data,
      seatsAvailable: type === 'OFFER' ? data.seatsAvailable : null,
      price: data.price ?? 0,
    })
  }

  return (
    <form onSubmit={handleSubmit(submit)} className={styles.form} noValidate>
      <div className={styles.typeRow}>
        <Controller name="type" control={control} render={({ field }) => (
          <>
            {TYPE_OPTIONS.map(opt => (
              <button
                key={opt.value}
                type="button"
                className={`${styles.typeCard} ${field.value === opt.value ? styles.typeCardActive : ''}`}
                onClick={() => field.onChange(opt.value)}
              >
                <span className={styles.typeIcon}>{opt.icon}</span>
                <span className={styles.typeLabel}>{opt.label}</span>
                <span className={styles.typeSub}>{opt.sub}</span>
              </button>
            ))}
          </>
        )} />
        {errors.type && <span className={styles.fieldError}>{errors.type.message}</span>}
      </div>

      <div className={styles.grid}>
        <div className={styles.col}>
          <fieldset className={styles.section}>
            <legend className={styles.legend}>Itineraire</legend>
            <div className={styles.routeInputs}>
              <div className={styles.routeIcon}>📍</div>
              <Input label="Ville de depart" {...register('origin')} error={errors.origin?.message} />
              <div className={styles.routeDivider} />
              <div className={styles.routeIcon}>🏁</div>
              <Input label="Ville d'arrivee" {...register('destination')} error={errors.destination?.message} />
            </div>
            <div className={styles.row}>
              <Input label="Date de depart" type="date" {...register('departureDate')} error={errors.departureDate?.message} />
              <Input label="Heure (optionnel)" type="time" {...register('departureTime')} />
            </div>
          </fieldset>

          {type === 'OFFER' && (
            <fieldset className={styles.section}>
              <legend className={styles.legend}>Details du trajet</legend>
              <div className={styles.row}>
                <Input label="Places disponibles" type="number" min="1" max="8" {...register('seatsAvailable')} error={errors.seatsAvailable?.message} />
                <Input label="Prix par personne (DT)" type="number" min="0" step="0.5" {...register('price')} error={errors.price?.message} />
              </div>
            </fieldset>
          )}

          <fieldset className={styles.section}>
            <legend className={styles.legend}>Description</legend>
            <textarea
              className={styles.textarea}
              placeholder="Informations supplementaires, bagages acceptes, animaux..."
              maxLength={1000}
              {...register('description')}
            />
            {errors.description && <span className={styles.fieldError}>{errors.description.message}</span>}
          </fieldset>
        </div>

        <div className={styles.col}>
          <div className={styles.preview}>
            <h3 className={styles.previewTitle}>Apercu de l&apos;annonce</h3>
            <PreviewCard watch={watch} type={type} />
          </div>
        </div>
      </div>

      <div className={styles.actions}>
        <Button type="submit" variant="solid" size="md" loading={loading}>
          {defaultValues ? 'Mettre a jour' : "Publier l'annonce"}
        </Button>
      </div>
    </form>
  )
}

function PreviewCard({ watch, type }) {
  const origin      = watch('origin')      || 'Ville de depart'
  const destination = watch('destination') || "Ville d'arrivee"
  const date        = watch('departureDate')
  const seats       = watch('seatsAvailable')
  const price       = watch('price')

  const formattedDate = date
    ? new Date(date + 'T00:00:00').toLocaleDateString('fr-FR', { weekday: 'long', day: 'numeric', month: 'long' })
    : null

  return (
    <div className={styles.previewCard} data-type={type?.toLowerCase()}>
      <div className={styles.previewBar} />
      <div className={styles.previewBody}>
        <span className={`${styles.previewTag} ${type === 'OFFER' ? styles.offer : styles.request}`}>
          {type === 'OFFER' ? '🚗 Offre' : '🙋 Demande'}
        </span>
        <div className={styles.previewRoute}>
          <span>{origin}</span>
          <span className={styles.previewArrow}>{'->'}</span>
          <span>{destination}</span>
        </div>
        {formattedDate && <p className={styles.previewMeta}>{formattedDate}</p>}
        <div className={styles.previewFooter}>
          {type === 'OFFER' && seats && (
            <span className={styles.previewSeats}>{seats} place{seats > 1 ? 's' : ''}</span>
          )}
          <span className={styles.previewPrice}>
            {price && Number(price) > 0 ? `${price} DT` : 'Gratuit'}
          </span>
        </div>
      </div>
    </div>
  )
}
