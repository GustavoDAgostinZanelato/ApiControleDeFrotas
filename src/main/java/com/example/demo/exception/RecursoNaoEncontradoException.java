package com.example.demo.exception;


public class RecursoNaoEncontradoException extends RuntimeException {
    public RecursoNaoEncontradoException(String recurso, Long id) {
        super("Registro de " + recurso + " não encontrado: id " + id);
    }
}
