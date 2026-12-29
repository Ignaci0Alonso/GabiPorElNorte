import { useEffect } from 'react'
import { Link, useLocation } from 'react-router'
import fondo from '../assets/FondoPrimeraPagina.webp'
import { useAuth } from '../auth/AuthContext'
import Seccion from '../components/Seccion'
import Experiencias from './Experiencias'
import Login from './Login'
import Personalizar from './Personalizar'
import Registro from './Registro'

export default function Home() {
  const { user } = useAuth()
  const { hash } = useLocation()

  // BrowserRouter no hace scroll a las anclas: se hace al cambiar el hash o al cargar el usuario
  useEffect(() => {
    if (hash) document.getElementById(hash.slice(1))?.scrollIntoView({ behavior: 'smooth' })
  }, [hash, user])

  return (
    <>
      <Seccion id="inicio" fondo={fondo}>
        <div className="flex flex-col items-center gap-6 p-8">
          <h1>Gabi por el Norte</h1>
          <p>Experiencias de turismo por el norte.</p>
          <div className="flex flex-wrap justify-center gap-4">
            <Link to="/#experiencias" className="rounded bg-black px-4 py-2 text-white">Ver experiencias</Link>
            <Link to="/#personalizar" className="rounded border border-black px-4 py-2">Personalizar experiencia</Link>
          </div>
        </div>
      </Seccion>
      <Seccion id="experiencias" fondo={fondo}>
        <h2>Experiencias</h2>
        <Experiencias />
      </Seccion>
      <Seccion id="personalizar" fondo={fondo}>
        <Personalizar />
      </Seccion>
      {user === null && (
        <>
          <Seccion id="login" fondo={fondo}>
            <Login />
          </Seccion>
          <Seccion id="registro" fondo={fondo}>
            <Registro />
          </Seccion>
        </>
      )}
    </>
  )
}
