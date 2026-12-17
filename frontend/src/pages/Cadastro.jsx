import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { api, salvarLogin } from '../api.js'

export default function Cadastro() {
  const navigate = useNavigate()
  const [nome, setNome] = useState('')
  const [email, setEmail] = useState('')
  const [senha, setSenha] = useState('')
  const [erro, setErro] = useState('')

  async function cadastrar(evento) {
    evento.preventDefault()
    setErro('')
    try {
      await api('/auth/registrar', 'POST', { nome, email, senha })
      // Depois de criar a conta, já entra direto
      const resposta = await api('/auth/login', 'POST', { email, senha })
      salvarLogin(resposta.token, resposta.nome)
      navigate('/categorias')
    } catch (e) {
      setErro(e.message)
    }
  }

  return (
    <div className="caixa-entrada">
      <h1>Criar conta</h1>
      <form onSubmit={cadastrar}>
        <label htmlFor="nome">Nome</label>
        <input id="nome" value={nome} onChange={(e) => setNome(e.target.value)} required />

        <label htmlFor="email">E-mail</label>
        <input id="email" type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />

        <label htmlFor="senha">Senha (mínimo 6 caracteres)</label>
        <input id="senha" type="password" value={senha} onChange={(e) => setSenha(e.target.value)}
          minLength={6} required />

        {erro && <p className="erro">{erro}</p>}
        <button type="submit">Criar conta</button>
      </form>
      <p>Já tem conta? <Link to="/login">Entrar</Link></p>
    </div>
  )
}
