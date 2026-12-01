import axios from 'axios'

export const TOKEN_STORAGE_KEY = 'api_sentinel_token'
export const USER_STORAGE_KEY = 'api_sentinel_user'

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080'

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
  timeout: 15000,
})

api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem(TOKEN_STORAGE_KEY)
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (!error.response) {
      return Promise.reject({
        status: 0,
        message: 'Network error: Unable to reach the API Sentinel server.',
        fieldErrors: null,
        isNetworkError: true,
      })
    }

    const { status, data } = error.response

    if (status === 401) {
      const requestUrl = error.config?.url || ''
      const isAuthEndpoint =
        requestUrl.includes('/api/auth/login') ||
        requestUrl.includes('/api/auth/register')

      if (!isAuthEndpoint) {
        localStorage.removeItem(TOKEN_STORAGE_KEY)
        localStorage.removeItem(USER_STORAGE_KEY)
        window.dispatchEvent(new CustomEvent('auth:unauthorized'))
      }

      return Promise.reject({
        status: 401,
        message:
          data?.message || 'Your session has expired or is unauthorized. Please log in again.',
        fieldErrors: null,
      })
    }

    if (status === 403) {
      return Promise.reject({
        status: 403,
        message: data?.message || 'Access denied: You do not have permission for this action.',
        fieldErrors: null,
      })
    }

    return Promise.reject({
      status,
      message:
        data?.message ||
        data?.error ||
        `Request failed with status ${status}`,
      fieldErrors: data?.errors || null,
    })
  }
)

export default api
