import api from './axios'

// Booking Service : les reservations parlent de "tripId" ; on garde aussi "postId" pour l'interface.
const withPostId = (r) => ({ ...r, postId: r.tripId })

export const reservationsApi = {
  // ── Reservations ────────────────────────────────────────────────
  reserve:            (tripId) => api.post('/reservations', { tripId }).then(r => withPostId(r.data)),
  confirm:            (resId)  => api.patch(`/reservations/${resId}/confirm`).then(r => withPostId(r.data)),
  cancel:             (resId)  => api.delete(`/reservations/${resId}`).then(r => withPostId(r.data)),
  myReservations:     ()       => api.get('/reservations/me').then(r => r.data.map(withPostId)),
  driverReservations: ()       => api.get('/reservations/driver').then(r => r.data.map(withPostId)),
  driverPendingCount: ()       => api.get('/reservations/driver/pending-count').then(r => r.data),
  forPost:            (tripId) => api.get(`/reservations/trip/${tripId}`).then(r => r.data.map(withPostId)),
  /** Facture (Payment Service, via SOAP cote backend) */
  invoice:            (resId)  => api.get(`/reservations/${resId}/invoice`).then(r => r.data),

  // ── Liste d'attente ─────────────────────────────────────────────
  joinWaiting:   (tripId) => api.post(`/reservations/waiting/${tripId}`).then(r => withPostId(r.data)),
  leaveWaiting:  (tripId) => api.delete(`/reservations/waiting/${tripId}`),
  myWaitingList: ()       => api.get('/reservations/waiting/me').then(r => r.data.map(withPostId)),
}
