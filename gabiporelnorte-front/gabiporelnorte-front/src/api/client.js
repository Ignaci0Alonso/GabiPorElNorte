// Publico: las variables VITE_* van dentro del bundle, nunca secretos
export const API_URL = import.meta.env.VITE_API_URL

// Spring Security (csrf.spa) deja el token en la cookie XSRF-TOKEN y lo espera en la cabecera X-XSRF-TOKEN
const csrf = () => decodeURIComponent(document.cookie.match(/XSRF-TOKEN=([^;]+)/)?.[1] ?? '')

export async function api(path, { method = 'GET', body, form } = {}) {
  const res = await fetch(`${API_URL}${path}`, {
    method,
    headers: {
      ...(body && { 'Content-Type': 'application/json' }),
      ...(method !== 'GET' && { 'X-XSRF-TOKEN': csrf() }),
    },
    body: form ? new URLSearchParams(form) : body && JSON.stringify(body),
  })
  if (!res.ok) {
    const error = new Error(res.statusText)
    error.status = res.status
    error.data = await res.json().catch(() => null)
    throw error
  }
  return res.status === 204 ? null : res.json().catch(() => null)
}

// Mensaje legible de un error de api(): ProblemDetail.detail o el estado HTTP
export const errorMessage = (error) => error.data?.detail ?? `Error ${error.status ?? ''}`.trim()
