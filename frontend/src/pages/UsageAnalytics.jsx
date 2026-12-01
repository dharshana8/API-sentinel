import { useCallback, useEffect, useState } from 'react'
import {
  Activity,
  AlertCircle,
  AlertTriangle,
  CheckCircle2,
  Clock,
  Loader2,
  RefreshCw,
  XCircle,
} from 'lucide-react'
import { getApiKeys } from '../services/apiKeyService'
import {
  getPeriodStats,
  getTopEndpoints,
  getUsageByKey,
  getUsageHistory,
  getUsageSummary,
} from '../services/analyticsService'
import '../styles/dashboard.css'

const PERIOD_OPTIONS = [
  { value: 'ALL', label: 'All Time' },
  { value: 'DAILY', label: 'Today' },
  { value: 'WEEKLY', label: 'Last 7 Days' },
  { value: 'MONTHLY', label: 'Last 30 Days' },
]

function formatDateTime(dateString) {
  if (!dateString) return '—'
  const date = new Date(dateString)
  if (Number.isNaN(date.getTime())) return dateString
  return date.toLocaleString(undefined, {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
  })
}

function getStatusBadge(status) {
  if (status >= 200 && status < 300) {
    return { className: 'badge-active', label: 'Success' }
  }
  if (status === 429) {
    return { className: 'badge-neutral', label: 'Rate Limited' }
  }
  return { className: 'badge-revoked', label: 'Failed' }
}

function UsageAnalytics() {
  const [period, setPeriod] = useState('ALL')
  const [selectedKeyId, setSelectedKeyId] = useState('')

  const [metrics, setMetrics] = useState({
    totalRequests: 0,
    successfulRequests: 0,
    failedRequests: 0,
    rateLimitedRequests: 0,
  })
  const [apiKeys, setApiKeys] = useState([])
  const [byKeyUsage, setByKeyUsage] = useState([])
  const [topEndpoints, setTopEndpoints] = useState([])
  const [history, setHistory] = useState([])

  const [loading, setLoading] = useState(true)
  const [historyLoading, setHistoryLoading] = useState(false)
  const [error, setError] = useState('')

  const loadAnalytics = useCallback(async () => {
    setLoading(true)
    setError('')
    try {
      const statsPromise =
        period === 'ALL' ? getUsageSummary() : getPeriodStats(period)

      const [statsData, keysData, byKeyData, endpointsData, historyData] =
        await Promise.all([
          statsPromise,
          getApiKeys(),
          getUsageByKey(),
          getTopEndpoints(10),
          getUsageHistory({
            apiKeyId: selectedKeyId ? Number(selectedKeyId) : null,
            limit: 50,
          }),
        ])

      setMetrics({
        totalRequests: statsData?.totalRequests ?? 0,
        successfulRequests: statsData?.successfulRequests ?? 0,
        failedRequests: statsData?.failedRequests ?? 0,
        rateLimitedRequests: statsData?.rateLimitedRequests ?? 0,
      })
      setApiKeys(Array.isArray(keysData) ? keysData : [])
      setByKeyUsage(Array.isArray(byKeyData) ? byKeyData : [])
      setTopEndpoints(Array.isArray(endpointsData) ? endpointsData : [])
      setHistory(Array.isArray(historyData) ? historyData : [])
    } catch (err) {
      setError(err.message || 'Failed to load usage analytics.')
    } finally {
      setLoading(false)
    }
  }, [period, selectedKeyId])

  useEffect(() => {
    loadAnalytics()
  }, [loadAnalytics])

  const handleKeyFilterChange = async (e) => {
    const nextKeyId = e.target.value
    setSelectedKeyId(nextKeyId)
    setHistoryLoading(true)
    setError('')
    try {
      const historyData = await getUsageHistory({
        apiKeyId: nextKeyId ? Number(nextKeyId) : null,
        limit: 50,
      })
      setHistory(Array.isArray(historyData) ? historyData : [])
    } catch (err) {
      setError(err.message || 'Failed to filter usage history.')
    } finally {
      setHistoryLoading(false)
    }
  }

  return (
    <div>
      <div className="page-header">
        <div>
          <h2>Usage Monitoring</h2>
          <p>
            Track API request volume, response outcomes, and rate-limit enforcement.
          </p>
        </div>

        <div style={{ display: 'flex', alignItems: 'center', gap: '0.65rem', flexWrap: 'wrap' }}>
          <select
            aria-label="Select analytics time range"
            className="text-input"
            style={{ width: 'auto', minWidth: '140px' }}
            value={period}
            onChange={(e) => setPeriod(e.target.value)}
          >
            {PERIOD_OPTIONS.map((option) => (
              <option key={option.value} value={option.value}>
                {option.label}
              </option>
            ))}
          </select>

          <button
            type="button"
            className="btn-secondary"
            onClick={loadAnalytics}
            disabled={loading}
          >
            <RefreshCw size={15} className={loading ? 'spin' : ''} />
            <span>Refresh</span>
          </button>
        </div>
      </div>

      {error && (
        <div className="alert alert-error" role="alert">
          <AlertCircle size={18} style={{ flexShrink: 0, marginTop: '1px' }} />
          <span>{error}</span>
        </div>
      )}

      <section className="stats-grid" aria-label="Usage metrics">
        <div className="stat-card">
          <div className="stat-card-top">
            <span className="stat-label">Total Requests</span>
            <span className="stat-icon blue">
              <Activity size={19} />
            </span>
          </div>
          <div className="stat-value">
            {loading ? '...' : metrics.totalRequests}
          </div>
          <div className="stat-subtext">
            {PERIOD_OPTIONS.find((p) => p.value === period)?.label}
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-card-top">
            <span className="stat-label">Successful Requests</span>
            <span className="stat-icon green">
              <CheckCircle2 size={19} />
            </span>
          </div>
          <div className="stat-value">
            {loading ? '...' : metrics.successfulRequests}
          </div>
          <div className="stat-subtext">HTTP 2xx responses</div>
        </div>

        <div className="stat-card">
          <div className="stat-card-top">
            <span className="stat-label">Failed Requests</span>
            <span className="stat-icon red">
              <XCircle size={19} />
            </span>
          </div>
          <div className="stat-value">
            {loading ? '...' : metrics.failedRequests}
          </div>
          <div className="stat-subtext">HTTP 4xx / 5xx errors</div>
        </div>

        <div className="stat-card">
          <div className="stat-card-top">
            <span className="stat-label">Rate-Limited Requests</span>
            <span
              className="stat-icon"
              style={{
                backgroundColor: 'var(--warning-bg)',
                color: 'var(--warning)',
              }}
            >
              <AlertTriangle size={19} />
            </span>
          </div>
          <div className="stat-value">
            {loading ? '...' : metrics.rateLimitedRequests}
          </div>
          <div className="stat-subtext">HTTP 429 throttled requests</div>
        </div>
      </section>

      <section className="dashboard-panels" style={{ marginBottom: '1.5rem' }}>
        <div className="panel-card">
          <div className="panel-header">
            <h3>Usage by API Key</h3>
          </div>

          {loading ? (
            <div className="loading-state">
              <Loader2 size={18} className="spin" />
              <span>Loading key breakdown...</span>
            </div>
          ) : byKeyUsage.length === 0 ? (
            <div className="empty-state">
              No API key usage recorded yet.
            </div>
          ) : (
            <div className="table-wrapper">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>API Key</th>
                    <th>Total</th>
                    <th>2xx</th>
                    <th>4xx/5xx</th>
                    <th>429</th>
                  </tr>
                </thead>
                <tbody>
                  {byKeyUsage.map((row) => (
                    <tr key={row.apiKeyId}>
                      <td style={{ fontWeight: 600, color: 'var(--navy-900)' }}>
                        {row.keyName}
                      </td>
                      <td>{row.totalRequests}</td>
                      <td>{row.successfulRequests}</td>
                      <td>{row.failedRequests}</td>
                      <td>{row.rateLimitedRequests}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>

        <div className="panel-card">
          <div className="panel-header">
            <h3>Top Endpoints</h3>
          </div>

          {loading ? (
            <div className="loading-state">
              <Loader2 size={18} className="spin" />
              <span>Loading endpoints...</span>
            </div>
          ) : topEndpoints.length === 0 ? (
            <div className="empty-state">
              No endpoint traffic recorded yet.
            </div>
          ) : (
            <div className="table-wrapper">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Method</th>
                    <th>Endpoint</th>
                    <th>Requests</th>
                  </tr>
                </thead>
                <tbody>
                  {topEndpoints.map((item, idx) => (
                    <tr key={`${item.httpMethod}-${item.endpoint}-${idx}`}>
                      <td>
                        <span className="badge badge-neutral">{item.httpMethod}</span>
                      </td>
                      <td>
                        <code className="key-mono">{item.endpoint}</code>
                      </td>
                      <td style={{ fontWeight: 600 }}>{item.requestCount}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </section>

      <section className="panel-card">
        <div className="panel-header">
          <h3>API Usage History</h3>

          <select
            aria-label="Filter history by API key"
            className="text-input"
            style={{ width: 'auto', minWidth: '180px' }}
            value={selectedKeyId}
            onChange={handleKeyFilterChange}
          >
            <option value="">All API Keys</option>
            {apiKeys.map((key) => (
              <option key={key.id} value={key.id}>
                {key.keyName} (#{key.id})
              </option>
            ))}
          </select>
        </div>

        {loading || historyLoading ? (
          <div className="loading-state">
            <Loader2 size={18} className="spin" />
            <span>Loading request history...</span>
          </div>
        ) : history.length === 0 ? (
          <div className="empty-state" style={{ padding: '2rem 1rem' }}>
            <Clock
              size={26}
              style={{ marginBottom: '0.5rem', color: 'var(--slate-400)' }}
            />
            <div style={{ fontWeight: 600, color: 'var(--slate-700)' }}>
              No usage history available yet
            </div>
            <div style={{ fontSize: '0.84rem', marginTop: '0.25rem' }}>
              Call a protected client endpoint (e.g. /api/client/demo) with your
              X-API-KEY header to see live telemetry here.
            </div>
          </div>
        ) : (
          <div className="table-wrapper">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Timestamp</th>
                  <th>API Key</th>
                  <th>Endpoint</th>
                  <th>Method</th>
                  <th>Status</th>
                  <th>Outcome</th>
                </tr>
              </thead>
              <tbody>
                {history.map((entry) => {
                  const outcome = getStatusBadge(entry.responseStatus)
                  return (
                    <tr key={entry.id}>
                      <td>{formatDateTime(entry.requestedAt)}</td>
                      <td style={{ fontWeight: 600, color: 'var(--navy-900)' }}>
                        {entry.keyName}
                      </td>
                      <td>
                        <code className="key-mono">{entry.endpoint}</code>
                      </td>
                      <td>{entry.httpMethod}</td>
                      <td>{entry.responseStatus}</td>
                      <td>
                        <span className={`badge ${outcome.className}`}>
                          {outcome.label}
                        </span>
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

export default UsageAnalytics
