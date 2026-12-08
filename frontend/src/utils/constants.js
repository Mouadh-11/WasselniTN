export const POST_TYPE = { OFFER: 'OFFER', REQUEST: 'REQUEST' }
export const POST_STATUS = { ACTIVE: 'ACTIVE', FULL: 'FULL', CANCELLED: 'CANCELLED', IN_PROGRESS: 'IN_PROGRESS', COMPLETED: 'COMPLETED' }

export const STATUS_LABELS = {
  ACTIVE: 'Actif', FULL: 'Complet', IN_PROGRESS: 'En cours', CANCELLED: 'Annulé', COMPLETED: 'Terminé'
}

export const STATUS_COLORS = {
  ACTIVE:    { bg: 'var(--color-accent-subtle)',  text: 'var(--color-accent-text)' },
  FULL:      { bg: '#FEF3C7',                      text: '#92400E' },
  IN_PROGRESS: { bg: '#DBEAFE',                  text: '#1E40AF' },
  CANCELLED: { bg: 'var(--color-danger-subtle)',   text: 'var(--color-danger)' },
  COMPLETED: { bg: 'var(--color-border)',          text: 'var(--color-text-muted)' },
}

export const PAGE_SIZE = 12
