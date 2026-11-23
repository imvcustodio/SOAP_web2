package br.furb.biblioteca.model;

import br.furb.biblioteca.exception.CampoObrigatorioException;
import br.furb.biblioteca.exception.ValorInvalidoException;

import java.time.Year;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe modelo Livro.
 * Relacionamento N:N com {@link Autor}: o livro guarda a lista de seus autores
 * e o mesmo autor pode estar na lista de vários livros.
 *
 * Todas as validações ficam nos métodos set.
 */
public class Livro {

    private int id;
    private String titulo;
    private String isbn;
    private int anoPublicacao;
    private int quantidadeExemplares;
    private List<Autor> autores = new ArrayList<>();

    /** Construtor vazio exigido pelo JAXB (conversão objeto <-> XML). */
    public Livro() {
    }

    public Livro(String titulo, String isbn, int anoPublicacao, int quantidadeExemplares) {
        setTitulo(titulo);
        setIsbn(isbn);
        setAnoPublicacao(anoPublicacao);
        setQuantidadeExemplares(quantidadeExemplares);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id <= 0) {
            throw new ValorInvalidoException("id", "deve ser maior que zero.");
        }
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new CampoObrigatorioException("titulo");
        }
        titulo = titulo.trim();
        if (titulo.length() > 150) {
            throw new ValorInvalidoException("titulo", "deve ter no máximo 150 caracteres.");
        }
        this.titulo = titulo;
    }

    public String getIsbn() {
        return isbn;
    }

    /**
     * Aceita ISBN-10 ou ISBN-13, com ou sem hífens/espaços.
     * Armazena somente os dígitos (o último dígito do ISBN-10 pode ser X).
     */
    public void setIsbn(String isbn) {
        if (isbn == null || isbn.isBlank()) {
            throw new CampoObrigatorioException("isbn");
        }
        String limpo = isbn.replaceAll("[-\\s]", "").toUpperCase();
        if (!limpo.matches("\\d{13}") && !limpo.matches("\\d{9}[\\dX]")) {
            throw new ValorInvalidoException("isbn", "deve ter 10 ou 13 dígitos (ex.: 978-85-359-0277-1).");
        }
        this.isbn = limpo;
    }

    public int getAnoPublicacao() {
        return anoPublicacao;
    }

    public void setAnoPublicacao(int anoPublicacao) {
        int anoAtual = Year.now().getValue();
        // 1450: invenção da prensa de Gutenberg
        if (anoPublicacao < 1450 || anoPublicacao > anoAtual) {
            throw new ValorInvalidoException("anoPublicacao", "deve estar entre 1450 e " + anoAtual + ".");
        }
        this.anoPublicacao = anoPublicacao;
    }

    public int getQuantidadeExemplares() {
        return quantidadeExemplares;
    }

    public void setQuantidadeExemplares(int quantidadeExemplares) {
        if (quantidadeExemplares < 0) {
            throw new ValorInvalidoException("quantidadeExemplares", "não pode ser negativa.");
        }
        this.quantidadeExemplares = quantidadeExemplares;
    }

    public List<Autor> getAutores() {
        return autores;
    }

    public void setAutores(List<Autor> autores) {
        if (autores == null) {
            throw new CampoObrigatorioException("autores");
        }
        this.autores = autores;
    }

    @Override
    public String toString() {
        StringBuilder nomes = new StringBuilder();
        for (Autor a : autores) {
            if (nomes.length() > 0) nomes.append(", ");
            nomes.append(a.getNome());
        }
        return "Livro{id=" + id + ", titulo='" + titulo + "', isbn='" + isbn + "', anoPublicacao="
                + anoPublicacao + ", exemplares=" + quantidadeExemplares + ", autores=[" + nomes + "]}";
    }
}
