import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { api, salvarLogin } from '../api.js'

export default function Login() {
  const navigate = useNavigate()
  const [email, setEmail] = useState('')
  const [senha, setSenha] = useState('')
  const [erro, setErro] = useState('')

  async function entrar(evento) {
    evento.preventDefault()
    setErro('')
    try {
      const resposta = await api('/auth/login', 'POST', { email, senha })
      salvarLogin(resposta.token, resposta.nome)
      navigate('/lancamentos')
    } catch (e) {
      setErro(e.message)
    }
  }

  return (
    <div className="caixa-entrada">
      <h1>Entrar</h1>
      <form onSubmit={entrar}>
        <label htmlFor="email">E-mail</label>
        <input id="email" type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />

        <label htmlFor="senha">Senha</label>
        <input id="senha" type="password" value={senha} onChange={(e) => setSenha(e.target.value)} required />

        {erro && <p className="erro">{erro}</p>}
        <button type="submit">Entrar</button>
      </form>
      <p>Não tem conta? <Link to="/cadastro">Cadastre-se</Link></p>
    </div>
  )
}
