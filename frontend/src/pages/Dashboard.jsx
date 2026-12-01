import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import {
  Activity,
  AlertCircle,
  ArrowRight,
  CheckCircle2,
  KeyRound,
  Loader2,
  RefreshCw,
  ShieldOff,
} from 'lucide-react'
import { getApiKeys } from '../services/apiKeyService'
import { getUsageSummary } from '../services/analyticsService'
import '../styles/dashboard.css'

function formatDate(dateString) {
  if (!dateString) return 'Never'
  const date = new Date(dateString)
  if (Number.isNaN(date.getTime())) return dateString
  return date.toLocaleDateString(undefined, {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
  })
}

function Dashboard() {
  const [apiKeys, setApiKeys] = useState([])
  const [usageSummary, setUsageSummary] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const fetchDashboardData = useCallback(async () => {
    setLoading(true)
    setError('')
    try {
      const [keysData, summaryData] = await Promise.all([
        getApiKeys(),
        getUsageSummary(),
      ])
      setApiKeys(Array.isArray(keysData) ? keysData : [])
      setUsageSummary(summaryData || null)
    } catch (err) {
      setError(err.message || 'Failed to load dashboard data.')
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    fetchDashboardData()
  }, [fetchDashboardData])

  const totalKeys = apiKeys.length
  const activeKeys = apiKeys.filter((key) => key.active).length
  const revokedKeys = apiKeys.filter((key) => !key.active).length
  const recentKeys = apiKeys.slice(0, 5)

  return (
    <div>
      <div className="page-header">
        <div>
          <h2>Overview</h2>
          <p>Monitor your API key inventory and platform status at a glance.</p>
        </div>
        <button
          type="button"
          className="btn-secondary"
          onClick={fetchDashboardData}
          disabled={loading}
        >
          <RefreshCw size={15} className={loading ? 'spin' : ''} />
          <span>Refresh</span>
        </button>
      </div>

      {error && (
        <div className="alert alert-error" role="alert">
          <AlertCircle size={18} style={{ flexShrink: 0, marginTop: '1px' }} />
          <span>{error}</span>
        </div>
      )}

      <section className="stats-grid" aria-label="Dashboard summary">
        <div className="stat-card">
          <div className="stat-card-top">
            <span className="stat-label">Total API Keys</span>
            <span className="stat-icon blue">
              <KeyRound size={19} />
            </span>
          </div>
          <div className="stat-value">{loading ? '...' : totalKeys}</div>
          <div className="stat-subtext">Provisioned keys in your account</div>
        </div>

        <div className="stat-card">
          <div className="stat-card-top">
            <span className="stat-label">Active API Keys</span>
            <span className="stat-icon green">
              <CheckCircle2 size={19} />
            </span>
          </div>
          <div className="stat-value">{loading ? '...' : activeKeys}</div>
          <div className="stat-subtext">Currently enabled for client requests</div>
        </div>

        <div className="stat-card">
          <div className="stat-card-top">
            <span className="stat-label">Revoked API Keys</span>
            <span className="stat-icon red">
              <ShieldOff size={19} />
            </span>
          </div>
          <div className="stat-value">{loading ? '...' : revokedKeys}</div>
          <div className="stat-subtext">Deactivated and blocked keys</div>
        </div>

        <div className="stat-card">
          <div className="stat-card-top">
            <span className="stat-label">Total API Requests</span>
            <span className="stat-icon navy">
              <Activity size={19} />
            </span>
          </div>
          <div className="stat-value">
            {loading ? '...' : (usageSummary?.totalRequests ?? 0)}
          </div>
          <div className="stat-subtext">
            {usageSummary
              ? `${usageSummary.successfulRequests ?? 0} successful • ${usageSummary.rateLimitedRequests ?? 0} rate-limited`
              : 'Tracked across your API keys'}
          </div>
        </div>
      </section>

      <section className="dashboard-panels">
        <div className="panel-card">
          <div className="panel-header">
            <h3>Recent API Keys</h3>
            <Link to="/api-keys" style={{ fontSize: '0.86rem', fontWeight: 600 }}>
              Manage all keys
            </Link>
          </div>

          {loading ? (
            <div className="loading-state">
              <Loader2 size={18} className="spin" />
              <span>Loading API keys...</span>
            </div>
          ) : recentKeys.length === 0 ? (
            <div className="empty-state">
              No API keys created yet. Visit API Keys to generate your first key.
            </div>
          ) : (
            <div className="simple-list">
              {recentKeys.map((key) => (
                <div key={key.id} className="simple-list-row">
                  <div>
                    <div className="simple-list-name">{key.keyName}</div>
                    <div className="simple-list-meta">
                      Created {formatDate(key.createdAt)} &bull; Expires{' '}
                      {formatDate(key.expiresAt)}
                    </div>
                  </div>
                  <span
                    className={`badge ${
                      key.active ? 'badge-active' : 'badge-revoked'
                    }`}
                  >
                    {key.active ? 'Active' : 'Revoked'}
                  </span>
                </div>
              ))}
            </div>
          )}
        </div>

        <div className="panel-card">
          <div className="panel-header">
            <h3>Quick Navigation</h3>
          </div>

          <div className="quick-actions-list">
            <Link to="/api-keys" className="quick-action-item">
              <div>
                <div className="quick-action-title">API Key Management</div>
                <div className="quick-action-desc">
                  Generate new keys, copy secrets, or revoke access
                </div>
              </div>
              <ArrowRight size={17} color="var(--blue-600)" />
            </Link>

            <Link to="/usage" className="quick-action-item">
              <div>
                <div className="quick-action-title">Usage Monitoring</div>
                <div className="quick-action-desc">
                  View request volume and rate-limiting telemetry status
                </div>
              </div>
              <ArrowRight size={17} color="var(--blue-600)" />
            </Link>
          </div>
        </div>
      </section>
    </div>
  )
}

export default Dashboard
