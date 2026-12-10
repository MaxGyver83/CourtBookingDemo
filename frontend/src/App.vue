<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { api } from './api/client'
import type { AvailabilitySlot, Booking, Court } from './types'

const today = new Date().toISOString().slice(0, 10)
const selectedDate = ref(today)
const courts = ref<Court[]>([])
const slots = ref<AvailabilitySlot[]>([])
const bookings = ref<Booking[]>([])
const loading = ref(false)
const error = ref<string | null>(null)
const memberName = ref('')
const bookingInProgress = ref<string | null>(null)

const slotsByCourt = computed(() => {
  const map = new Map<string, AvailabilitySlot[]>()
  for (const slot of slots.value) {
    const list = map.get(slot.courtId) ?? []
    list.push(slot)
    map.set(slot.courtId, list)
  }
  for (const list of map.values()) list.sort((a, b) => a.startTime.localeCompare(b.startTime))
  return map
})

async function loadData() {
  loading.value = true
  error.value = null
  try {
    const [courtData, availability, bookingData] = await Promise.all([
      courts.value.length ? Promise.resolve(courts.value) : api.getCourts(),
      api.getAvailability(selectedDate.value),
      api.getBookings(selectedDate.value),
    ])
    courts.value = courtData
    slots.value = availability.slots
    bookings.value = bookingData
  } catch (e) {
    error.value = e instanceof Error ? e.message : 'Failed to load data'
  } finally {
    loading.value = false
  }
}

function slotKey(slot: AvailabilitySlot) {
  return `${slot.courtId}-${slot.startTime}`
}

async function book(slot: AvailabilitySlot) {
  if (!memberName.value.trim()) {
    error.value = 'Please enter a member name before booking.'
    return
  }
  bookingInProgress.value = slotKey(slot)
  error.value = null
  try {
    await api.createBooking({
      courtId: slot.courtId,
      memberName: memberName.value.trim(),
      date: selectedDate.value,
      startTime: slot.startTime.slice(0, 5),
    })
    await loadData()
  } catch (e) {
    error.value = e instanceof Error ? e.message : 'Booking failed'
  } finally {
    bookingInProgress.value = null
  }
}

async function cancelBooking(id: string) {
  error.value = null
  try {
    await api.cancelBooking(id)
    await loadData()
  } catch (e) {
    error.value = e instanceof Error ? e.message : 'Cancellation failed'
  }
}

function courtName(courtId: string) {
  return courts.value.find((c) => c.id === courtId)?.name ?? 'Court'
}

function formatTime(value: string) {
  return value.slice(0, 5)
}

watch(selectedDate, loadData)
onMounted(loadData)
</script>

<template>
  <div class="min-h-screen">
    <header class="border-b border-slate-200 bg-white">
      <div class="mx-auto flex max-w-6xl items-center justify-between px-6 py-5">
        <div>
          <p class="text-sm font-medium uppercase tracking-wide text-brand-600">Tennis Club</p>
          <h1 class="text-2xl font-semibold text-slate-900">Court Booking</h1>
          <p class="mt-1 text-sm text-slate-500">Book 60-minute slots. REST frontend + gRPC-capable backend.</p>
        </div>
        <div class="rounded-lg bg-brand-50 px-4 py-2 text-sm text-brand-700">
          MVP demo
        </div>
      </div>
    </header>

    <main class="mx-auto max-w-6xl space-y-6 px-6 py-8">
      <section class="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
        <div class="flex flex-wrap items-end gap-4">
          <label class="block">
            <span class="mb-1 block text-sm font-medium text-slate-700">Date</span>
            <input
              v-model="selectedDate"
              type="date"
              class="rounded-lg border border-slate-300 px-3 py-2 text-sm shadow-sm focus:border-brand-500 focus:outline-none focus:ring-2 focus:ring-brand-500/20"
            />
          </label>
          <label class="block min-w-[260px] flex-1">
            <span class="mb-1 block text-sm font-medium text-slate-700">Member name</span>
            <input
              v-model="memberName"
              type="text"
              placeholder="e.g. Alex Meyer"
              class="w-full rounded-lg border border-slate-300 px-3 py-2 text-sm shadow-sm focus:border-brand-500 focus:outline-none focus:ring-2 focus:ring-brand-500/20"
            />
          </label>
          <button
            class="rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50"
            @click="loadData"
            :disabled="loading"
          >
            {{ loading ? 'Loading...' : 'Refresh' }}
          </button>
        </div>
        <p v-if="error" class="mt-4 rounded-lg border border-red-200 bg-red-50 px-3 py-2 text-sm text-red-700">
          {{ error }}
        </p>
      </section>

      <section class="grid gap-6 lg:grid-cols-2">
        <div
          v-for="court in courts"
          :key="court.id"
          class="rounded-xl border border-slate-200 bg-white p-5 shadow-sm"
        >
          <div class="mb-4 flex items-start justify-between gap-4">
            <div>
              <h2 class="text-lg font-semibold text-slate-900">{{ court.name }}</h2>
              <p class="text-sm text-slate-500">
                {{ court.surface.toLowerCase() }} · {{ court.indoor ? 'indoor' : 'outdoor' }}
              </p>
            </div>
            <span class="rounded-full bg-slate-100 px-2.5 py-1 text-xs font-medium text-slate-600">
              {{ (slotsByCourt.get(court.id) ?? []).filter(s => s.available).length }} free
            </span>
          </div>

          <div class="grid grid-cols-2 gap-2 sm:grid-cols-3">
            <button
              v-for="slot in (slotsByCourt.get(court.id) ?? [])"
              :key="slotKey(slot)"
              :disabled="!slot.available || bookingInProgress === slotKey(slot)"
              @click="book(slot)"
              class="rounded-lg border px-3 py-2 text-sm font-medium transition"
              :class="slot.available
                ? 'border-emerald-200 bg-emerald-50 text-emerald-800 hover:bg-emerald-100'
                : 'cursor-not-allowed border-slate-200 bg-slate-100 text-slate-400'"
            >
              <span>{{ formatTime(slot.startTime) }}</span>
              <span class="block text-xs font-normal">
                {{ slot.available ? (bookingInProgress === slotKey(slot) ? 'Booking...' : 'Available') : 'Booked' }}
              </span>
            </button>
          </div>
        </div>
      </section>

      <section class="rounded-xl border border-slate-200 bg-white p-5 shadow-sm">
        <div class="mb-4 flex items-center justify-between">
          <h2 class="text-lg font-semibold text-slate-900">Bookings for {{ selectedDate }}</h2>
          <span class="text-sm text-slate-500">{{ bookings.length }} booking(s)</span>
        </div>

        <div v-if="bookings.length === 0" class="rounded-lg border border-dashed border-slate-300 px-4 py-8 text-center text-sm text-slate-500">
          No bookings for this date yet.
        </div>

        <div v-else class="overflow-x-auto">
          <table class="min-w-full text-left text-sm">
            <thead class="border-b border-slate-200 text-slate-500">
              <tr>
                <th class="px-3 py-2 font-medium">Time</th>
                <th class="px-3 py-2 font-medium">Court</th>
                <th class="px-3 py-2 font-medium">Member</th>
                <th class="px-3 py-2 font-medium">Status</th>
                <th class="px-3 py-2 font-medium"></th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="booking in bookings" :key="booking.id" class="border-b border-slate-100">
                <td class="px-3 py-2">{{ formatTime(booking.startTime) }} - {{ formatTime(booking.endTime) }}</td>
                <td class="px-3 py-2">{{ courtName(booking.courtId) }}</td>
                <td class="px-3 py-2">{{ booking.memberName }}</td>
                <td class="px-3 py-2">
                  <span class="rounded-full bg-emerald-50 px-2 py-1 text-xs font-medium text-emerald-700">
                    {{ booking.status.toLowerCase() }}
                  </span>
                </td>
                <td class="px-3 py-2 text-right">
                  <button
                    class="rounded-md border border-slate-300 px-2.5 py-1.5 text-xs font-medium text-slate-700 hover:bg-slate-50"
                    @click="cancelBooking(booking.id)"
                  >
                    Cancel
                  </button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>
    </main>
  </div>
</template>
