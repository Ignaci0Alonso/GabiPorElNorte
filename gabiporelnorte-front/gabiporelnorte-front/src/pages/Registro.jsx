import { api } from '../api/client'
import Field from '../components/Field'
import Form from '../components/Form'

export default function Registro() {
  const registrar = (data) => api('/auth/registro', { method: 'POST', body: Object.fromEntries(data) })

  return (
    <Form onSubmit={registrar} submitLabel="Registrarse" success="Te hemos enviado un email para confirmar la cuenta">
      <h1>Registrarse</h1>
      <Field label="Usuario" name="username" required maxLength={20} autoComplete="username" />
      <Field label="Email" name="email" type="email" required maxLength={100} />
      <Field label="Contraseña" name="password" type="password" required minLength={8} maxLength={72} autoComplete="new-password" />
      <Field label="Nombre" name="nombre" maxLength={50} />
      <Field label="Apellidos" name="apellidos" maxLength={100} />
      <Field label="Teléfono" name="telefono" type="tel" maxLength={20} />
    </Form>
  )
}
