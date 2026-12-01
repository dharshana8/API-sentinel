import { useEffect, useState } from 'react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom'
import {
  Activity,
  AlertCircle,
  CheckCircle2,
  Eye,
  EyeOff,
  KeyRound,
  Loader2,
  Lock,
  Mail,
  Shield,
} from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import '../styles/auth.css'

const EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

function Login() {
  const navigate = useNavigate()
  const location = useLocation()
  const { isAuthenticated, login, sessionExpired, clearSessionExpired } = useAuth()

  const [formData, setFormData] = useState({
    email: '',
    password: '',
  })
  const [fieldErrors, setFieldErrors] = useState({})
  const [statusMessage, setStatusMessage] = useState(() => {
    if (location.state?.registrationSuccess) {
      return { type: 'success', text: location.state.registrationSuccess }
    }
    return { type: '', text: '' }
  })
  const [showPassword, setShowPassword] = useState(false)
  const [isSubmitting, setIsSubmitting] = useState(false)

  useEffect(() => {
    if (sessionExpired) {
      setStatusMessage({
        type: 'error',
        text: 'Your session expired. Please sign in again.',
      })
      clearSessionExpired()
    }
  }, [sessionExpired, clearSessionExpired])

  if (isAuthenticated) {
    return <Navigate to="/dashboard" replace />
  }

  const handleChange = (e) => {
    const { name, value } = e.target
    setFormData((prev) => ({ ...prev, [name]: value }))
    if (fieldErrors[name]) {
      setFieldErrors((prev) => ({ ...prev, [name]: '' }))
    }
    if (statusMessage.text) {
      setStatusMessage({ type: '', text: '' })
    }
  }

  const validate = () => {
    const errors = {}
    const email = formData.email.trim()

    if (!email) {
      errors.email = 'Email is required'
    } else if (!EMAIL_REGEX.test(email)) {
      errors.email = 'Email must be a valid email address'
    }

    if (!formData.password) {
      errors.password = 'Password is required'
    }

    setFieldErrors(errors)
    return Object.keys(errors).length === 0
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    if (!validate()) {
      setStatusMessage({
        type: 'error',
        text: 'Please enter a valid email and password.',
      })
      return
    }

    setIsSubmitting(true)
    setStatusMessage({ type: '', text: '' })

    try {
      await login({
        email: formData.email.trim(),
        password: formData.password,
      })

      const redirectTo = location.state?.from?.pathname || '/dashboard'
      navigate(redirectTo, { replace: true })
    } catch (err) {
      if (err.fieldErrors) {
        setFieldErrors(err.fieldErrors)
      }
      setStatusMessage({
        type: 'error',
        text: err.message || 'Login failed. Please check your credentials.',
      })
    } finally {
      setIsSubmitting(false)
    }
  }

  return (
    <div className="auth-page">
      <aside className="auth-brand-panel">
        <div className="auth-logo">
          <span className="auth-logo-badge">
            <Shield size={20} />
          </span>
          <span>API Sentinel</span>
        </div>

        <div className="auth-hero">
          <span className="auth-hero-tag">Welcome Back</span>
          <h1>Monitor, protect, and scale your APIs.</h1>
          <p>
            Sign in to access your API keys, review key expiration status, and track
            rate-limiting telemetry across your services.
          </p>

          <div className="auth-features">
            <div className="auth-feature-item">
              <KeyRound size={18} className="auth-feature-icon" />
              <span>Centralized API key lifecycle management</span>
            </div>
            <div className="auth-feature-item">
              <Activity size={18} className="auth-feature-icon" />
              <span>Usage analytics &amp; rate-limit insights</span>
            </div>
            <div className="auth-feature-item">
              <Shield size={18} className="auth-feature-icon" />
              <span>Stateless JWT authentication</span>
            </div>
          </div>
        </div>

        <div className="auth-brand-footer">
          API Sentinel &bull; API Rate Limiting &amp; Usage Monitoring
        </div>
      </aside>

      <main className="auth-form-panel">
        <div className="auth-card">
          <div className="auth-card-header">
            <h2>Sign in to API Sentinel</h2>
            <p>Enter your credentials to access your dashboard</p>
          </div>

          {statusMessage.text && (
            <div
              className={`alert ${
                statusMessage.type === 'error' ? 'alert-error' : 'alert-success'
              }`}
              role="alert"
            >
              {statusMessage.type === 'error' ? (
                <AlertCircle size={18} style={{ flexShrink: 0, marginTop: '1px' }} />
              ) : (
                <CheckCircle2 size={18} style={{ flexShrink: 0, marginTop: '1px' }} />
              )}
              <span>{statusMessage.text}</span>
            </div>
          )}

          <form className="auth-form" onSubmit={handleSubmit} noValidate>
            <div className="form-group">
              <label htmlFor="login-email">Email</label>
              <div className="input-wrapper">
                <Mail size={17} className="input-icon" />
                <input
                  id="login-email"
                  name="email"
                  type="email"
                  autoComplete="email"
                  placeholder="you@company.com"
                  value={formData.email}
                  onChange={handleChange}
                  className={`form-input ${fieldErrors.email ? 'input-error' : ''}`}
                />
              </div>
              {fieldErrors.email && (
                <span className="field-error">{fieldErrors.email}</span>
              )}
            </div>

            <div className="form-group">
              <label htmlFor="login-password">Password</label>
              <div className="input-wrapper">
                <Lock size={17} className="input-icon" />
                <input
                  id="login-password"
                  name="password"
                  type={showPassword ? 'text' : 'password'}
                  autoComplete="current-password"
                  placeholder="Enter your password"
                  value={formData.password}
                  onChange={handleChange}
                  className={`form-input with-toggle ${
                    fieldErrors.password ? 'input-error' : ''
                  }`}
                />
                <button
                  type="button"
                  className="password-toggle"
                  onClick={() => setShowPassword((prev) => !prev)}
                  aria-label={showPassword ? 'Hide password' : 'Show password'}
                >
                  {showPassword ? <EyeOff size={17} /> : <Eye size={17} />}
                </button>
              </div>
              {fieldErrors.password && (
                <span className="field-error">{fieldErrors.password}</span>
              )}
            </div>

            <button type="submit" className="btn-primary" disabled={isSubmitting}>
              {isSubmitting ? (
                <>
                  <Loader2 size={18} className="spin" />
                  <span>Signing in...</span>
                </>
              ) : (
                <span>Login</span>
              )}
            </button>
          </form>

          <p className="auth-footer">
            Don&apos;t have an account? <Link to="/signup">Create one</Link>
          </p>
        </div>
      </main>
    </div>
  )
}

export default Login
