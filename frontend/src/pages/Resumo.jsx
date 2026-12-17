import { useEffect, useState } from 'react'
import { api } from '../api.js'
import { dinheiro, mesAtual } from '../formatar.js'

export default function Resumo() {
  const [mes, setMes] = useState(mesAtual())
  const [resumo, setResumo] = useState(null)
  const [erro, setErro] = useState('')

  useEffect(() => {
    if (!mes) return
    api(`/resumo?mes=${mes}`).then(setResumo).catch((e) => setErro(e.message))
  }, [mes])

  return (
    <section>
      <h1>Resumo do mês</h1>
      <div className="linha">
        <label htmlFor="mes">Mês</label>
        <input id="mes" type="month" value={mes} onChange={(e) => setMes(e.target.value)} />
      </div>
      {erro && <p className="erro">{erro}</p>}

      {resumo && (
        <>
          <div className="totais">
            <div className="cartao">
              <span>Receitas</span>
              <strong className="receita" data-testid="receitas">{dinheiro(resumo.receitas)}</strong>
            </div>
            <div className="cartao">
              <span>Despesas</span>
              <strong className="despesa" data-testid="despesas">{dinheiro(resumo.despesas)}</strong>
            </div>
            <div className="cartao">
              <span>Saldo</span>
              <strong className={resumo.saldo < 0 ? 'despesa' : 'receita'} data-testid="saldo">
                {dinheiro(resumo.saldo)}
              </strong>
            </div>
          </div>

          <h2>Despesas por categoria</h2>
          {resumo.despesasPorCategoria.length === 0 ? (
            <p className="vazio">Nenhuma despesa neste mês.</p>
          ) : (
            <ul className="barras">
              {resumo.despesasPorCategoria.map((item) => (
                <li key={item.categoria}>
                  <span className="barra-nome">{item.categoria}</span>
                  <span className="barra-fundo">
                    {/* Largura da barra = parte da categoria no total de despesas */}
                    <span className="barra" style={{ width: `${(item.total / resumo.despesas) * 100}%` }} />
                  </span>
                  <span className="numero">{dinheiro(item.total)}</span>
                </li>
              ))}
            </ul>
          )}
        </>
      )}
    </section>
  )
}
