import { Link } from 'react-router'

export default function Home() {
  return (
    <section className="flex flex-col items-center gap-6 p-8">
      <h1>Gabi por el Norte</h1>
      <p>Experiencias de turismo por el norte.</p>
      <div className="flex flex-wrap justify-center gap-4">
        <Link to="/experiencias" className="rounded bg-black px-4 py-2 text-white">Ver experiencias</Link>
        <Link to="/personalizar" className="rounded border border-black px-4 py-2">Personalizar experiencia</Link>
      </div>
    </section>
  )
}
