// O app do usuário fala com a API por 127.0.0.1 (e não por localhost) de propósito:
// o navegador guarda cookie por host, não por porta. O painel do operador usa
// localhost:8080; se os dois usassem o mesmo host, dividiriam um único cookie de
// sessão e o login de um derrubaria o do outro. A página também precisa estar em
// 127.0.0.1 (ver index.html/vite.config.js), senão o cookie vira "de outro site".
const BASE_URL = 'http://127.0.0.1:8080'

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
