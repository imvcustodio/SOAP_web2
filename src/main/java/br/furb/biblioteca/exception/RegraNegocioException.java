package br.furb.biblioteca.exception;

/**
 * Lançada quando uma operação viola uma regra de negócio
 * (ex.: ISBN duplicado, autor já vinculado ao livro).
 */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
