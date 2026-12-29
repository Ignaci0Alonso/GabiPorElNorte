import { BrowserRouter, Route, Routes } from 'react-router'
import { AuthProvider } from './auth/AuthContext'
import RequireAuth from './auth/RequireAuth'
import Layout from './components/Layout'
import Confirmar from './pages/Confirmar'
import ExperienciaDetalle from './pages/ExperienciaDetalle'
import ExperienciaForm from './pages/ExperienciaForm'
import Home from './pages/Home'
import Perfil from './pages/Perfil'
import ReservaForm from './pages/ReservaForm'
import ReservasPage from './pages/ReservasPage'

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Routes>
          <Route element={<Layout />}>
            <Route index element={<Home />} />
            <Route path="experiencias/:id" element={<ExperienciaDetalle />} />
            <Route path="confirmar" element={<Confirmar />} />
            <Route element={<RequireAuth />}>
              <Route path="perfil" element={<Perfil />} />
              <Route path="reservas" element={<ReservasPage titulo="Mis reservas" endpoint="/reservas/me" />} />
            </Route>
            <Route element={<RequireAuth admin />}>
              <Route path="admin/experiencias/nueva" element={<ExperienciaForm />} />
              <Route path="admin/experiencias/:id" element={<ExperienciaForm />} />
              <Route path="admin/reservas/nueva" element={<ReservaForm />} />
              <Route path="admin/reservas/:id" element={<ReservaForm />} />
              <Route path="admin/reservas" element={<ReservasPage titulo="Todas las reservas" endpoint="/reservas" />} />
            </Route>
          </Route>
        </Routes>
      </AuthProvider>
    </BrowserRouter>
  )
}
