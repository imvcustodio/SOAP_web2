package br.furb.biblioteca.service;

import br.furb.biblioteca.controller.AutorController;
import br.furb.biblioteca.controller.LivroController;
import br.furb.biblioteca.model.Autor;
import br.furb.biblioteca.model.Livro;
import jakarta.jws.WebService;

import java.util.List;

/**
 * Implementação (SIB - Service Implementation Bean) do serviço de Autor.
 * Apenas repassa as chamadas SOAP para a classe controle.
 * Exceções lançadas aqui (validação, não encontrado...) viram um SOAP Fault.
 */
@WebService(endpointInterface = "br.furb.biblioteca.service.AutorWebService",
        serviceName = "AutorService",
        portName = "AutorPort",
        targetNamespace = BibliotecaNamespace.NS)
public class AutorWebServiceImpl implements AutorWebService {

    private final AutorController controller = AutorController.getInstancia();

    @Override
    public Autor cadastrarAutor(String nome, String nacionalidade, int anoNascimento) {
        Autor autor = new Autor(nome, nacionalidade, anoNascimento); // sets validam os campos
        return controller.inserir(autor);
    }

    @Override
    public Autor buscarAutor(int id) {
        return controller.buscarPorId(id);
    }

    @Override
    public List<Autor> listarAutores() {
        return controller.listar();
    }

    @Override
    public Autor atualizarAutor(int id, String nome, String nacionalidade, int anoNascimento) {
        Autor dados = new Autor(nome, nacionalidade, anoNascimento);
        return controller.atualizar(id, dados);
    }

    @Override
    public String excluirAutor(int id) {
        controller.excluir(id);
        return "Autor " + id + " excluído com sucesso.";
    }

    @Override
    public List<Livro> listarLivrosDoAutor(int idAutor) {
        return LivroController.getInstancia().listarPorAutor(idAutor);
    }
}
