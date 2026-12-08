// src/utils/formatDate.js
import { format, formatDistanceToNow, isToday, isTomorrow } from 'date-fns'
import { fr } from 'date-fns/locale'

export function formatDepartureDate(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  if (isToday(date))    return "Aujourd'hui"
  if (isTomorrow(date)) return 'Demain'
  return format(date, 'EEEE d MMMM', { locale: fr })
}

export function formatFullDate(dateStr) {
  if (!dateStr) return ''
  return format(new Date(dateStr), 'd MMMM yyyy', { locale: fr })
}

export function formatTime(timeStr) {
  if (!timeStr) return ''
  return timeStr.slice(0, 5)   // "HH:mm" from "HH:mm:ss"
}

export function formatRelative(dateStr) {
  if (!dateStr) return ''
  return formatDistanceToNow(new Date(dateStr), { addSuffix: true, locale: fr })
}

export function formatMessageTime(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  if (isToday(date)) return format(date, 'HH:mm')
  return format(date, 'd MMM, HH:mm', { locale: fr })
}
