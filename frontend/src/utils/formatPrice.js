export function formatPrice(price) {
  if (price == null) return 'Gratuit'
  if (Number(price) === 0) return 'Gratuit'
  return `${Number(price).toFixed(0)} DT`
}
