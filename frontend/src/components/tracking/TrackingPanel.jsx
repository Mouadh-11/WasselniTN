import { useCallback, useEffect, useState } from 'react'
import { trackingApi } from '../../api/tracking.api'
import Button from '../ui/Button'

const boxStyle = {
  marginTop: 'var(--space-4)',
  padding: 'var(--space-4)',
  border: '1px solid var(--color-border)',
  borderRadius: '12px',
}
const rowStyle = { display: 'flex', gap: '8px', marginTop: '8px', flexWrap: 'wrap' }
const inputStyle = {
  flex: 1, minWidth: 0, padding: '6px 8px', borderRadius: '8px',
  border: '1px solid var(--color-border)', background: 'transparent', color: 'inherit',
}

function hhmm(iso) {
  if (!iso) return '—'
  return new Date(iso).toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit' })
}

/**
 * Suivi du trajet (Tracking Service). Le conducteur demarre, envoie sa position et termine ;
 * les passagers confirmes voient l'heure d'arrivee estimee et le retard eventuel.
 */
export default function TrackingPanel({ trip, isDriver, isPassengerConfirmed, onStatusChange }) {
  const [tracking, setTracking] = useState(null)
  const [busy,     setBusy]     = useState(false)
  const [error,    setError]    = useState(null)
  const [lat,      setLat]      = useState('')
  const [lng,      setLng]      = useState('')

  const inProgress = trip.status === 'IN_PROGRESS'
  const canStart   = isDriver && (trip.status === 'ACTIVE' || trip.status === 'FULL')

  const refresh = useCallback(() => {
    trackingApi.get(trip.id).then(setTracking).catch(() => setTracking(null))
  }, [trip.id])

  useEffect(() => {
    if (!inProgress) { setTracking(null); return }
    refresh()
    const timer = setInterval(refresh, 10000)
    return () => clearInterval(timer)
  }, [inProgress, refresh])

  async function run(action) {
    setBusy(true)
    setError(null)
    try { await action() }
    catch (e) { setError(e?.response?.data?.message ?? e?.message ?? 'Action impossible.') }
    finally { setBusy(false) }
  }

  const start  = () => run(async () => { setTracking(await trackingApi.start(trip.id)); onStatusChange('IN_PROGRESS') })
  const finish = () => run(async () => { await trackingApi.finish(trip.id); setTracking(null); onStatusChange('COMPLETED') })
  const send   = (la, ln, speed) => run(async () => {
    setTracking(await trackingApi.position(trip.id, { lat: la, lng: ln, speedKmh: speed }))
  })

  function sendGps() {
    if (!navigator.geolocation) { setError('Géolocalisation indisponible sur cet appareil.'); return }
    navigator.geolocation.getCurrentPosition(
      p => send(p.coords.latitude, p.coords.longitude, p.coords.speed ? p.coords.speed * 3.6 : 0),
      () => setError('Position refusée ou indisponible.'),
    )
  }

  const visible = (isDriver && (canStart || inProgress)) || (isPassengerConfirmed && inProgress)
  if (!visible) return null

  return (
    <div style={boxStyle}>
      <p style={{ margin: 0, fontWeight: 600 }}>📍 Suivi du trajet</p>

      {canStart && (
        <Button variant="solid" size="sm" loading={busy} onClick={start} style={{ width: '100%', marginTop: '8px' }}>
          ▶ Démarrer le trajet
        </Button>
      )}

      {inProgress && !tracking && (
        <p style={{ margin: '8px 0 0', fontSize: '13px', opacity: 0.8 }}>
          Trajet en cours — en attente de la première position du conducteur.
        </p>
      )}

      {inProgress && tracking && (
        <div style={{ marginTop: '8px', fontSize: '14px' }}>
          <div>🕐 Arrivée estimée : <strong>{hhmm(tracking.eta)}</strong></div>
          {tracking.lastUpdateEpoch > 0 && tracking.distanceRemainingKm > 0 && (
            <div>🛣️ Reste environ {Math.round(tracking.distanceRemainingKm)} km</div>
          )}
          <div style={{ color: tracking.delayMinutes > 0 ? 'var(--color-danger)' : 'inherit' }}>
            {tracking.delayMinutes > 0 ? `⚠️ Retard d'environ ${tracking.delayMinutes} min` : '✅ À l\'heure'}
          </div>
        </div>
      )}

      {isDriver && inProgress && (
        <>
          <div style={rowStyle}>
            <Button variant="ghost" size="sm" loading={busy} onClick={sendGps}>📡 Envoyer ma position GPS</Button>
          </div>
          <div style={rowStyle}>
            <input style={inputStyle} placeholder="Latitude"  value={lat} onChange={e => setLat(e.target.value)} />
            <input style={inputStyle} placeholder="Longitude" value={lng} onChange={e => setLng(e.target.value)} />
            <Button variant="ghost" size="sm" loading={busy} onClick={() => send(Number(lat), Number(lng), 0)}>Envoyer</Button>
          </div>
          <Button variant="ghost" size="sm" loading={busy} onClick={finish} style={{ width: '100%', marginTop: '8px' }}>
            🏁 Terminer le trajet
          </Button>
        </>
      )}

      {error && <p style={{ margin: '8px 0 0', fontSize: '13px', color: 'var(--color-danger)' }}>{error}</p>}
    </div>
  )
}
