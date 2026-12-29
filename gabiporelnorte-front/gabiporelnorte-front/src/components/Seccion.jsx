// Seccion de la pagina principal con imagen de fondo que se desplaza con ella
export default function Seccion({ id, fondo, children }) {
  return (
    <section id={id} className="relative isolate flex min-h-svh scroll-mt-24 flex-col justify-center p-4">
      <img src={fondo} alt="" loading="lazy" className="absolute inset-0 -z-10 h-full w-full object-cover" />
      <div className="mx-auto w-full max-w-5xl rounded bg-(--bg)/85 py-4">{children}</div>
    </section>
  )
}
