import api, { TOKEN_STORAGE_KEY, USER_STORAGE_KEY } from './api'

export async function registerUser({ username, email, password }) {
  const response = await api.post('/api/auth/register', {
    username,
    email,
    password,
  })
  return response.data
}

export async function loginUser({ email, password }) {
  const response = await api.post('/api/auth/login', {
    email,
    password,
  })
  return response.data
}

export function saveAuthSession(token, email) {
  localStorage.setItem(TOKEN_STORAGE_KEY, token)
  localStorage.setItem(USER_STORAGE_KEY, JSON.stringify({ email }))
}

export function getStoredToken() {
  return localStorage.getItem(TOKEN_STORAGE_KEY)
}

export function getStoredUser() {
  const raw = localStorage.getItem(USER_STORAGE_KEY)
  if (!raw) return null
  try {
    return JSON.parse(raw)
  } catch {
    return null
  }
}

export function clearAuthSession() {
  localStorage.removeItem(TOKEN_STORAGE_KEY)
  localStorage.removeItem(USER_STORAGE_KEY)
}
