package br.furb.biblioteca.exception;

/**
 * Lançada quando um campo obrigatório é nulo ou está em branco.
 */
public class CampoObrigatorioException extends IllegalArgumentException {

    public CampoObrigatorioException(String campo) {
        super("O campo '" + campo + "' é obrigatório e não pode ficar em branco.");
    }
}
