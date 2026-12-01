import api from './api'

export async function getApiKeys() {
  const response = await api.get('/api/keys')
  return response.data
}

export async function generateApiKey({ keyName, validityDays }) {
  const response = await api.post('/api/keys/generate', {
    keyName,
    validityDays,
  })
  return response.data
}

export async function revokeApiKey(id) {
  const response = await api.put(`/api/keys/revoke/${id}`)
  return response.data
}
