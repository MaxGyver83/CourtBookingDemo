export type Court = {
  id: string
  name: string
  surface: string
  indoor: boolean
  active: boolean
}

export type Booking = {
  id: string
  courtId: string
  memberName: string
  date: string
  startTime: string
  endTime: string
  status: 'CONFIRMED' | 'CANCELLED'
}

export type AvailabilitySlot = {
  courtId: string
  startTime: string
  endTime: string
  available: boolean
}

export type AvailabilityResponse = {
  date: string
  slots: AvailabilitySlot[]
}
