package br.furb.biblioteca.exception;

/**
 * Lançada quando um registro não é encontrado no "banco de dados" (Map).
 */
public class RegistroNaoEncontradoException extends RuntimeException {

    public RegistroNaoEncontradoException(String entidade, int id) {
        super(entidade + " com id " + id + " não foi encontrado(a).");
    }
}
