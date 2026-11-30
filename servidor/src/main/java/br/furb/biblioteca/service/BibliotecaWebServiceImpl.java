package br.furb.biblioteca.service;

import br.furb.biblioteca.controller.AutorService;
import br.furb.biblioteca.controller.LivroService;
import br.furb.biblioteca.model.Autor;
import br.furb.biblioteca.model.Livro;
import jakarta.jws.WebService;

import java.util.List;

/**
 * Implementação (SIB - Service Implementation Bean) do Web Service da Biblioteca.
 * Apenas repassa as chamadas SOAP para as classes controle de Autor e Livro.
 * Exceções lançadas aqui (validação, não encontrado...) viram um SOAP Fault.
 */
@WebService(endpointInterface = "br.furb.biblioteca.service.BibliotecaWebService",
        serviceName = "BibliotecaService",
        portName = "BibliotecaPort",
        targetNamespace = BibliotecaNamespace.NS)
public class BibliotecaWebServiceImpl implements BibliotecaWebService {

    private final AutorService autores = AutorService.getInstancia();
    private final LivroService livros = LivroService.getInstancia();

    // ---------------------------------------------------------------- AUTOR

    @Override
    public Autor cadastrarAutor(String nome, String nacionalidade, int anoNascimento) {
        Autor autor = new Autor(nome, nacionalidade, anoNascimento); // sets validam os campos
        return autores.inserir(autor);
    }

    @Override
    public Autor buscarAutor(int id) {
        return autores.buscarPorId(id);
    }

    @Override
    public List<Autor> listarAutores() {
        return autores.listar();
    }

    @Override
    public Autor atualizarAutor(int id, String nome, String nacionalidade, int anoNascimento) {
        Autor dados = new Autor(nome, nacionalidade, anoNascimento);
        return autores.atualizar(id, dados);
    }

    @Override
    public String excluirAutor(int id) {
        autores.excluir(id);
        return "Autor " + id + " excluído com sucesso.";
    }

    @Override
    public List<Livro> listarLivrosDoAutor(int idAutor) {
        return livros.listarPorAutor(idAutor);
    }

    // ---------------------------------------------------------------- LIVRO

    @Override
    public Livro cadastrarLivro(String titulo, int anoPublicacao, int quantidadeExemplares) {
        Livro livro = new Livro(titulo, anoPublicacao, quantidadeExemplares);
        return livros.inserir(livro);
    }

    @Override
    public Livro buscarLivro(int id) {
        return livros.buscarPorId(id);
    }

    @Override
    public List<Livro> listarLivros() {
        return livros.listar();
    }

    @Override
    public Livro atualizarLivro(int id, String titulo, int anoPublicacao, int quantidadeExemplares) {
        Livro dados = new Livro(titulo, anoPublicacao, quantidadeExemplares);
        return livros.atualizar(id, dados);
    }

    @Override
    public String excluirLivro(int id) {
        livros.excluir(id);
        return "Livro " + id + " excluído com sucesso.";
    }

    // ------------------------------------------------- RELACIONAMENTO N:N

    @Override
    public Livro adicionarAutorAoLivro(int idLivro, int idAutor) {
        return livros.adicionarAutor(idLivro, idAutor);
    }

    @Override
    public Livro removerAutorDoLivro(int idLivro, int idAutor) {
        return livros.removerAutor(idLivro, idAutor);
    }
}
