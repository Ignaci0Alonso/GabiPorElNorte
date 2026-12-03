import { createContext, useContext, useEffect, useState } from 'react'
import { api } from '../api/client'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  // undefined = cargando, null = anonimo
  const [user, setUser] = useState(undefined)

  const refresh = () => api('/usuarios/me').then(setUser).catch(() => setUser(null))

  useEffect(() => {
    api('/auth/csrf').finally(refresh)
  }, [])

  const login = (login, password) =>
    api('/auth/login', { method: 'POST', form: { login, password } }).then(refresh)

  const logout = () => api('/auth/logout', { method: 'POST' }).then(() => setUser(null))

  return <AuthContext value={{ user, isAdmin: user?.rol === 'ADMIN', login, logout, refresh }}>{children}</AuthContext>
}

// eslint-disable-next-line react-refresh/only-export-components
export const useAuth = () => useContext(AuthContext)
