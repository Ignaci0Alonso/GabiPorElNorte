import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router'
import { api } from '../api/client'
import Field from '../components/Field'
import Form from '../components/Form'

const selectClass = 'rounded border border-gray-300 px-3 py-2 text-base'

// Los <select> llevan key = numero de opciones: se remontan al cargar las opciones para aplicar defaultValue

// Reutilizado: el admin carga (/admin/reservas/nueva) y edita (/admin/reservas/:id) la reserva de Airbnb de un usuario
export default function ReservaForm() {
  const { id } = useParams()
  const navigate = useNavigate()
  const [reserva, setReserva] = useState(id ? null : {})
  const [experiencias, setExperiencias] = useState([])
  const [usuarios, setUsuarios] = useState([])

  useEffect(() => {
    api('/experiencias?size=100').then((page) => setExperiencias(page.content))
    api('/usuarios?size=500&sort=username').then((page) => setUsuarios(page.content))
    if (id) api(`/reservas/${id}`).then(setReserva)
  }, [id])

  // Al elegir usuario se rellenan sus datos de contacto
  const rellenarCliente = (e) => {
    const usuario = usuarios.find((u) => u.id === e.target.value)
    if (!usuario) return
    const form = e.target.form
    form.nombreCliente.value = usuario.nombre ?? ''
    form.apellidoCliente.value = usuario.apellidos ?? ''
    form.emailCliente.value = usuario.email
    form.telefonoCliente.value = usuario.telefono ?? ''
  }

  const guardar = (data) => {
    const body = {
      ...Object.fromEntries(data),
      usuarioId: data.get('usuarioId') || null,
      telefonoCliente: data.get('telefonoCliente') || null,
      numeroPersonas: Number(data.get('numeroPersonas')),
      precioReserva: data.get('precioReserva') ? Number(data.get('precioReserva')) : null,
      enEspera: data.get('enEspera') === 'on',
    }
    return api(id ? `/reservas/${id}` : '/reservas', { method: id ? 'PUT' : 'POST', body })
      .then(() => navigate('/admin/reservas'))
  }

  if (!reserva) return null

  return (
    <Form onSubmit={guardar} submitLabel="Guardar">
      <h1>{id ? 'Editar reserva' : 'Nueva reserva'}</h1>
      <label className="flex flex-col gap-1 text-left text-sm">
        <span>Experiencia *</span>
        <select key={experiencias.length} name="experienciaId" required defaultValue={reserva.experienciaId ?? ''} className={selectClass}>
          <option value="" disabled>Selecciona una experiencia</option>
          {experiencias.map((e) => <option key={e.id} value={e.id}>{e.titulo} · {e.localizacion}</option>)}
        </select>
      </label>
      <label className="flex flex-col gap-1 text-left text-sm">
        <span>Usuario</span>
        <select key={usuarios.length} name="usuarioId" defaultValue={reserva.usuarioId ?? ''} onChange={rellenarCliente} className={selectClass}>
          <option value="">Sin usuario</option>
          {usuarios.map((u) => <option key={u.id} value={u.id}>{u.username} · {u.email}</option>)}
        </select>
      </label>
      <Field label="Código de Airbnb" name="codigoReserva" required maxLength={20} defaultValue={reserva.codigoReserva} />
      <Field label="Fecha" name="fechaReserva" type="date" required defaultValue={reserva.fechaReserva} />
      <Field label="Nombre del cliente" name="nombreCliente" required maxLength={20} defaultValue={reserva.nombreCliente} />
      <Field label="Apellido del cliente" name="apellidoCliente" required maxLength={20} defaultValue={reserva.apellidoCliente} />
      <Field label="Email del cliente" name="emailCliente" type="email" required maxLength={50} defaultValue={reserva.emailCliente} />
      <Field label="Teléfono del cliente" name="telefonoCliente" type="tel" maxLength={20} defaultValue={reserva.telefonoCliente} />
      <Field label="Personas" name="numeroPersonas" type="number" min={1} required defaultValue={reserva.numeroPersonas ?? 1} />
      <Field label="Precio (€)" name="precioReserva" type="number" min={0} defaultValue={reserva.precioReserva} />
      <label className="flex items-center gap-2 text-sm">
        <input type="checkbox" name="enEspera" defaultChecked={reserva.enEspera ?? true} /> En espera de confirmar
      </label>
    </Form>
  )
}
