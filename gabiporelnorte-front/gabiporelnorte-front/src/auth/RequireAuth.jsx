import { Navigate, Outlet } from 'react-router'
import { useAuth } from './AuthContext'

// Solo UX: la seguridad real esta en el back (SecurityConfig)
export default function RequireAuth({ admin = false }) {
  const { user, isAdmin } = useAuth()
  if (user === undefined) return null
  if (!user) return <Navigate to="/#login" replace />
  if (admin && !isAdmin) return <Navigate to="/" replace />
  return <Outlet />
}
