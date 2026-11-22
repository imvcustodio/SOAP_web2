package br.furb.biblioteca.service;

import br.furb.biblioteca.controller.LivroController;
import br.furb.biblioteca.model.Livro;
import jakarta.jws.WebService;

import java.util.List;

/**
 * Implementação (SIB) do serviço de Livro.
 */
@WebService(endpointInterface = "br.furb.biblioteca.service.LivroWebService",
        serviceName = "LivroService",
        portName = "LivroPort",
        targetNamespace = BibliotecaNamespace.NS)
public class LivroWebServiceImpl implements LivroWebService {

    private final LivroController controller = LivroController.getInstancia();

    @Override
    public Livro cadastrarLivro(String titulo, String isbn, int anoPublicacao, int quantidadeExemplares) {
        Livro livro = new Livro(titulo, isbn, anoPublicacao, quantidadeExemplares);
        return controller.inserir(livro);
    }

    @Override
    public Livro buscarLivro(int id) {
        return controller.buscarPorId(id);
    }

    @Override
    public List<Livro> listarLivros() {
        return controller.listar();
    }

    @Override
    public Livro atualizarLivro(int id, String titulo, String isbn, int anoPublicacao, int quantidadeExemplares) {
        Livro dados = new Livro(titulo, isbn, anoPublicacao, quantidadeExemplares);
        return controller.atualizar(id, dados);
    }

    @Override
    public String excluirLivro(int id) {
        controller.excluir(id);
        return "Livro " + id + " excluído com sucesso.";
    }

    @Override
    public Livro adicionarAutorAoLivro(int idLivro, int idAutor) {
        return controller.adicionarAutor(idLivro, idAutor);
    }

    @Override
    public Livro removerAutorDoLivro(int idLivro, int idAutor) {
        return controller.removerAutor(idLivro, idAutor);
    }
}
