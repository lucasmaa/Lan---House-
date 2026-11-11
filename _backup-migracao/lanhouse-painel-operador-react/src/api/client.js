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
    throw erro
  }

  try {
    return await response.json()
  } catch {
    return null
  }
}
