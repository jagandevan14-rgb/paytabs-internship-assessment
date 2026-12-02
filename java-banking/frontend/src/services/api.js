const REQUEST_TIMEOUT = 30000

async function request(path, options = {}) {
  const controller = new AbortController()

  const timeout = setTimeout(
    () => controller.abort(),
    REQUEST_TIMEOUT
  )

  try {
    const response = await fetch(path, {
      ...options,
      credentials: 'same-origin',
      signal: controller.signal,
      cache: 'no-store',
    })

    const data = await response.json().catch((error) => {
      if (controller.signal.aborted) {
        throw error
      }
      return null
    })

    if (!response.ok) {
      const error = new Error(
        data?.message || `Request failed (${response.status})`
      )

      error.status = response.status
      throw error
    }

    if (data === null) {
      throw new Error('Invalid response from banking service.')
    }

    return data

  } catch (error) {
    if (controller.signal.aborted) {
      throw new Error(
        'Request timed out. Verify transaction history before retrying.',
        { cause: error }
      )
    }

    if (error instanceof TypeError) {
      throw new Error(
        'Unable to connect to NovaLedger. Check your connection.',
        { cause: error }
      )
    }

    throw error

  } finally {
    clearTimeout(timeout)
  }
}

async function csrfHeaders() {
  const csrf = await request('/api/auth/csrf')

  if (!csrf?.headerName || !csrf?.token) {
    throw new Error('Unable to establish a secure session.')
  }

  return {
    [csrf.headerName]: csrf.token,
  }
}

export const api = {
  health: () => request('/health'),

  login: async (username, password) =>
    request('/api/auth/login', {
      method: 'POST',
      headers: {
        ...(await csrfHeaders()),
        'Content-Type': 'application/x-www-form-urlencoded',
      },
      body: new URLSearchParams({ username, password }),
    }),

  me: () => request('/api/auth/me'),

  logout: async () =>
    request('/api/auth/logout', {
      method: 'POST',
      headers: await csrfHeaders(),
    }),

  account: () => request('/api/customer/account'),

  history: () => request('/api/customer/history'),

  topup: async (cardNumber, pin, amount) =>
    request('/api/customer/topup', {
      method: 'POST',
      headers: {
        ...(await csrfHeaders()),
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        card_number: cardNumber,
        pin,
        amount,
        type: 'topup',
      }),
    }),

  adminTransactions: () =>
    request('/api/admin/transactions'),

  adminSummary: () =>
    request('/api/admin/summary'),
}
