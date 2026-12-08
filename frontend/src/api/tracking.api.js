import api from './axios'

// Suivi du trajet (Trip Service -> Tracking Service en gRPC)
export const trackingApi = {
  start:    (tripId, body = {})  => api.post(`/trips/${tripId}/start`, body).then(r => r.data),
  position: (tripId, body)       => api.post(`/trips/${tripId}/position`, body).then(r => r.data),
  get:      (tripId)             => api.get(`/trips/${tripId}/tracking`).then(r => r.data),
  finish:   (tripId)             => api.post(`/trips/${tripId}/finish`),
}
