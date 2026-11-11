import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import LoginPage from './pages/LoginPage'
import PainelLayout from './components/PainelLayout'
import UsuariosPage from './pages/UsuariosPage'
import CaixaPage from './pages/CaixaPage'

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<LoginPage />} />
        <Route
          path="/painel"
          element={<Navigate to="/painel/usuarios" replace />}
        />
        <Route
          path="/painel/usuarios"
          element={
            <PainelLayout>
              <UsuariosPage />
            </PainelLayout>
          }
        />
        <Route
          path="/painel/caixa"
          element={
            <PainelLayout>
              <CaixaPage />
            </PainelLayout>
          }
        />
      </Routes>
    </BrowserRouter>
  )
}
