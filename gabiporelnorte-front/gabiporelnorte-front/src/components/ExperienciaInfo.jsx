// Reutilizado: tarjeta del listado y vista de detalle
export default function ExperienciaInfo({ experiencia }) {
  const { titulo, imagen, localizacion, duracion, precio } = experiencia
  return (
    <>
      <img src={imagen} alt={titulo} className="aspect-video w-full rounded object-cover" />
      <h2>{titulo}</h2>
      <p className="text-sm">{localizacion} · {duracion} h{precio != null && ` · ${precio} €`}</p>
    </>
  )
}
