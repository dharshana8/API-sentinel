import { createContext, useCallback, useContext, useEffect, useState } from 'react'
import {
  clearAuthSession,
  getStoredToken,
  getStoredUser,
  loginUser,
  registerUser,
  saveAuthSession,
} from '../services/authService'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => getStoredToken())
  const [user, setUser] = useState(() => getStoredUser())
  const [sessionExpired, setSessionExpired] = useState(false)

  const logout = useCallback(() => {
    clearAuthSession()
    setToken(null)
    setUser(null)
  }, [])

  useEffect(() => {
    const handleUnauthorized = () => {
      clearAuthSession()
      setToken(null)
      setUser(null)
      setSessionExpired(true)
    }

    window.addEventListener('auth:unauthorized', handleUnauthorized)
    return () => {
      window.removeEventListener('auth:unauthorized', handleUnauthorized)
    }
  }, [])

  const login = useCallback(async (credentials) => {
    const data = await loginUser(credentials)
    saveAuthSession(data.token, credentials.email)
    setToken(data.token)
    setUser({ email: credentials.email })
    setSessionExpired(false)
    return data
  }, [])

  const register = useCallback(async (payload) => {
    return registerUser(payload)
  }, [])

  const clearSessionExpired = useCallback(() => {
    setSessionExpired(false)
  }, [])

  return (
    <AuthContext.Provider
      value={{
        token,
        user,
        isAuthenticated: Boolean(token),
        sessionExpired,
        clearSessionExpired,
        login,
        register,
        logout,
      }}
    >
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider')
  }
  return context
}
