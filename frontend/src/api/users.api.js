import api from './axios'

export const usersApi = {
  getById:       (id)    => api.get(`/users/${id}`).then(r => r.data),
  updateProfile: (form)  => api.put('/users/me', form, { headers: { 'Content-Type': 'multipart/form-data' }}).then(r => r.data),
  updateVehicle: (data)  => api.put('/users/me/vehicle', data).then(r => r.data),
}
