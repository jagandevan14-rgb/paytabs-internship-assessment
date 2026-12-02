import { useState, useEffect, useCallback } from 'react'
import {
  Landmark, Wallet, CreditCard, Cpu,
  PlusCircle, RefreshCw, LogOut,
  ArrowDownLeft, ArrowUpRight, ShieldCheck
} from 'lucide-react'
import { api } from '../services/api'

function money(value) {
  return Number(value ?? 0).toLocaleString('en-IN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  })
}

export default function CustomerDashboard({ user, onLogout }) {
  const [account, setAccount] = useState(null)
  const [history, setHistory] = useState([])
  const [loading, setLoading] = useState(true)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [cardNumber, setCardNumber] = useState('')
  const [pin, setPin] = useState('')
  const [amount, setAmount] = useState('')

  const refresh = useCallback(async () => {
    setLoading(true)
    setError('')

    try {
      const [accountData, historyData] = await Promise.all([
        api.account(),
        api.history()
      ])

      setAccount(accountData)
      setHistory(historyData)
    } catch (err) {
      setError(err.status === 401
        ? 'Session expired. Please sign in again.'
        : 'Unable to load account information.')
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    let active = true

    Promise.all([
      api.account(),
      api.history()
    ])
      .then(([accountData, historyData]) => {
        if (!active) return
        setAccount(accountData)
        setHistory(historyData)
      })
      .catch(err => {
        if (!active) return
        setError(err.status === 401
          ? 'Session expired. Please sign in again.'
          : 'Unable to load account information.')
      })
      .finally(() => {
        if (active) setLoading(false)
      })

    return () => {
      active = false
    }
  }, [])

  async function handleTopup(event) {
    event.preventDefault()
    setBusy(true)
    setError('')
    setNotice('')

    try {
      const result = await api.topup(
        cardNumber, pin, Number(amount)
      )

      if (result.status === 'SUCCESS') {
        setNotice(
          `Top-up successful. Reference: ${result.referenceId}`
        )
        setAmount('')
        setCardNumber('')
        await refresh()
      } else {
        setError(result.message || 'Transaction declined.')
        await refresh()
        setError(result.message || 'Transaction declined.')
      }
    } catch (err) {
      setError(
        err.status === 403
          ? 'Account verification failed.'
          : 'Transaction could not be confirmed. Check history before retrying.'
      )
    } finally {
      setPin('')
      setBusy(false)
    }
  }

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
          disabled={busy}
        >
          <LogOut size={17} />
          Sign out
        </button>
      </header>

      <section className="dashboard-content">
        <div className="dashboard-heading">
          <div>
            <span className="eyebrow">
              PERSONAL BANKING
            </span>
            <h1>Welcome, {user.displayName}</h1>
            <p>Manage your finances in one place.</p>
          </div>

          <button
            className="secondary-button"
            onClick={refresh}
            disabled={loading || busy}
          >
            <RefreshCw size={17} />
            Refresh
          </button>
        </div>

        {error && (
          <div className="error-message" role="alert">
            {error}
          </div>
        )}

        {notice && (
          <div className="success-message" role="status">
            {notice}
          </div>
        )}

        <div className="account-grid">
          <article className="balance-panel">
            <Wallet size={30} />
            <p>Available balance</p>

            <h2>
              {account ? money(account.balance) : '—'}
            </h2>

            <small>
              {loading ? 'Updating account...' :
                'NovaLedger demo account'}
            </small>
          </article>

          <article className="virtual-card dashboard-card">
            <div className="card-top">
              <strong>NovaLedger</strong>
              <CreditCard />
            </div>

            <Cpu size={35} />

            <div className="card-number">
              {account?.maskedCard || '•••• •••• •••• ••••'}
            </div>

            <small>{account?.holderName || 'ACCOUNT HOLDER'}</small>
          </article>
        </div>

        <section className="dashboard-panel">
          <h2><PlusCircle size={22} /> Top up balance</h2>
          <p>Verify your card to add funds to your demo account.</p>

          <form className="topup-form" onSubmit={handleTopup}>
            <label>
              Card number
              <input
                value={cardNumber}
                onChange={e => setCardNumber(e.target.value)}
                inputMode="numeric"
                pattern="[0-9]{16}"
                maxLength={16}
                placeholder="16-digit card number"
                required
                disabled={busy}
              />
            </label>

            <label>
              PIN
              <input
                type="password"
                inputMode="numeric"
                pattern="[0-9]{4}"
                maxLength={4}
                value={pin}
                onChange={e => setPin(e.target.value)}
                placeholder="4-digit PIN"
                required
                disabled={busy}
              />
            </label>

            <label>
              Amount
              <input
                type="number"
                min="0.01"
                max="1000000"
                step="0.01"
                value={amount}
                onChange={e => setAmount(e.target.value)}
                placeholder="0.00"
                required
                disabled={busy}
              />
            </label>

            <button
              className="primary-button"
              disabled={busy || !account}
            >
              {busy ? 'Processing...' : 'Add funds'}
            </button>
          </form>
        </section>

        <section className="dashboard-panel">
          <h2>Transaction history</h2>
          <p>Your personal account activity.</p>

          <div className="transaction-table">
            <table>
              <thead>
                <tr>
                  <th>Transaction</th>
                  <th>Date</th>
                  <th>Amount</th>
                  <th>Status</th>
                  <th>Details</th>
                </tr>
              </thead>

              <tbody>
                {history.map(tx => (
                  <tr key={tx.referenceId}>
                    <td>
                      <div className="transaction-type">
                        {tx.type?.toLowerCase() === 'topup'
                          ? <ArrowDownLeft size={18} />
                          : <ArrowUpRight size={18} />}
                        {tx.type}
                      </div>
                    </td>

                    <td>
                      {new Date(tx.timestamp).toLocaleString()}
                    </td>

                    <td>
                      {tx.amount == null ? '—' : money(tx.amount)}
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
                  </tr>
                ))}
              </tbody>
            </table>

            {!history.length && (
              <p className="empty-state">
                {loading ? 'Loading transactions...' :
                  'No transactions available.'}
              </p>
            )}
          </div>
        </section>

        <footer className="dashboard-footer">
          <ShieldCheck size={16} />
          NovaLedger · Banking demonstration
        </footer>
      </section>
    </main>
  )
}
