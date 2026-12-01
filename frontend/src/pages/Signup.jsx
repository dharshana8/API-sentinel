import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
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
  User,
} from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import '../styles/auth.css'

const EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

function Signup() {
  const navigate = useNavigate()
  const { register } = useAuth()

  const [formData, setFormData] = useState({
    username: '',
    email: '',
    password: '',
    confirmPassword: '',
  })
  const [fieldErrors, setFieldErrors] = useState({})
  const [statusMessage, setStatusMessage] = useState({ type: '', text: '' })
  const [showPassword, setShowPassword] = useState(false)
  const [showConfirmPassword, setShowConfirmPassword] = useState(false)
  const [isSubmitting, setIsSubmitting] = useState(false)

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
    const username = formData.username.trim()
    const email = formData.email.trim()

    if (!username) {
      errors.username = 'Username is required'
    } else if (username.length < 3 || username.length > 50) {
      errors.username = 'Username must be between 3 and 50 characters'
    }

    if (!email) {
      errors.email = 'Email is required'
    } else if (!EMAIL_REGEX.test(email)) {
      errors.email = 'Email must be a valid email address'
    }

    if (!formData.password) {
      errors.password = 'Password is required'
    } else if (formData.password.length < 6 || formData.password.length > 100) {
      errors.password = 'Password must be between 6 and 100 characters'
    }

    if (!formData.confirmPassword) {
      errors.confirmPassword = 'Confirm password is required'
    } else if (formData.confirmPassword !== formData.password) {
      errors.confirmPassword = 'Passwords do not match'
    }

    setFieldErrors(errors)
    return Object.keys(errors).length === 0
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    if (!validate()) {
      setStatusMessage({
        type: 'error',
        text: 'Please fix the highlighted validation errors.',
      })
      return
    }

    setIsSubmitting(true)
    setStatusMessage({ type: '', text: '' })

    try {
      const response = await register({
        username: formData.username.trim(),
        email: formData.email.trim(),
        password: formData.password,
      })

      setStatusMessage({
        type: 'success',
        text: `${response.message || 'Registration successful'}! Redirecting to login...`,
      })

      setTimeout(() => {
        navigate('/login', {
          state: {
            registrationSuccess: 'Account created successfully! Please sign in.',
          },
        })
      }, 1000)
    } catch (err) {
      if (err.fieldErrors) {
        setFieldErrors(err.fieldErrors)
      }
      setStatusMessage({
        type: 'error',
        text: err.message || 'Registration failed. Please try again.',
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
          <span className="auth-hero-tag">Developer Platform</span>
          <h1>Control every API request with confidence.</h1>
          <p>
            Create your developer account to provision API keys, enforce Redis-backed
            rate limits, and monitor endpoint traffic in real time.
          </p>

          <div className="auth-features">
            <div className="auth-feature-item">
              <KeyRound size={18} className="auth-feature-icon" />
              <span>Instant API key generation &amp; expiration control</span>
            </div>
            <div className="auth-feature-item">
              <Activity size={18} className="auth-feature-icon" />
              <span>Real-time rate limiting &amp; usage visibility</span>
            </div>
            <div className="auth-feature-item">
              <Shield size={18} className="auth-feature-icon" />
              <span>JWT-secured developer workspace</span>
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
            <h2>Create your account</h2>
            <p>Start managing your API keys and rate limits</p>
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
              <label htmlFor="signup-username">Username</label>
              <div className="input-wrapper">
                <User size={17} className="input-icon" />
                <input
                  id="signup-username"
                  name="username"
                  type="text"
                  autoComplete="username"
                  placeholder="johndoe"
                  value={formData.username}
                  onChange={handleChange}
                  className={`form-input ${fieldErrors.username ? 'input-error' : ''}`}
                />
              </div>
              {fieldErrors.username && (
                <span className="field-error">{fieldErrors.username}</span>
              )}
            </div>

            <div className="form-group">
              <label htmlFor="signup-email">Email</label>
              <div className="input-wrapper">
                <Mail size={17} className="input-icon" />
                <input
                  id="signup-email"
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
              <label htmlFor="signup-password">Password</label>
              <div className="input-wrapper">
                <Lock size={17} className="input-icon" />
                <input
                  id="signup-password"
                  name="password"
                  type={showPassword ? 'text' : 'password'}
                  autoComplete="new-password"
                  placeholder="Minimum 6 characters"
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

            <div className="form-group">
              <label htmlFor="signup-confirm-password">Confirm Password</label>
              <div className="input-wrapper">
                <Lock size={17} className="input-icon" />
                <input
                  id="signup-confirm-password"
                  name="confirmPassword"
                  type={showConfirmPassword ? 'text' : 'password'}
                  autoComplete="new-password"
                  placeholder="Re-enter your password"
                  value={formData.confirmPassword}
                  onChange={handleChange}
                  className={`form-input with-toggle ${
                    fieldErrors.confirmPassword ? 'input-error' : ''
                  }`}
                />
                <button
                  type="button"
                  className="password-toggle"
                  onClick={() => setShowConfirmPassword((prev) => !prev)}
                  aria-label={
                    showConfirmPassword ? 'Hide confirm password' : 'Show confirm password'
                  }
                >
                  {showConfirmPassword ? <EyeOff size={17} /> : <Eye size={17} />}
                </button>
              </div>
              {fieldErrors.confirmPassword && (
                <span className="field-error">{fieldErrors.confirmPassword}</span>
              )}
            </div>

            <button type="submit" className="btn-primary" disabled={isSubmitting}>
              {isSubmitting ? (
                <>
                  <Loader2 size={18} className="spin" />
                  <span>Creating account...</span>
                </>
              ) : (
                <span>Signup</span>
              )}
            </button>
          </form>

          <p className="auth-footer">
            Already have an account? <Link to="/login">Sign in</Link>
          </p>
        </div>
      </main>
    </div>
  )
}

export default Signup
