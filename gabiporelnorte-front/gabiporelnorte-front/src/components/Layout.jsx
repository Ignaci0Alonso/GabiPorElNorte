import { Link, NavLink, Outlet } from 'react-router'
import { useAuth } from '../auth/AuthContext'

const link = ({ isActive }) => (isActive ? 'font-semibold underline' : 'hover:underline')

export default function Layout() {
  const { user, isAdmin, logout } = useAuth()

  return (
    <>
      <nav className="sticky top-0 z-10 flex flex-wrap items-center justify-center gap-4 border-b border-gray-200 bg-(--bg) p-4 text-sm sm:justify-start">
        <Link to="/#inicio" className="hover:underline">Inicio</Link>
        <Link to="/#experiencias" className="hover:underline">Experiencias</Link>
        <Link to="/#personalizar" className="hover:underline">Personalizar</Link>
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
              <Link to="/#login" className="hover:underline">Iniciar sesión</Link>
              <Link to="/#registro" className="hover:underline">Registrarse</Link>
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
