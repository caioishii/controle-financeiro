import { expect, test } from '@playwright/test'

const senha = '123456'

// Cria um usuário novo pela API (e-mail diferente a cada teste) e uma categoria para ele
async function criarUsuario(request) {
  const email = `e2e-${Date.now()}-${Math.floor(Math.random() * 1000)}@teste.com`
  await request.post('/api/auth/registrar', { data: { nome: 'Usuário E2E', email, senha } })
  const login = await request.post('/api/auth/login', { data: { email, senha } })
  const { token } = await login.json()
  const headers = { Authorization: `Bearer ${token}` }
  const resposta = await request.post('/api/categorias', { data: { nome: 'Mercado' }, headers })
  const categoria = await resposta.json()
  return { email, headers, categoriaId: categoria.id }
}

async function entrar(page, email) {
  await page.goto('/login')
  await page.getByLabel('E-mail').fill(email)
  await page.getByLabel('Senha').fill(senha)
  await page.getByRole('button', { name: 'Entrar' }).click()
  await expect(page.getByRole('heading', { name: 'Lançamentos' })).toBeVisible()
}

test('login e criação de um lançamento que aparece na lista', async ({ page, request }) => {
  const { email } = await criarUsuario(request)
  await entrar(page, email)

  await page.getByLabel('Valor (R$)').fill('87.90')
  await page.getByLabel('Categoria').selectOption({ label: 'Mercado' })
  await page.getByLabel('Descrição').fill('Feira da semana')
  await page.getByRole('button', { name: 'Adicionar' }).click()

  const linha = page.getByRole('row', { name: /Feira da semana/ })
  await expect(linha).toBeVisible()
  await expect(linha).toContainText('87,90')
  await expect(linha).toContainText('Mercado')
})

test('resumo mostra o saldo correto', async ({ page, request }) => {
  const { email, headers, categoriaId } = await criarUsuario(request)
  // Data de hoje no fuso local, para cair no mês que a tela de resumo abre
  const agora = new Date()
  const data = `${agora.getFullYear()}-${String(agora.getMonth() + 1).padStart(2, '0')}-`
    + String(agora.getDate()).padStart(2, '0')
  await request.post('/api/lancamentos', {
    data: { valor: 1000, tipo: 'RECEITA', data, categoriaId },
    headers,
  })
  await request.post('/api/lancamentos', {
    data: { valor: 250.5, tipo: 'DESPESA', data, categoriaId },
    headers,
  })

  await entrar(page, email)
  await page.getByRole('link', { name: 'Resumo' }).click()

  await expect(page.getByTestId('receitas')).toContainText('1.000,00')
  await expect(page.getByTestId('despesas')).toContainText('250,50')
  await expect(page.getByTestId('saldo')).toContainText('749,50')
})
