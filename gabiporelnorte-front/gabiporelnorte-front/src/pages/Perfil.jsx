import { api } from '../api/client'
import { useAuth } from '../auth/AuthContext'
import Field from '../components/Field'
import Form from '../components/Form'

export default function Perfil() {
  const { user, refresh } = useAuth()

  const guardar = (data) => api('/usuarios/me', { method: 'PUT', body: Object.fromEntries(data) }).then(refresh)

  const cambiarPassword = (data) => api('/usuarios/me/password', { method: 'PUT', body: Object.fromEntries(data) })

  return (
    <>
      <Form onSubmit={guardar} submitLabel="Guardar" success="Perfil actualizado">
        <h1>Perfil</h1>
        <p className="text-left text-sm">{user.username} · {user.email}</p>
        <Field label="Nombre" name="nombre" maxLength={50} defaultValue={user.nombre} />
        <Field label="Apellidos" name="apellidos" maxLength={100} defaultValue={user.apellidos} />
        <Field label="Teléfono" name="telefono" type="tel" maxLength={20} defaultValue={user.telefono} />
      </Form>
      <Form onSubmit={cambiarPassword} submitLabel="Cambiar contraseña" success="Contraseña cambiada">
        <h2>Contraseña</h2>
        <Field label="Actual" name="actual" type="password" required autoComplete="current-password" />
        <Field label="Nueva" name="nueva" type="password" required minLength={8} maxLength={72} autoComplete="new-password" />
      </Form>
    </>
  )
}
