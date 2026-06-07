package com.diskgole.exception;

/** Exceção lançada quando um registro não é encontrado */
public class DadosNaoEncontradosException extends RuntimeException {
    public DadosNaoEncontradosException(String mensagem) {
        super(mensagem);
    }
}
