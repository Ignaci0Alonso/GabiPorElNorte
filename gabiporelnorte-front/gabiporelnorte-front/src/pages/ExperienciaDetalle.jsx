import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import { api, errorMessage } from '../api/client'
import ExperienciaInfo from '../components/ExperienciaInfo'
import ReservarAirbnb from '../components/ReservarAirbnb'

export default function ExperienciaDetalle() {
  const { id } = useParams()
  const [experiencia, setExperiencia] = useState(null)
  const [error, setError] = useState(null)

  useEffect(() => {
    api(`/experiencias/${id}`).then(setExperiencia).catch((e) => setError(errorMessage(e)))
  }, [id])

  if (error) return <p className="p-8 text-red-600">{error}</p>
  if (!experiencia) return null

  return (
    <article className="mx-auto flex w-full max-w-3xl flex-col gap-4 p-4 text-left">
      <ExperienciaInfo experiencia={experiencia} />
      <p className="whitespace-pre-line">{experiencia.descripcion}</p>
      {experiencia.etiquetas?.length > 0 && <p className="text-sm text-gray-500">{experiencia.etiquetas.join(' · ')}</p>}
      <div className="flex flex-wrap gap-4">
        <ReservarAirbnb url={experiencia.url} className="rounded bg-black px-4 py-2 text-white" />
        <Link to="/#personalizar" className="rounded border border-black px-4 py-2">Personalizar experiencia</Link>
      </div>
    </article>
  )
}
