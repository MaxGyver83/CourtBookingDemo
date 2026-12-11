import type { AvailabilityResponse, Booking, Court } from '../types'

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8081'

async function request<T>(path: string, options?: RequestInit): Promise<T> {
  const res = await fetch(`${API_BASE}${path}`, {
    headers: { 'Content-Type': 'application/json', ...(options?.headers ?? {}) },
    ...options,
  })
  if (!res.ok) {
    const body = await res.json().catch(() => ({}))
    throw new Error(body.message ?? `Request failed (${res.status})`)
  }
  if (res.status === 204) return undefined as T
  return res.json() as Promise<T>
}

export const api = {
  getCourts: () => request<Court[]>('/api/courts'),
  getAvailability: (date: string) => request<AvailabilityResponse>(`/api/availability?date=${encodeURIComponent(date)}`),
  getBookings: (date: string) => request<Booking[]>(`/api/bookings?date=${encodeURIComponent(date)}`),
  createBooking: (payload: { courtId: string; memberName: string; date: string; startTime: string }) =>
    request<Booking>('/api/bookings', { method: 'POST', body: JSON.stringify(payload) }),
  cancelBooking: (id: string) => request<Booking>(`/api/bookings/${id}`, { method: 'DELETE' }),
}
