const formatoReal = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' })

export function dinheiro(valor) {
  return formatoReal.format(valor)
}

// "2026-12-10" vira "10/12/2026"
export function dataBr(data) {
  const [ano, mes, dia] = data.split('-')
  return `${dia}/${mes}/${ano}`
}

// Data de hoje no formato do input type="date" (AAAA-MM-DD), no fuso do usuário
export function hoje() {
  const agora = new Date()
  const mes = String(agora.getMonth() + 1).padStart(2, '0')
  const dia = String(agora.getDate()).padStart(2, '0')
  return `${agora.getFullYear()}-${mes}-${dia}`
}

// Mês atual no formato do input type="month" (AAAA-MM)
export function mesAtual() {
  return hoje().slice(0, 7)
}
