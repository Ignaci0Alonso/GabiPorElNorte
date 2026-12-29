import { useEffect, useState } from 'react'
import { Link, useSearchParams } from 'react-router'
import { api } from '../api/client'

const MENSAJES = {
  cargando: 'Confirmando…',
  ok: 'Cuenta confirmada, ya puedes iniciar sesión',
  error: 'El enlace no es válido o ha caducado',
}

export default function Confirmar() {
  const [params] = useSearchParams()
  const [estado, setEstado] = useState('cargando')

  useEffect(() => {
    api(`/auth/confirmar?${new URLSearchParams({ token: params.get('token') ?? '' })}`, { method: 'POST' })
      .then(() => setEstado('ok'))
      .catch(() => setEstado('error'))
  }, [params])

  return (
    <section className="flex flex-col items-center gap-4 p-8">
      <p>{MENSAJES[estado]}</p>
      {estado === 'ok' && <Link to="/#login" className="underline">Iniciar sesión</Link>}
    </section>
  )
}
