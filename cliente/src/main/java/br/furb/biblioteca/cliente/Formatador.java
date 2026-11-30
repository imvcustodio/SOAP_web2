package br.furb.biblioteca.cliente;

import br.furb.biblioteca.cliente.ws.Autor;
import br.furb.biblioteca.cliente.ws.Livro;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Converte os objetos gerados pelo wsimport em texto para o console.
 * (As classes geradas não têm toString.)
 */
public final class Formatador {

    private Formatador() {
    }

    public static String texto(Autor a) {
        return "Autor{id=" + a.getId() + ", nome='" + a.getNome() + "', nacionalidade='"
                + a.getNacionalidade() + "', anoNascimento=" + a.getAnoNascimento() + "}";
    }

    public static String texto(Livro l) {
        String nomes = l.getAutores().stream().map(Autor::getNome).collect(Collectors.joining(", "));
        return "Livro{id=" + l.getId() + ", titulo='" + l.getTitulo() + "', anoPublicacao="
                + l.getAnoPublicacao() + ", exemplares=" + l.getQuantidadeExemplares()
                + ", autores=[" + nomes + "]}";
    }

    public static boolean vazio(List<?> lista) {
        return lista == null || lista.isEmpty();
    }
}
