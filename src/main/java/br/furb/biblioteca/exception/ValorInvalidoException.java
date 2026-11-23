package br.furb.biblioteca.exception;

/**
 * Lançada quando um campo recebe uma informação inválida
 * (fora do intervalo permitido, formato incorreto etc.).
 */
public class ValorInvalidoException extends IllegalArgumentException {

    public ValorInvalidoException(String campo, String motivo) {
        super("Valor inválido para o campo '" + campo + "': " + motivo);
    }
}
