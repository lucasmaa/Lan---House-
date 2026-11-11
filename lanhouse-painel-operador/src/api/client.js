const BASE_URL = 'http://localhost:8080'

// Wrapper fino sobre fetch. `credentials: 'include'` é obrigatório para que
// o cookie de sessão do Spring Boot seja enviado/recebido nas chamadas —
// sem isso o login não "gruda" entre requisições. Ainda depende do back
// liberar essa origem no CORS (com allowCredentials habilitado).
export async function apiFetch(path, options = {}) {
  const response = await fetch(`${BASE_URL}${path}`, {
    ...options,
    credentials: 'include',
  })

  if (!response.ok) {
    let mensagem = 'Erro na requisição'

    try {
      const corpo = await response.json()
      if (corpo?.mensagem) {
        mensagem = corpo.mensagem
      }
    } catch {
      // corpo vazio ou não-JSON: mantém a mensagem genérica
    }

    const erro = new Error(mensagem)
    erro.status = response.status
    // Sem sessão de operador válida: 401 (não logado) ou 403 (logado, mas sem papel de
    // operador). O 403 acontece quando alguém entra como CLIENTE no app do usuário
    // (porta 5174): os dois apps usam a mesma API em localhost:8080 e o cookie de sessão
    // é por host (não por porta), então o login de cliente substitui o do operador.
    erro.semSessao = response.status === 401 || response.status === 403
    throw erro
  }

  try {
    return await response.json()
  } catch {
    return null
  }
}
