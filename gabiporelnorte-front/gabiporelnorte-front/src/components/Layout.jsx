import { NavLink, Outlet } from 'react-router'
import { useAuth } from '../auth/AuthContext'

const link = ({ isActive }) => (isActive ? 'font-semibold underline' : 'hover:underline')

export default function Layout() {
  const { user, isAdmin, logout } = useAuth()

  return (
    <>
      <nav className="flex flex-wrap items-center justify-center gap-4 border-b border-gray-200 p-4 text-sm sm:justify-start">
        <NavLink to="/" className={link} end>Inicio</NavLink>
        <NavLink to="/experiencias" className={link}>Experiencias</NavLink>
        <NavLink to="/personalizar" className={link}>Personalizar</NavLink>
        {user && <NavLink to="/reservas" className={link}>Mis reservas</NavLink>}
        {isAdmin && <NavLink to="/admin/reservas" className={link}>Todas las reservas</NavLink>}
        {isAdmin && <NavLink to="/admin/experiencias/nueva" className={link}>Nueva experiencia</NavLink>}
        <span className="flex gap-4 sm:ml-auto">
          {user ? (
            <>
              <NavLink to="/perfil" className={link}>{user.username}</NavLink>
              <button onClick={logout} className="hover:underline">Salir</button>
            </>
          ) : (
            <>
              <NavLink to="/login" className={link}>Iniciar sesión</NavLink>
              <NavLink to="/registro" className={link}>Registrarse</NavLink>
            </>
          )}
        </span>
      </nav>
      <main className="flex-1">
        <Outlet />
      </main>
    </>
  )
}
