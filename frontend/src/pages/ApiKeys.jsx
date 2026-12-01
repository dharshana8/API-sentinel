import { useCallback, useEffect, useState } from 'react'
import {
  AlertCircle,
  Check,
  CheckCircle2,
  Copy,
  KeyRound,
  Loader2,
  Plus,
  RefreshCw,
  ShieldOff,
} from 'lucide-react'
import {
  generateApiKey,
  getApiKeys,
  revokeApiKey,
} from '../services/apiKeyService'
import '../styles/dashboard.css'

function formatDateTime(dateString) {
  if (!dateString) return 'Never'
  const date = new Date(dateString)
  if (Number.isNaN(date.getTime())) return dateString
  return date.toLocaleString(undefined, {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  })
}

function ApiKeys() {
  const [apiKeys, setApiKeys] = useState([])
  const [sessionSecrets, setSessionSecrets] = useState({})
  const [latestSecret, setLatestSecret] = useState(null)

  const [keyName, setKeyName] = useState('')
  const [validityDays, setValidityDays] = useState('30')
  const [formErrors, setFormErrors] = useState({})

  const [loading, setLoading] = useState(true)
  const [creating, setCreating] = useState(false)
  const [revokingId, setRevokingId] = useState(null)
  const [copiedId, setCopiedId] = useState(null)

  const [notification, setNotification] = useState({ type: '', text: '' })

  const loadApiKeys = useCallback(async () => {
    setLoading(true)
    try {
      const data = await getApiKeys()
      setApiKeys(Array.isArray(data) ? data : [])
    } catch (err) {
      setNotification({
        type: 'error',
        text: err.message || 'Failed to load API keys.',
      })
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    loadApiKeys()
  }, [loadApiKeys])

  const validateForm = () => {
    const errors = {}
    const trimmedName = keyName.trim()
    const days = Number(validityDays)

    if (!trimmedName) {
      errors.keyName = 'API key name cannot be empty'
    } else if (trimmedName.length > 50) {
      errors.keyName = 'API key name must not exceed 50 characters'
    }

    if (validityDays === '' || Number.isNaN(days) || !Number.isInteger(days)) {
      errors.validityDays = 'Validity days must be a whole number'
    } else if (days < 0) {
      errors.validityDays = 'Validity days cannot be negative'
    } else if (days > 365) {
      errors.validityDays = 'Validity cannot exceed 365 days'
    }

    setFormErrors(errors)
    return Object.keys(errors).length === 0
  }

  const handleGenerate = async (e) => {
    e.preventDefault()
    setNotification({ type: '', text: '' })

    if (!validateForm()) return

    setCreating(true)
    try {
      const created = await generateApiKey({
        keyName: keyName.trim(),
        validityDays: Number(validityDays),
      })

      if (created.apiKey) {
        setSessionSecrets((prev) => ({
          ...prev,
          [created.id]: created.apiKey,
        }))
        setLatestSecret({
          id: created.id,
          keyName: created.keyName,
          apiKey: created.apiKey,
        })
      }

      setKeyName('')
      setValidityDays('30')
      setFormErrors({})
      setNotification({
        type: 'success',
        text: `API key "${created.keyName}" generated successfully.`,
      })

      await loadApiKeys()
    } catch (err) {
      if (err.fieldErrors) {
        setFormErrors(err.fieldErrors)
      }
      setNotification({
        type: 'error',
        text: err.message || 'Failed to generate API key.',
      })
    } finally {
      setCreating(false)
    }
  }

  const handleCopy = async (id, secretValue) => {
    if (!secretValue) return
    try {
      await navigator.clipboard.writeText(secretValue)
      setCopiedId(id)
      setNotification({
        type: 'success',
        text: 'API key copied to clipboard.',
      })
      setTimeout(() => {
        setCopiedId((current) => (current === id ? null : current))
      }, 2000)
    } catch {
      setNotification({
        type: 'error',
        text: 'Unable to copy to clipboard. Please copy the key manually.',
      })
    }
  }

  const handleRevoke = async (key) => {
    if (!key.active) return
    setRevokingId(key.id)
    setNotification({ type: '', text: '' })

    try {
      const updated = await revokeApiKey(key.id)
      setApiKeys((prev) =>
        prev.map((item) => (item.id === key.id ? updated : item))
      )
      setNotification({
        type: 'success',
        text: `API key "${key.keyName}" has been revoked.`,
      })
    } catch (err) {
      setNotification({
        type: 'error',
        text: err.message || 'Failed to revoke API key.',
      })
    } finally {
      setRevokingId(null)
    }
  }

  return (
    <div>
      <div className="page-header">
        <div>
          <h2>API Keys</h2>
          <p>Generate, copy, and revoke API keys for your client applications.</p>
        </div>
        <button
          type="button"
          className="btn-secondary"
          onClick={loadApiKeys}
          disabled={loading}
        >
          <RefreshCw size={15} className={loading ? 'spin' : ''} />
          <span>Refresh</span>
        </button>
      </div>

      {notification.text && (
        <div
          className={`alert ${
            notification.type === 'error' ? 'alert-error' : 'alert-success'
          }`}
          role="alert"
        >
          {notification.type === 'error' ? (
            <AlertCircle size={18} style={{ flexShrink: 0, marginTop: '1px' }} />
          ) : (
            <CheckCircle2 size={18} style={{ flexShrink: 0, marginTop: '1px' }} />
          )}
          <span>{notification.text}</span>
        </div>
      )}

      {latestSecret && (
        <div className="secret-banner" role="status">
          <div className="secret-banner-header">
            <span>
              New API Key Created ({latestSecret.keyName}) — copy it now; the
              backend stores only a SHA-256 hash and will not show it again.
            </span>
          </div>
          <div className="secret-banner-row">
            <code className="secret-code">{latestSecret.apiKey}</code>
            <button
              type="button"
              className="btn-table"
              onClick={() => handleCopy('banner', latestSecret.apiKey)}
            >
              {copiedId === 'banner' ? (
                <>
                  <Check size={14} />
                  <span>Copied</span>
                </>
              ) : (
                <>
                  <Copy size={14} />
                  <span>Copy API Key</span>
                </>
              )}
            </button>
          </div>
        </div>
      )}

      <section className="panel-card" style={{ marginBottom: '1.5rem' }}>
        <div className="panel-header">
          <h3>Generate New API Key</h3>
        </div>

        <form className="apikey-form-grid" onSubmit={handleGenerate} noValidate>
          <div>
            <label htmlFor="key-name" className="field-label">
              API Key Name
            </label>
            <input
              id="key-name"
              type="text"
              placeholder="e.g. Production Service Key"
              value={keyName}
              onChange={(e) => {
                setKeyName(e.target.value)
                if (formErrors.keyName) {
                  setFormErrors((prev) => ({ ...prev, keyName: '' }))
                }
              }}
              className={`text-input ${formErrors.keyName ? 'input-error' : ''}`}
            />
            {formErrors.keyName && (
              <span className="field-error">{formErrors.keyName}</span>
            )}
          </div>

          <div>
            <label htmlFor="validity-days" className="field-label">
              Validity Days (0 = Never Expires, max 365)
            </label>
            <input
              id="validity-days"
              type="number"
              min="0"
              max="365"
              value={validityDays}
              onChange={(e) => {
                setValidityDays(e.target.value)
                if (formErrors.validityDays) {
                  setFormErrors((prev) => ({ ...prev, validityDays: '' }))
                }
              }}
              className={`text-input ${
                formErrors.validityDays ? 'input-error' : ''
              }`}
            />
            {formErrors.validityDays && (
              <span className="field-error">{formErrors.validityDays}</span>
            )}
          </div>

          <button type="submit" className="btn-generate" disabled={creating}>
            {creating ? (
              <>
                <Loader2 size={16} className="spin" />
                <span>Generating...</span>
              </>
            ) : (
              <>
                <Plus size={16} />
                <span>Generate API Key</span>
              </>
            )}
          </button>
        </form>
      </section>

      <section className="panel-card">
        <div className="panel-header">
          <h3>Your API Keys ({apiKeys.length})</h3>
        </div>

        {loading ? (
          <div className="loading-state">
            <Loader2 size={18} className="spin" />
            <span>Loading API keys...</span>
          </div>
        ) : apiKeys.length === 0 ? (
          <div className="empty-state">
            <KeyRound
              size={28}
              style={{ marginBottom: '0.5rem', color: 'var(--slate-400)' }}
            />
            <div>No API keys found. Generate your first API key above.</div>
          </div>
        ) : (
          <div className="table-wrapper">
            <table className="data-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Key Name</th>
                  <th>API Key</th>
                  <th>Created Date</th>
                  <th>Expiration Date</th>
                  <th>Status</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {apiKeys.map((key) => {
                  const availableSecret = key.apiKey || sessionSecrets[key.id] || null
                  return (
                    <tr key={key.id}>
                      <td>#{key.id}</td>
                      <td style={{ fontWeight: 600, color: 'var(--navy-900)' }}>
                        {key.keyName}
                      </td>
                      <td>
                        {availableSecret ? (
                          <code className="key-mono">
                            {availableSecret.slice(0, 12)}...
                            {availableSecret.slice(-4)}
                          </code>
                        ) : (
                          <span
                            className="key-hidden"
                            title="Plaintext key is only returned once upon creation"
                          >
                            Hidden (one-time secret)
                          </span>
                        )}
                      </td>
                      <td>{formatDateTime(key.createdAt)}</td>
                      <td>{formatDateTime(key.expiresAt)}</td>
                      <td>
                        <span
                          className={`badge ${
                            key.active ? 'badge-active' : 'badge-revoked'
                          }`}
                        >
                          {key.active ? 'Active' : 'Revoked'}
                        </span>
                      </td>
                      <td>
                        <div className="table-actions">
                          <button
                            type="button"
                            className="btn-table"
                            disabled={!availableSecret}
                            title={
                              availableSecret
                                ? 'Copy API Key'
                                : 'Only available immediately after generation'
                            }
                            onClick={() => handleCopy(key.id, availableSecret)}
                          >
                            {copiedId === key.id ? (
                              <>
                                <Check size={14} />
                                <span>Copied</span>
                              </>
                            ) : (
                              <>
                                <Copy size={14} />
                                <span>Copy</span>
                              </>
                            )}
                          </button>

                          <button
                            type="button"
                            className="btn-table btn-table-danger"
                            disabled={!key.active || revokingId === key.id}
                            onClick={() => handleRevoke(key)}
                          >
                            {revokingId === key.id ? (
                              <>
                                <Loader2 size={14} className="spin" />
                                <span>Revoking...</span>
                              </>
                            ) : (
                              <>
                                <ShieldOff size={14} />
                                <span>{key.active ? 'Revoke' : 'Revoked'}</span>
                              </>
                            )}
                          </button>
                        </div>
                      </td>
                    </tr>
                  )
                })}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </div>
  )
}

export default ApiKeys
