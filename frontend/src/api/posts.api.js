import api from './axios'

// Le backend est decoupe en microservices : les annonces sont maintenant des "trajets" (Trip Service).
// Ces fonctions adaptent un Trip au format "annonce" attendu par les composants existants.
function splitName(full = '') {
  const [firstName = '', ...rest] = full.trim().split(' ')
  return { firstName, lastName: rest.join(' ') }
}

export function toPost(trip) {
  return {
    ...trip,
    type: 'OFFER',
    author: { id: trip.driverId, ...splitName(trip.driverName) },
  }
}

// Le type OFFER/REQUEST n'existe plus cote backend
const toTripPayload = ({ type, ...rest }) => rest

export const postsApi = {
  getAll: (params) => {
    const { type, ...query } = params ?? {}
    return api.get('/trips', { params: query }).then(r => ({
      ...r.data,
      content: (r.data.content ?? []).map(toPost),
    }))
  },
  getById:      (id)    => api.get(`/trips/${id}`).then(r => toPost(r.data)),
  getByUser:    (uid)   => api.get(`/trips/driver/${uid}`).then(r => r.data.map(toPost)),
  create:       (data)  => api.post('/trips', toTripPayload(data)).then(r => toPost(r.data)),
  update:       (id, d) => api.put(`/trips/${id}`, toTripPayload(d)).then(r => toPost(r.data)),
  remove:       (id)    => api.delete(`/trips/${id}`),
  changeStatus: (id, s) => api.patch(`/trips/${id}/status`, { status: s }).then(r => toPost(r.data)),
}
