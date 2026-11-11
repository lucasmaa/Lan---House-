package com.lanhouse.exception;

/**
 * Lançada quando uma operação viola uma regra de negócio de estado,
 * ex: abrir sessão em PC que não está LIVRE (RN02, RN05).
 */
public class EstadoInvalidoException extends RuntimeException {

    public EstadoInvalidoException(String mensagem) {
        super(mensagem);
    }
}
