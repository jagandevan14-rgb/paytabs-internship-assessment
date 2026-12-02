import { useState } from 'react'
import {
  Landmark, ShieldCheck, CreditCard,
  UserRound, LockKeyhole, ArrowRight,
  LoaderCircle, Eye, EyeOff, Cpu
} from 'lucide-react'

import { api } from '../services/api'

export default function Login({ onLogin }) {
  const [mode, setMode] = useState('customer')
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [visible, setVisible] = useState(false)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  function changeMode(nextMode) {
    setMode(nextMode)
    setUsername('')
    setPassword('')
    setVisible(false)
    setError('')
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setLoading(true)
    setError('')

    try {
      await api.login(username.trim(), password)
      const user = await api.me()
      setPassword('')
      onLogin(user)
    } catch (err) {
      setError(
        err.status === 401
          ? 'Invalid login credentials.'
          : 'Unable to sign in. Please try again.'
      )
    } finally {
      setLoading(false)
    }
  }

  return (
    <main className="login-layout">
      <section className="brand-panel">
        <div className="brand-logo">
          <Landmark size={32} />
          <span>NovaLedger</span>
        </div>

        <div className="brand-content">
          <span className="eyebrow">
            NEXT GENERATION BANKING
          </span>

          <h1>Banking,<br />reimagined.</h1>

          <p>
            Your money. Your decisions.
            A smarter banking experience built
            around simplicity and security.
          </p>

          <div className="virtual-card">
            <div className="card-top">
              <strong>NovaLedger</strong>
              <CreditCard />
            </div>

            <Cpu size={38} />

            <div className="card-number">
              •••• •••• •••• 1001
            </div>

            <small>VIRTUAL BANKING CARD</small>
          </div>

          <div className="security-note">
            <ShieldCheck size={20} />
            Protected account access
          </div>
        </div>

        <footer>
          NovaLedger © {new Date().getFullYear()}
          {' '}· Banking demonstration
        </footer>
      </section>

      <section className="login-panel">
        <div className="login-box">
          <div className="login-icon">
            <LockKeyhole size={28} />
          </div>

          <h2>Welcome back</h2>
          <p>Sign in to your NovaLedger account.</p>

          <div className="mode-switch">
            <button
              type="button"
              disabled={loading}
              className={mode === 'customer' ? 'active' : ''}
              onClick={() => changeMode('customer')}
            >
              <UserRound size={18} />
              Customer
            </button>

            <button
              type="button"
              disabled={loading}
              className={mode === 'admin' ? 'active' : ''}
              onClick={() => changeMode('admin')}
            >
              <ShieldCheck size={18} />
              Super Admin
            </button>
          </div>

          <form onSubmit={handleSubmit}>
            <label htmlFor="username">
              {mode === 'customer'
                ? 'Card number'
                : 'Admin username'}
            </label>

            <input
              id="username"
              value={username}
              onChange={e => setUsername(e.target.value)}
              placeholder={mode === 'customer'
                ? 'Enter 16-digit card number'
                : 'Enter username'}
              inputMode={mode === 'customer'
                ? 'numeric' : 'text'}
              maxLength={mode === 'customer' ? 16 : 100}
              pattern={mode === 'customer'
                ? '[0-9]{16}' : undefined}
              autoComplete="username"
              required
              disabled={loading}
            />

            <label htmlFor="password">
              {mode === 'customer' ? 'PIN' : 'Password'}
            </label>

            <div className="password-field">
              <input
                id="password"
                type={visible ? 'text' : 'password'}
                value={password}
                onChange={e => setPassword(e.target.value)}
                placeholder={mode === 'customer'
                  ? 'Enter 4-digit PIN'
                  : 'Enter password'}
                maxLength={mode === 'customer' ? 4 : 72}
                pattern={mode === 'customer'
                  ? '[0-9]{4}' : undefined}
                inputMode={mode === 'customer'
                  ? 'numeric' : 'text'}
                autoComplete="current-password"
                required
                disabled={loading}
              />

              <button
                type="button"
                aria-label={visible
                  ? 'Hide password' : 'Show password'}
                onClick={() => setVisible(!visible)}
              >
                {visible ? <EyeOff size={18} />
                  : <Eye size={18} />}
              </button>
            </div>

            {error && (
              <div className="error-message" role="alert">
                {error}
              </div>
            )}

            <button
              className="primary-button"
              disabled={loading}
              type="submit"
            >
              {loading ? (
                <>
                  <LoaderCircle className="spinner" />
                  Signing in...
                </>
              ) : (
                <>
                  Sign in
                  <ArrowRight size={18} />
                </>
              )}
            </button>
          </form>

          <div className="login-footer">
            <ShieldCheck size={16} />
            Secure session authentication
          </div>
        </div>
      </section>
    </main>
  )
}
