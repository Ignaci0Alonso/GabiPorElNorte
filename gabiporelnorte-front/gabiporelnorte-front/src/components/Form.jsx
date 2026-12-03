import { useState } from 'react'
import { errorMessage } from '../api/client'

// Formulario reutilizable: gestiona envio, error y mensaje de exito
export default function Form({ onSubmit, submitLabel, success, children }) {
  const [estado, setEstado] = useState({ enviando: false, error: null, ok: false })

  const handleSubmit = (e) => {
    e.preventDefault()
    setEstado({ enviando: true, error: null, ok: false })
    Promise.resolve(onSubmit(new FormData(e.target)))
      .then(() => setEstado({ enviando: false, error: null, ok: true }))
      .catch((error) => setEstado({ enviando: false, error: errorMessage(error), ok: false }))
  }

  return (
    <form onSubmit={handleSubmit} className="mx-auto flex w-full max-w-xl flex-col gap-4 p-4">
      {children}
      {estado.error && <p className="text-red-600">{estado.error}</p>}
      {estado.ok && success && <p className="text-green-700">{success}</p>}
      <button disabled={estado.enviando} className="rounded bg-black px-4 py-2 text-white disabled:opacity-50">
        {submitLabel}
      </button>
    </form>
  )
}
