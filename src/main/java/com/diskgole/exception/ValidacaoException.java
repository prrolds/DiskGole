package com.diskgole.exception;

/** Exceção lançada para validações de negócio */
public class ValidacaoException extends RuntimeException {
    public ValidacaoException(String mensagem) {
        super(mensagem);
    }
}
