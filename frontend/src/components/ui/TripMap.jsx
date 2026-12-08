import { useEffect, useState } from 'react'
import { MapContainer, TileLayer, Marker, Polyline, Popup, useMap } from 'react-leaflet'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'

// Fix l'icône Leaflet cassée avec Vite/Webpack
delete L.Icon.Default.prototype._getIconUrl
L.Icon.Default.mergeOptions({
  iconRetinaUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon-2x.png',
  iconUrl:       'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon.png',
  shadowUrl:     'https://unpkg.com/leaflet@1.9.4/dist/images/marker-shadow.png',
})

// Icônes personnalisées départ / arrivée
const originIcon = new L.DivIcon({
  html: `<div style="
    width:32px;height:32px;border-radius:50% 50% 50% 0;
    background:#2d6a4f;border:3px solid #fff;
    box-shadow:0 2px 8px rgba(0,0,0,.3);
    transform:rotate(-45deg);
  "></div>`,
  iconSize: [32, 32], iconAnchor: [16, 32], popupAnchor: [0, -32],
  className: '',
})

const destIcon = new L.DivIcon({
  html: `<div style="
    width:32px;height:32px;border-radius:50%;
    background:#1a3c2b;border:3px solid #fff;
    box-shadow:0 2px 8px rgba(0,0,0,.3);
    display:flex;align-items:center;justify-content:center;
    color:#fff;font-size:14px;font-weight:bold;
  ">🏁</div>`,
  iconSize: [32, 32], iconAnchor: [16, 16], popupAnchor: [0, -16],
  className: '',
})

/** Recentre la carte quand les coordonnées changent */
function FitBounds({ coords }) {
  const map = useMap()
  useEffect(() => {
    if (coords.length >= 2) {
      map.fitBounds(coords, { padding: [50, 50] })
    } else if (coords.length === 1) {
      map.setView(coords[0], 10)
    }
  }, [coords, map])
  return null
}

/** Géocode une ville via l'API Nominatim (OpenStreetMap) — gratuit, sans clé */
async function geocode(city) {
  const url = `https://nominatim.openstreetmap.org/search?q=${encodeURIComponent(city)}&format=json&limit=1`
  const res = await fetch(url, { headers: { 'Accept-Language': 'fr' } })
  const data = await res.json()
  if (data.length === 0) return null
  return [parseFloat(data[0].lat), parseFloat(data[0].lon)]
}

export default function TripMap({ origin, destination }) {
  const [originCoords, setOriginCoords] = useState(null)
  const [destCoords,   setDestCoords]   = useState(null)
  const [loading,      setLoading]      = useState(true)
  const [error,        setError]        = useState(false)

  useEffect(() => {
    if (!origin && !destination) return
    setLoading(true)
    setError(false)

    Promise.all([
      origin      ? geocode(origin)      : Promise.resolve(null),
      destination ? geocode(destination) : Promise.resolve(null),
    ]).then(([o, d]) => {
      setOriginCoords(o)
      setDestCoords(d)
      if (!o && !d) setError(true)
    }).catch(() => setError(true))
     .finally(() => setLoading(false))
  }, [origin, destination])

  if (loading) return (
    <div style={{
      height: 280, borderRadius: 16, background: 'var(--color-surface-raised)',
      border: '1px solid var(--color-border)',
      display: 'flex', alignItems: 'center', justifyContent: 'center',
      color: 'var(--color-text-muted)', fontSize: 14,
    }}>
      🗺️ Chargement de la carte…
    </div>
  )

  if (error || (!originCoords && !destCoords)) return null

  const coords = [originCoords, destCoords].filter(Boolean)
  const center = coords[0] || [36.8, 10.2] // Tunisie par défaut

  return (
    <div style={{ borderRadius: 16, overflow: 'hidden', border: '1px solid var(--color-border)' }}>
      <MapContainer
        center={center}
        zoom={7}
        style={{ height: 280, width: '100%' }}
        zoomControl={true}
        scrollWheelZoom={false}
      >
        <TileLayer
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
          url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
        />

        <FitBounds coords={coords} />

        {originCoords && (
          <Marker position={originCoords} icon={originIcon}>
            <Popup><strong>🚗 Départ</strong><br />{origin}</Popup>
          </Marker>
        )}

        {destCoords && (
          <Marker position={destCoords} icon={destIcon}>
            <Popup><strong>🏁 Arrivée</strong><br />{destination}</Popup>
          </Marker>
        )}

        {originCoords && destCoords && (
          <Polyline
            positions={[originCoords, destCoords]}
            pathOptions={{ color: '#2d6a4f', weight: 3, dashArray: '8 6', opacity: 0.85 }}
          />
        )}
      </MapContainer>
    </div>
  )
}
