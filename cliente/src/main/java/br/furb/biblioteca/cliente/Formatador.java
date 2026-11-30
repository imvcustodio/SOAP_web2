package br.furb.biblioteca.cliente;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Converte os objetos gerados pelo wsimport em texto para o console.
 * (As classes geradas não têm toString.)
 *
 * Existem duas versões de Autor/Livro porque cada WSDL gerou seu próprio pacote:
 * ws.autor (serviço de autores) e ws.livro (serviço de livros).
 */
public final class Formatador {

    private Formatador() {
    }

    public static String texto(br.furb.biblioteca.cliente.ws.livro.Autor a) {
        return autor(a.getId(), a.getNome(), a.getNacionalidade(), a.getAnoNascimento());
    }

    public static String texto(br.furb.biblioteca.cliente.ws.autor.Autor a) {
        return autor(a.getId(), a.getNome(), a.getNacionalidade(), a.getAnoNascimento());
    }

    public static String texto(br.furb.biblioteca.cliente.ws.livro.Livro l) {
        String nomes = l.getAutores().stream().map(a -> a.getNome()).collect(Collectors.joining(", "));
        return livro(l.getId(), l.getTitulo(), l.getAnoPublicacao(), l.getQuantidadeExemplares(), nomes);
    }

    public static String texto(br.furb.biblioteca.cliente.ws.autor.Livro l) {
        String nomes = l.getAutores().stream().map(a -> a.getNome()).collect(Collectors.joining(", "));
        return livro(l.getId(), l.getTitulo(), l.getAnoPublicacao(), l.getQuantidadeExemplares(), nomes);
    }

    public static boolean vazio(List<?> lista) {
        return lista == null || lista.isEmpty();
    }

    private static String autor(int id, String nome, String nacionalidade, int ano) {
        return "Autor{id=" + id + ", nome='" + nome + "', nacionalidade='" + nacionalidade
                + "', anoNascimento=" + ano + "}";
    }

    private static String livro(int id, String titulo, int ano, int exemplares, String autores) {
        return "Livro{id=" + id + ", titulo='" + titulo + "', anoPublicacao=" + ano
                + ", exemplares=" + exemplares + ", autores=[" + autores + "]}";
    }
}
