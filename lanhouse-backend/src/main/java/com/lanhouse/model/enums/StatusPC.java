package com.lanhouse.model.enums;

/**
 * Status possíveis de um PC no sistema.
 *
 * LIVRE     - PC conectado, sem sessão ativa, pronto para uso.
 * EM_USO    - PC com sessão ativa em andamento.
 * BLOQUEADO - PC conectado, mas com sessão encerrada aguardando novo uso.
 * OFFLINE   - Agente desconectado, PC inacessível.
 */
public enum StatusPC {
    LIVRE,
    EM_USO,
    BLOQUEADO,
    OFFLINE
}
