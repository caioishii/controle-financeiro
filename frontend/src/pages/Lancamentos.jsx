import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api.js'
import { dataBr, dinheiro, hoje, mesAtual } from '../formatar.js'

const formularioVazio = { valor: '', tipo: 'DESPESA', data: hoje(), descricao: '', categoriaId: '' }

export default function Lancamentos() {
  const [mes, setMes] = useState(mesAtual())
  const [lancamentos, setLancamentos] = useState([])
  const [categorias, setCategorias] = useState([])
  const [formulario, setFormulario] = useState(formularioVazio)
  const [editandoId, setEditandoId] = useState(null)
  const [erro, setErro] = useState('')

  async function carregarLancamentos() {
    if (!mes) return
    try {
      setLancamentos(await api(`/lancamentos?mes=${mes}`))
    } catch (e) {
      setErro(e.message)
    }
  }

  useEffect(() => {
    api('/categorias').then(setCategorias).catch((e) => setErro(e.message))
  }, [])

  useEffect(() => {
    carregarLancamentos()
  }, [mes])

  function mudarCampo(evento) {
    setFormulario({ ...formulario, [evento.target.name]: evento.target.value })
  }

  async function salvar(evento) {
    evento.preventDefault()
    setErro('')
    const dados = {
      ...formulario,
      valor: Number(formulario.valor),
      categoriaId: Number(formulario.categoriaId),
    }
    try {
      if (editandoId) {
        await api(`/lancamentos/${editandoId}`, 'PUT', dados)
      } else {
        await api('/lancamentos', 'POST', dados)
      }
      cancelarEdicao()
      carregarLancamentos()
    } catch (e) {
      setErro(e.message)
    }
  }

  function editar(lancamento) {
    setEditandoId(lancamento.id)
    setFormulario({
      valor: lancamento.valor,
      tipo: lancamento.tipo,
      data: lancamento.data,
      descricao: lancamento.descricao || '',
      categoriaId: lancamento.categoriaId,
    })
  }

  function cancelarEdicao() {
    setEditandoId(null)
    setFormulario(formularioVazio)
  }

  async function excluir(lancamento) {
    if (!window.confirm('Excluir este lançamento?')) return
    try {
      await api(`/lancamentos/${lancamento.id}`, 'DELETE')
      carregarLancamentos()
    } catch (e) {
      setErro(e.message)
    }
  }

  if (categorias.length === 0) {
    return (
      <section>
        <h1>Lançamentos</h1>
        <p className="vazio">
          Antes de lançar receitas e despesas, <Link to="/categorias">crie uma categoria</Link>.
        </p>
      </section>
    )
  }

  return (
    <section>
      <h1>Lançamentos</h1>

      <form className="cartao formulario" onSubmit={salvar}>
        <h2>{editandoId ? 'Editar lançamento' : 'Novo lançamento'}</h2>
        <div className="campos">
          <div>
            <label htmlFor="valor">Valor (R$)</label>
            <input id="valor" name="valor" type="number" step="0.01" min="0.01"
              value={formulario.valor} onChange={mudarCampo} required />
          </div>
          <div>
            <label htmlFor="tipo">Tipo</label>
            <select id="tipo" name="tipo" value={formulario.tipo} onChange={mudarCampo}>
              <option value="DESPESA">Despesa</option>
              <option value="RECEITA">Receita</option>
            </select>
          </div>
          <div>
            <label htmlFor="data">Data</label>
            <input id="data" name="data" type="date" value={formulario.data} onChange={mudarCampo} required />
          </div>
          <div>
            <label htmlFor="categoriaId">Categoria</label>
            <select id="categoriaId" name="categoriaId" value={formulario.categoriaId}
              onChange={mudarCampo} required>
              <option value="">Escolha</option>
              {categorias.map((categoria) => (
                <option key={categoria.id} value={categoria.id}>{categoria.nome}</option>
              ))}
            </select>
          </div>
          <div className="largo">
            <label htmlFor="descricao">Descrição</label>
            <input id="descricao" name="descricao" value={formulario.descricao} onChange={mudarCampo}
              maxLength={200} />
          </div>
        </div>
        {erro && <p className="erro">{erro}</p>}
        <div className="botoes">
          <button type="submit">{editandoId ? 'Salvar alterações' : 'Adicionar'}</button>
          {editandoId && <button type="button" className="secundario" onClick={cancelarEdicao}>Cancelar</button>}
        </div>
      </form>

      <div className="linha">
        <label htmlFor="mes">Mês</label>
        <input id="mes" type="month" value={mes} onChange={(e) => setMes(e.target.value)} />
      </div>

      {lancamentos.length === 0 ? (
        <p className="vazio">Nenhum lançamento neste mês.</p>
      ) : (
        <table>
          <thead>
            <tr>
              <th>Data</th>
              <th>Descrição</th>
              <th>Categoria</th>
              <th className="numero">Valor</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {lancamentos.map((lancamento) => (
              <tr key={lancamento.id}>
                <td>{dataBr(lancamento.data)}</td>
                <td>{lancamento.descricao || '-'}</td>
                <td>{lancamento.categoriaNome}</td>
                <td className={'numero ' + (lancamento.tipo === 'RECEITA' ? 'receita' : 'despesa')}>
                  {lancamento.tipo === 'RECEITA' ? '+ ' : '- '}{dinheiro(lancamento.valor)}
                </td>
                <td className="acoes">
                  <button className="link" onClick={() => editar(lancamento)}>Editar</button>
                  <button className="link perigo" onClick={() => excluir(lancamento)}>Excluir</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </section>
  )
}
