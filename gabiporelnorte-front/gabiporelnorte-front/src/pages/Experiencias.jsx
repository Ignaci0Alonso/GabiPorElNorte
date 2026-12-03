import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { api, errorMessage } from '../api/client'
import { useAuth } from '../auth/AuthContext'
import ExperienciaInfo from '../components/ExperienciaInfo'
import ReservarAirbnb from '../components/ReservarAirbnb'

export default function Experiencias() {
  const { isAdmin } = useAuth()
  const [filtro, setFiltro] = useState({ tituloLike: '', localizacionLike: '' })
  const [experiencias, setExperiencias] = useState([])
  const [error, setError] = useState(null)

  const cargar = () => {
    const params = new URLSearchParams({ ...filtro, size: 50 })
    api(`/experiencias?${params}`)
      .then((page) => setExperiencias(page.content))
      .catch((e) => setError(errorMessage(e)))
  }

  useEffect(cargar, [filtro])

  const eliminar = (id) => {
    if (confirm('¿Desactivar la experiencia?')) {
      api(`/experiencias/${id}`, { method: 'DELETE' }).then(cargar).catch((e) => setError(errorMessage(e)))
    }
  }

  return (
    <section className="flex flex-col gap-4 p-4">
      <div className="flex flex-col gap-2 sm:flex-row">
        <input placeholder="Buscar" value={filtro.tituloLike} className="flex-1 rounded border border-gray-300 px-3 py-2"
          onChange={(e) => setFiltro({ ...filtro, tituloLike: e.target.value })} />
        <input placeholder="Localización" value={filtro.localizacionLike} className="flex-1 rounded border border-gray-300 px-3 py-2"
          onChange={(e) => setFiltro({ ...filtro, localizacionLike: e.target.value })} />
      </div>
      {error && <p className="text-red-600">{error}</p>}
      <ul className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
        {experiencias.map((e) => (
          <li key={e.id} className={`flex flex-col gap-2 rounded border border-gray-200 p-4 text-left ${e.activa ? '' : 'opacity-50'}`}>
            <ExperienciaInfo experiencia={e} />
            <p>{e.resumen}</p>
            <div className="mt-auto flex flex-wrap gap-3 text-sm">
              <Link to={`/experiencias/${e.id}`} className="underline">Ver más</Link>
              <ReservarAirbnb url={e.url} />
              {isAdmin && <Link to={`/admin/experiencias/${e.id}`} className="underline">Editar</Link>}
              {isAdmin && e.activa && <button onClick={() => eliminar(e.id)} className="text-red-600 underline">Eliminar</button>}
            </div>
          </li>
        ))}
      </ul>
    </section>
  )
}
