import { useState, useEffect, lazy, Suspense } from 'react'
import Login from './pages/Login'
import { api } from './services/api'
import './App.css'

const CustomerDashboard = lazy(
  () => import('./pages/CustomerDashboard')
)

const AdminDashboard = lazy(
  () => import('./pages/AdminDashboard')
)

export default function App() {
  const [user, setUser] = useState(null)
  const [checking, setChecking] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true

    api.me()
      .then(data => {
        if (active) setUser(data)
      })
      .catch(() => {
        if (active) setUser(null)
      })
      .finally(() => {
        if (active) setChecking(false)
      })

    return () => {
      active = false
    }
  }, [])

  async function logout() {
    try {
      await api.logout()
      setUser(null)
      setError('')
    } catch {
      setError('Logout failed. Please try again.')
    }
  }

  if (checking) {
    return (
      <div className="loading-screen">
        Loading NovaLedger...
      </div>
    )
  }

  if (!user) {
    return <Login onLogin={setUser} />
  }

  return (
    <>
      {error && (
        <div className="error-message" role="alert">
          {error}
        </div>
      )}

      <Suspense fallback={
        <div className="loading-screen">
          Loading dashboard...
        </div>
      }>
      {user.role === 'CUSTOMER' ? (
        <CustomerDashboard
          user={user}
          onLogout={logout}
        />
      ) : user.role === 'ADMIN' ? (
        <AdminDashboard
          user={user}
          onLogout={logout}
        />
      ) : (
        <main className="welcome-screen">
          <h1>Access denied</h1>
          <p>Unrecognized account role.</p>
          <button
            className="primary-button"
            onClick={logout}
          >
            Sign out
          </button>
        </main>
      )}
      </Suspense>
    </>
  )
}
