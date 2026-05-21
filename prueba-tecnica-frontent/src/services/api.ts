const API_BASE = '/api'

async function request<T>(
  path: string,
  options: RequestInit = {},
): Promise<T> {
  const res = await fetch(`${API_BASE}${path}`, {
    credentials: 'include',
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...options.headers,
    },
  })

  if (!res.ok) {
    const error = await res.json().catch(() => ({}))
    throw new Error(error.message || `Error ${res.status}`)
  }

  if (res.status === 204 || res.headers.get('content-length') === '0') {
    return undefined as T
  }

  return res.json()
}

export interface User {
  userId: string
  username: string
  roles: string[]
}

export interface Lender {
  id: number
  name: string
}

export interface Appointment {
  id: number
  description: string
  totalQuotas: number
  availableQuotas: number
}

export interface Subscription {
  id: number
  name: string
}

export const api = {
  login: (username: string, password: string) =>
    request<User>('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ username, password }),
    }),

  register: (username: string, socialReason: string, password: string, roles: string[]) =>
    request<User>('/auth/register', {
      method: 'POST',
      body: JSON.stringify({ username, socialReason, password, roles }),
    }),

  getMe: () =>
    request<User>('/auth/me'),

  logout: () =>
    request<void>('/auth/logout', { method: 'POST' }),

  createAppointment: (totalQuotas: number, description: string) =>
    request<void>('/appointments', {
      method: 'POST',
      body: JSON.stringify({ totalQuotas, description }),
    }),

  getLenders: () =>
    request<Lender[]>('/lenders'),

  getLenderAppointments: (lenderId: number) =>
    request<Appointment[]>(`/lenders/${lenderId}/appointments`),

  requestQuota: (appointmentId: number) =>
    request<void>(`/quotas/${appointmentId}`, { method: 'POST' }),

  subscribe: (lenderId: number) =>
    request<void>('/subscribe', {
      method: 'POST',
      body: JSON.stringify({ lenderId }),
    }),

  getSubscriptions: () =>
    request<Subscription[]>('/subscribe/list'),
}
