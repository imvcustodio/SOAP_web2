package br.furb.biblioteca.controller;

import br.furb.biblioteca.exception.RegistroNaoEncontradoException;
import br.furb.biblioteca.exception.RegraNegocioException;
import br.furb.biblioteca.model.Autor;
import br.furb.biblioteca.model.Livro;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Classe controle de Livro: CRUD usando um Map para simular uma tabela do banco,
 * além das operações do relacionamento N:N com Autor.
 */
public class LivroController {

    private static final LivroController INSTANCIA = new LivroController();

    /** "Tabela" de livros: chave = id, valor = livro. */
    private final Map<Integer, Livro> livros = new LinkedHashMap<>();
    private int proximoId = 1;

    private LivroController() {
    }

    public static LivroController getInstancia() {
        return INSTANCIA;
    }

    // ---------- CREATE ----------
    public Livro inserir(Livro livro) {
        validarIsbnUnico(livro.getIsbn(), 0);
        livro.setId(proximoId++);
        livros.put(livro.getId(), livro);
        return livro;
    }

    // ---------- READ ----------
    public Livro buscarPorId(int id) {
        Livro livro = livros.get(id);
        if (livro == null) {
            throw new RegistroNaoEncontradoException("Livro", id);
        }
        return livro;
    }

    public List<Livro> listar() {
        return new ArrayList<>(livros.values());
    }

    /** Lista os livros de um determinado autor (lado inverso do N:N). */
    public List<Livro> listarPorAutor(int idAutor) {
        AutorController.getInstancia().buscarPorId(idAutor);
        List<Livro> resultado = new ArrayList<>();
        for (Livro livro : livros.values()) {
            for (Autor autor : livro.getAutores()) {
                if (autor.getId() == idAutor) {
                    resultado.add(livro);
                    break;
                }
            }
        }
        return resultado;
    }

    // ---------- UPDATE ----------
    public Livro atualizar(int id, Livro dados) {
        Livro livro = buscarPorId(id);
        validarIsbnUnico(dados.getIsbn(), id);
        livro.setTitulo(dados.getTitulo());
        livro.setIsbn(dados.getIsbn());
        livro.setAnoPublicacao(dados.getAnoPublicacao());
        livro.setQuantidadeExemplares(dados.getQuantidadeExemplares());
        return livro;
    }

    // ---------- DELETE ----------
    public void excluir(int id) {
        buscarPorId(id);
        livros.remove(id);
    }

    // ---------- RELACIONAMENTO N:N ----------
    public Livro adicionarAutor(int idLivro, int idAutor) {
        Livro livro = buscarPorId(idLivro);
        Autor autor = AutorController.getInstancia().buscarPorId(idAutor);
        for (Autor a : livro.getAutores()) {
            if (a.getId() == idAutor) {
                throw new RegraNegocioException("O autor " + idAutor + " já está vinculado ao livro " + idLivro + ".");
            }
        }
        livro.getAutores().add(autor);
        return livro;
    }

    public Livro removerAutor(int idLivro, int idAutor) {
        Livro livro = buscarPorId(idLivro);
        boolean removeu = livro.getAutores().removeIf(a -> a.getId() == idAutor);
        if (!removeu) {
            throw new RegraNegocioException("O autor " + idAutor + " não está vinculado ao livro " + idLivro + ".");
        }
        return livro;
    }

    /** Usado ao excluir um autor, para não deixar referências órfãs. */
    void removerAutorDeTodosOsLivros(int idAutor) {
        for (Livro livro : livros.values()) {
            livro.getAutores().removeIf(a -> a.getId() == idAutor);
        }
    }

    private void validarIsbnUnico(String isbn, int idIgnorado) {
        for (Livro l : livros.values()) {
            if (l.getIsbn().equals(isbn) && l.getId() != idIgnorado) {
                throw new RegraNegocioException("Já existe um livro cadastrado com o ISBN " + isbn + ".");
            }
        }
    }
}
