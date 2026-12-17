import { useEffect, useState } from 'react'
import { api } from '../api.js'

export default function Categorias() {
  const [categorias, setCategorias] = useState([])
  const [nome, setNome] = useState('')
  const [erro, setErro] = useState('')

  async function carregar() {
    try {
      setCategorias(await api('/categorias'))
    } catch (e) {
      setErro(e.message)
    }
  }

  useEffect(() => {
    carregar()
  }, [])

  async function adicionar(evento) {
    evento.preventDefault()
    setErro('')
    try {
      await api('/categorias', 'POST', { nome })
      setNome('')
      carregar()
    } catch (e) {
      setErro(e.message)
    }
  }

  async function renomear(categoria) {
    const novoNome = window.prompt('Novo nome da categoria:', categoria.nome)
    if (!novoNome) return
    setErro('')
    try {
      await api(`/categorias/${categoria.id}`, 'PUT', { nome: novoNome })
      carregar()
    } catch (e) {
      setErro(e.message)
    }
  }

  async function remover(categoria) {
    if (!window.confirm(`Remover a categoria "${categoria.nome}"?`)) return
    setErro('')
    try {
      await api(`/categorias/${categoria.id}`, 'DELETE')
      carregar()
    } catch (e) {
      setErro(e.message)
    }
  }

  return (
    <section>
      <h1>Categorias</h1>
      <form className="linha" onSubmit={adicionar}>
        <label htmlFor="nome-categoria">Nova categoria</label>
        <input id="nome-categoria" value={nome} onChange={(e) => setNome(e.target.value)}
          placeholder="Ex.: Mercado" required />
        <button type="submit">Adicionar</button>
      </form>
      {erro && <p className="erro">{erro}</p>}

      {categorias.length === 0 ? (
        <p className="vazio">Nenhuma categoria ainda. Crie algumas, como Mercado, Salário e Transporte.</p>
      ) : (
        <ul className="lista-simples">
          {categorias.map((categoria) => (
            <li key={categoria.id}>
              <span>{categoria.nome}</span>
              <span>
                <button className="link" onClick={() => renomear(categoria)}>Renomear</button>
                <button className="link perigo" onClick={() => remover(categoria)}>Remover</button>
              </span>
            </li>
          ))}
        </ul>
      )}
    </section>
  )
}
