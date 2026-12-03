import { useEffect, useState } from 'react'
import { api } from '../api/client'
import { useAuth } from '../auth/AuthContext'
import Field from '../components/Field'
import Form from '../components/Form'

const MAX_SIMILARES = 5

export default function Personalizar() {
  const { user } = useAuth()
  const [experiencias, setExperiencias] = useState([])
  const [similares, setSimilares] = useState([])

  useEffect(() => {
    api('/experiencias?size=100').then((page) => setExperiencias(page.content))
  }, [])

  const toggle = (id) =>
    setSimilares((s) => (s.includes(id) ? s.filter((x) => x !== id) : s.length < MAX_SIMILARES ? [...s, id] : s))

  const enviar = (data) =>
    api('/personalizar', { method: 'POST', body: { ...Object.fromEntries(data), experienciasSimilares: similares } })

  // key: remonta el formulario cuando carga el usuario para precargar sus datos
  return (
    <Form key={user?.id} onSubmit={enviar} submitLabel="Enviar" success="Solicitud enviada, te contactaremos pronto">
      <h1>Personaliza tu experiencia</h1>
      <Field label="Nombre" name="nombre" required maxLength={50} defaultValue={user?.nombre} />
      <Field label="Apellidos" name="apellidos" required maxLength={100} defaultValue={user?.apellidos} />
      <Field label="Teléfono" name="telefono" type="tel" maxLength={20} defaultValue={user?.telefono} />
      <Field label="Email" name="email" type="email" required maxLength={100} defaultValue={user?.email} />
      <Field label="¿Qué experiencia tienes en mente?" name="descripcion" textarea required maxLength={2000} />
      <fieldset className="flex flex-col gap-2 text-left text-sm">
        <legend>Experiencias similares (máx. {MAX_SIMILARES})</legend>
        {experiencias.map((e) => (
          <label key={e.id} className="flex items-center gap-2">
            <input type="checkbox" checked={similares.includes(e.id)} onChange={() => toggle(e.id)} />
            {e.titulo} <span className="text-gray-500">· {e.localizacion}</span>
          </label>
        ))}
      </fieldset>
    </Form>
  )
}
