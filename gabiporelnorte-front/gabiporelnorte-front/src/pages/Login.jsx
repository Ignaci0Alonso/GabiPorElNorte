import { Link, useNavigate } from 'react-router'
import { useAuth } from '../auth/AuthContext'
import Field from '../components/Field'
import Form from '../components/Form'

const ERRORES = { 401: 'Usuario o contraseña incorrectos', 403: 'Confirma tu email antes de iniciar sesión' }

export default function Login() {
  const { login } = useAuth()
  const navigate = useNavigate()

  const entrar = (data) =>
    login(data.get('login'), data.get('password'))
      .then(() => navigate('/#inicio'))
      .catch((error) => {
        throw { data: { detail: ERRORES[error.status] }, status: error.status }
      })

  return (
    <Form onSubmit={entrar} submitLabel="Iniciar sesión">
      <h2>Iniciar sesión</h2>
      <Field label="Usuario o email" name="login" required autoComplete="username" />
      <Field label="Contraseña" name="password" type="password" required autoComplete="current-password" />
      <Link to="/#registro" className="text-sm underline">¿No tienes cuenta? Regístrate</Link>
    </Form>
  )
}
