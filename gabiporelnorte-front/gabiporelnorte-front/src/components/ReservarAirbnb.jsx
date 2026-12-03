// Unica conexion con Airbnb: abre la experiencia en Airbnb
export default function ReservarAirbnb({ url, className = 'underline' }) {
  return <a href={url} target="_blank" rel="noreferrer" className={className}>Reservar en Airbnb</a>
}
