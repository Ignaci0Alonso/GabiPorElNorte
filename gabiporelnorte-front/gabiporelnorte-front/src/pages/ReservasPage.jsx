import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { api, errorMessage } from '../api/client'
import { useAuth } from '../auth/AuthContext'

// Reutilizada: /reservas/me (usuario) y /reservas (administrador)
export default function ReservasPage({ titulo, endpoint }) {
  const { isAdmin } = useAuth()
  const [reservas, setReservas] = useState([])
  const [error, setError] = useState(null)

  const cargar = () => {
    api(`${endpoint}?size=100&sort=fechaReserva,desc`)
      .then((page) => setReservas(page.content))
      .catch((e) => setError(errorMessage(e)))
  }

  useEffect(cargar, [endpoint])

  const confirmar = (id) =>
    api(`/reservas/${id}/confirmar`, { method: 'PUT' }).then(cargar).catch((e) => setError(errorMessage(e)))

  // Acciones de administrador solo en la vista general
  const gestionar = isAdmin && endpoint === '/reservas'

  return (
    <section className="flex flex-col gap-4 p-4">
      <h1>{titulo}</h1>
      {gestionar && <Link to="/admin/reservas/nueva" className="self-start rounded bg-black px-4 py-2 text-white">Nueva reserva</Link>}
      {error && <p className="text-red-600">{error}</p>}
      {!error && reservas.length === 0 && <p>No hay reservas</p>}
      <div className="overflow-x-auto">
        <table className="w-full text-left text-sm">
          <thead>
            <tr className="border-b border-gray-300">
              <th className="p-2">Fecha</th>
              <th className="p-2">Código</th>
              <th className="p-2">Cliente</th>
              <th className="p-2">Personas</th>
              <th className="p-2">Precio</th>
              <th className="p-2">Estado</th>
              {gestionar && <th className="p-2"></th>}
            </tr>
          </thead>
          <tbody>
            {reservas.map((r) => (
              <tr key={r.id} className="border-b border-gray-200">
                <td className="p-2">{r.fechaReserva}</td>
                <td className="p-2">{r.codigoReserva}</td>
                <td className="p-2">{r.nombreCliente} {r.apellidoCliente}</td>
                <td className="p-2">{r.numeroPersonas}</td>
                <td className="p-2">{r.precioReserva ?? '-'}</td>
                <td className="p-2">{r.enEspera ? 'En espera' : 'Confirmada'}</td>
                {gestionar && (
                  <td className="flex gap-3 p-2">
                    {r.enEspera && <button onClick={() => confirmar(r.id)} className="underline">Confirmar</button>}
                    <Link to={`/admin/reservas/${r.id}`} className="underline">Editar</Link>
                  </td>
                )}
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  )
}
