import { Navigate, NavLink, Route, Routes, useNavigate } from 'react-router-dom'
import { pegarNome, pegarToken, sair } from './api.js'
import Cadastro from './pages/Cadastro.jsx'
import Categorias from './pages/Categorias.jsx'
import Lancamentos from './pages/Lancamentos.jsx'
import Login from './pages/Login.jsx'
import Resumo from './pages/Resumo.jsx'

// Só mostra a página se o usuário estiver logado
function AreaLogada({ children }) {
  const navigate = useNavigate()

  if (!pegarToken()) {
    return <Navigate to="/login" replace />
  }

  function clicarSair() {
    sair()
    navigate('/login')
  }

  return (
    <>
      <header className="topo">
        <span className="marca">Controle financeiro</span>
        <nav>
          <NavLink to="/lancamentos">Lançamentos</NavLink>
          <NavLink to="/resumo">Resumo</NavLink>
          <NavLink to="/categorias">Categorias</NavLink>
        </nav>
        <span className="usuario">
          {pegarNome()} <button className="link" onClick={clicarSair}>Sair</button>
        </span>
      </header>
      <main className="conteudo">{children}</main>
    </>
  )
}

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/cadastro" element={<Cadastro />} />
      <Route path="/lancamentos" element={<AreaLogada><Lancamentos /></AreaLogada>} />
      <Route path="/resumo" element={<AreaLogada><Resumo /></AreaLogada>} />
      <Route path="/categorias" element={<AreaLogada><Categorias /></AreaLogada>} />
      <Route path="*" element={<Navigate to="/lancamentos" replace />} />
    </Routes>
  )
}
