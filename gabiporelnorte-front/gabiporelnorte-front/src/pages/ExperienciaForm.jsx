import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router'
import { api } from '../api/client'
import Field from '../components/Field'
import Form from '../components/Form'

// Reutilizado: crear (/admin/experiencias/nueva) y editar (/admin/experiencias/:id)
export default function ExperienciaForm() {
  const { id } = useParams()
  const navigate = useNavigate()
  const [experiencia, setExperiencia] = useState(id ? null : {})

  useEffect(() => {
    if (id) api(`/experiencias/${id}`).then(setExperiencia)
  }, [id])

  const guardar = (data) => {
    const body = {
      ...Object.fromEntries(data),
      precio: Number(data.get('precio')),
      duracion: Number(data.get('duracion')),
      etiquetas: data.get('etiquetas').split(',').map((t) => t.trim()).filter(Boolean),
      activa: data.get('activa') === 'on',
    }
    return api(id ? `/experiencias/${id}` : '/experiencias', { method: id ? 'PUT' : 'POST', body })
      .then(() => navigate('/#experiencias'))
  }

  if (!experiencia) return null

  return (
    <Form onSubmit={guardar} submitLabel="Guardar">
      <h1>{id ? 'Editar experiencia' : 'Nueva experiencia'}</h1>
      <Field label="Título" name="titulo" required maxLength={50} defaultValue={experiencia.titulo} />
      <Field label="Resumen" name="resumen" required maxLength={200} defaultValue={experiencia.resumen} />
      <Field label="Descripción" name="descripcion" textarea required maxLength={2000} defaultValue={experiencia.descripcion} />
      <Field label="Localización" name="localizacion" required maxLength={20} defaultValue={experiencia.localizacion} />
      <Field label="URL de la imagen" name="imagen" type="url" required defaultValue={experiencia.imagen} />
      <Field label="URL de Airbnb" name="url" type="url" required defaultValue={experiencia.url} />
      <Field label="Precio (€)" name="precio" type="number" min={0} step="0.01" required defaultValue={experiencia.precio} />
      <Field label="Duración (horas)" name="duracion" type="number" min={1} required defaultValue={experiencia.duracion} />
      <Field label="Etiquetas (separadas por comas)" name="etiquetas" defaultValue={experiencia.etiquetas?.join(', ')} />
      <label className="flex items-center gap-2 text-sm">
        <input type="checkbox" name="activa" defaultChecked={experiencia.activa ?? true} /> Activa
      </label>
    </Form>
  )
}
