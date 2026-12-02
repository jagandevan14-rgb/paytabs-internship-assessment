import { useState, useEffect, useMemo } from 'react'
import {
  Landmark, ShieldCheck, Activity,
  CircleCheck, CircleX, Wallet,
  RefreshCw, LogOut, Search
} from 'lucide-react'

import {
  ResponsiveContainer, PieChart, Pie, Cell,
  BarChart, Bar, XAxis, YAxis,
  CartesianGrid, Tooltip, Legend
} from 'recharts'

import { api } from '../services/api'

function money(value) {
  return Number(value ?? 0).toLocaleString('en-IN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  })
}

export default function AdminDashboard({ user, onLogout }) {
  const [summary, setSummary] = useState(null)
  const [transactions, setTransactions] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [search, setSearch] = useState('')
  const [status, setStatus] = useState('ALL')

  useEffect(() => {
    let active = true

    Promise.all([
      api.adminSummary(),
      api.adminTransactions()
    ])
      .then(([summaryData, transactionData]) => {
        if (!active) return
        setSummary(summaryData)
        setTransactions(transactionData)
      })
      .catch(() => {
        if (active) {
          setError('Unable to load administrator data.')
        }
      })
      .finally(() => {
        if (active) setLoading(false)
      })

    return () => {
      active = false
    }
  }, [])

  async function refresh() {
    setLoading(true)
    setError('')

    try {
      const [summaryData, transactionData] =
        await Promise.all([
          api.adminSummary(),
          api.adminTransactions()
        ])

      setSummary(summaryData)
      setTransactions(transactionData)
    } catch (err) {
      setError(err.status === 401
        ? 'Session expired. Please sign in again.'
        : 'Unable to refresh transaction data.')
    } finally {
      setLoading(false)
    }
  }

  const filtered = useMemo(() => {
    const query = search.trim().toLowerCase()

    return transactions.filter(tx => {
      const matchesStatus =
        status === 'ALL' || tx.status === status

      const searchable = [
        tx.referenceId,
        tx.maskedCard,
        tx.type,
        tx.status,
        tx.reason,
        tx.amount
      ].join(' ').toLowerCase()

      return matchesStatus && searchable.includes(query)
    })
  }, [transactions, search, status])

  const pieData = [
    {
      name: 'Successful',
      value: Number(summary?.successfulTransactions ?? 0),
      color: '#10b981'
    },
    {
      name: 'Failed',
      value: Number(summary?.failedTransactions ?? 0),
      color: '#ef4444'
    }
  ]

  const barData = useMemo(() => {
    return ['topup', 'withdraw', 'unknown'].map(type => {
      const records = transactions.filter(tx => {
        const current = tx.type?.toLowerCase()

        return type === 'unknown'
          ? !['topup', 'withdraw'].includes(current)
          : current === type
      })

      return {
        name: type === 'topup'
          ? 'Top-up'
          : type === 'withdraw'
            ? 'Withdrawal'
            : 'Other',
        Successful: records.filter(
          tx => tx.status === 'SUCCESS'
        ).length,
        Failed: records.filter(
          tx => tx.status === 'FAILED'
        ).length
      }
    })
  }, [transactions])

  const metrics = [
    {
      label: 'Total transactions',
      value: summary?.totalTransactions ?? '—',
      icon: Activity,
      color: '#60a5fa'
    },
    {
      label: 'Successful transactions',
      value: summary?.successfulTransactions ?? '—',
      icon: CircleCheck,
      color: '#34d399'
    },
    {
      label: 'Failed transactions',
      value: summary?.failedTransactions ?? '—',
      icon: CircleX,
      color: '#f87171'
    },
    {
      label: 'Transaction volume',
      value: summary
        ? money(summary.transactionVolume) : '—',
      icon: Wallet,
      color: '#c4b5fd'
    }
  ]

  const successRate = summary?.totalTransactions
    ? (
        summary.successfulTransactions /
        summary.totalTransactions * 100
      ).toFixed(1)
    : '0.0'

  return (
    <main className="dashboard">
      <header className="dashboard-header">
        <div className="brand-logo">
          <Landmark size={28} />
          NovaLedger
        </div>

        <button
          className="secondary-button"
          onClick={onLogout}
        >
          <LogOut size={17} />
          Sign out
        </button>
      </header>

      <section className="dashboard-content">
        <div className="dashboard-heading">
          <div>
            <span className="eyebrow">
              SUPER ADMIN CONSOLE
            </span>

            <h1>Operations overview</h1>

            <p>
              Welcome, {user.displayName}.
              Monitor banking activity across all accounts.
            </p>
          </div>

          <button
            className="secondary-button"
            onClick={refresh}
            disabled={loading}
          >
            <RefreshCw size={17} />
            {loading ? 'Updating...' : 'Refresh data'}
          </button>
        </div>

        {error && (
          <div className="error-message" role="alert">
            {error}
          </div>
        )}

        <div className="admin-metrics">
          {metrics.map(metric => (
            <article
              className="metric-card"
              key={metric.label}
            >
              <div className="metric-heading">
                <span>{metric.label}</span>
                <metric.icon
                  size={24}
                  style={{ color: metric.color }}
                />
              </div>

              <h2 style={{ color: metric.color }}>
                {metric.value}
              </h2>

              <small>
                {loading ? 'Updating...' : 'Ledger summary'}
              </small>
            </article>
          ))}
        </div>

        <div className="admin-charts">
          <article className="dashboard-panel">
            <h2>Transaction success rate</h2>

            {summary?.totalTransactions > 0 ? (
              <>
                <div className="rate-display">
                  {successRate}%
                </div>

                <div className="chart-container">
                  <ResponsiveContainer width="100%" height={240}>
                    <PieChart>
                      <Pie
                        data={pieData}
                        dataKey="value"
                        nameKey="name"
                        innerRadius={65}
                        outerRadius={95}
                        paddingAngle={3}
                        stroke="none"
                      >
                        {pieData.map(item => (
                          <Cell
                            key={item.name}
                            fill={item.color}
                          />
                        ))}
                      </Pie>

                      <Tooltip
                        contentStyle={{
                          background: '#142438',
                          border: '1px solid #334155',
                          borderRadius: '10px'
                        }}
                        itemStyle={{ color: '#ffffff' }}
                      />

                      <Legend />
                    </PieChart>
                  </ResponsiveContainer>
                </div>
              </>
            ) : (
              <p className="empty-state">
                {loading
                  ? 'Loading analytics...'
                  : 'No transaction data available.'}
              </p>
            )}
          </article>

          <article className="dashboard-panel">
            <h2>Transaction breakdown</h2>

            <p>Successful and failed operations by type.</p>

            <div className="chart-container">
              <ResponsiveContainer width="100%" height={280}>
                <BarChart data={barData}>
                  <CartesianGrid
                    strokeDasharray="3 3"
                    stroke="#26374a"
                    vertical={false}
                  />

                  <XAxis
                    dataKey="name"
                    stroke="#94a3b8"
                  />

                  <YAxis
                    stroke="#94a3b8"
                    allowDecimals={false}
                  />

                  <Tooltip
                    cursor={{ fill: '#ffffff08' }}
                    contentStyle={{
                      background: '#142438',
                      border: '1px solid #334155',
                      borderRadius: '10px'
                    }}
                  />

                  <Legend />

                  <Bar
                    dataKey="Successful"
                    fill="#10b981"
                    radius={[5, 5, 0, 0]}
                  />

                  <Bar
                    dataKey="Failed"
                    fill="#ef4444"
                    radius={[5, 5, 0, 0]}
                  />
                </BarChart>
              </ResponsiveContainer>
            </div>
          </article>
        </div>

        <section className="dashboard-panel">
          <h2>Global transaction ledger</h2>

          <p>
            Showing {filtered.length} of
            {' '}{transactions.length} transactions
          </p>

          <div className="admin-filters">
            <div className="search-field">
              <Search size={18} />

              <input
                aria-label="Search transactions"
                placeholder="Search card, reference, type..."
                value={search}
                onChange={e => setSearch(e.target.value)}
              />
            </div>

            <select
              aria-label="Filter transaction status"
              value={status}
              onChange={e => setStatus(e.target.value)}
            >
              <option value="ALL">All statuses</option>
              <option value="SUCCESS">Successful</option>
              <option value="FAILED">Failed</option>
            </select>
          </div>

          <div className="transaction-table">
            <table>
              <thead>
                <tr>
                  <th>Reference</th>
                  <th>Card</th>
                  <th>Type</th>
                  <th>Amount</th>
                  <th>Status</th>
                  <th>Reason</th>
                  <th>Date and time</th>
                </tr>
              </thead>

              <tbody>
                {filtered.map(tx => (
                  <tr key={tx.referenceId}>
                    <td>
                      <code title={tx.referenceId}>
                        {tx.referenceId?.slice(0, 8)}
                      </code>
                    </td>

                    <td>{tx.maskedCard}</td>

                    <td className="transaction-type">
                      {tx.type}
                    </td>

                    <td>
                      {tx.amount == null
                        ? '—' : money(tx.amount)}
                    </td>

                    <td>
                      <span className={
                        tx.status === 'SUCCESS'
                          ? 'status-success'
                          : 'status-failed'
                      }>
                        {tx.status}
                      </span>
                    </td>

                    <td>{tx.reason || '—'}</td>

                    <td>
                      {new Date(tx.timestamp).toLocaleString()}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>

            {!filtered.length && (
              <p className="empty-state">
                {loading
                  ? 'Loading transactions...'
                  : 'No matching transactions.'}
              </p>
            )}
          </div>
        </section>

        <footer className="dashboard-footer">
          <ShieldCheck size={16} />
          NovaLedger · Restricted administrator console
        </footer>
      </section>
    </main>
  )
}
