// Funções para falar com o backend e guardar o login no navegador

export function pegarToken() {
  return localStorage.getItem('token')
}

export function pegarNome() {
  return localStorage.getItem('nome')
}

export function salvarLogin(token, nome) {
  localStorage.setItem('token', token)
  localStorage.setItem('nome', nome)
}

export function sair() {
  localStorage.removeItem('token')
  localStorage.removeItem('nome')
}

// Faz a requisição já com o token e devolve o JSON da resposta.
// Se der erro, lança um Error com a mensagem que veio do backend.
export async function api(caminho, metodo = 'GET', corpo = null) {
  const cabecalhos = {}
  const token = pegarToken()
  if (token) {
    cabecalhos.Authorization = `Bearer ${token}`
  }
  if (corpo) {
    cabecalhos['Content-Type'] = 'application/json'
  }

  const resposta = await fetch('/api' + caminho, {
    method: metodo,
    headers: cabecalhos,
    body: corpo ? JSON.stringify(corpo) : undefined,
  })

  // Token vencido ou inválido: volta para o login
  if (resposta.status === 401 && !caminho.startsWith('/auth')) {
    sair()
    window.location.href = '/login'
    return null
  }

  if (resposta.status === 204) {
    return null
  }

  const dados = await resposta.json().catch(() => null)
  if (!resposta.ok) {
    throw new Error(dados?.erro || 'Não foi possível falar com o servidor')
  }
  return dados
}
