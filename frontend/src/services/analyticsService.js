import api from './api'

export async function getUsageSummary() {
  const response = await api.get('/api/analytics/summary')
  return response.data
}

export async function getPeriodStats(period) {
  const normalized = String(period || 'daily').toLowerCase()
  const response = await api.get(`/api/analytics/stats/${normalized}`)
  return response.data
}

export async function getUsageByKey() {
  const response = await api.get('/api/analytics/by-key')
  return response.data
}

export async function getTopEndpoints(limit = 10) {
  const response = await api.get('/api/analytics/top-endpoints', {
    params: { limit },
  })
  return response.data
}

export async function getUsageHistory({ apiKeyId = null, limit = 50 } = {}) {
  const params = { limit }
  if (apiKeyId) {
    params.apiKeyId = apiKeyId
  }
  const response = await api.get('/api/analytics/history', { params })
  return response.data
}
