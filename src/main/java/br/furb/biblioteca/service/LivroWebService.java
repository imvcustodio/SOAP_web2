package br.furb.biblioteca.service;

import br.furb.biblioteca.model.Livro;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import jakarta.jws.soap.SOAPBinding;

import java.util.List;

/**
 * SEI (Service Endpoint Interface) de Livro.
 */
@WebService(name = "LivroWebService", targetNamespace = BibliotecaNamespace.NS)
@SOAPBinding(style = SOAPBinding.Style.DOCUMENT, use = SOAPBinding.Use.LITERAL)
public interface LivroWebService {

    @WebMethod
    @WebResult(name = "livro")
    Livro cadastrarLivro(@WebParam(name = "titulo") String titulo,
                         @WebParam(name = "isbn") String isbn,
                         @WebParam(name = "anoPublicacao") int anoPublicacao,
                         @WebParam(name = "quantidadeExemplares") int quantidadeExemplares);

    @WebMethod
    @WebResult(name = "livro")
    Livro buscarLivro(@WebParam(name = "id") int id);

    @WebMethod
    @WebResult(name = "livro")
    List<Livro> listarLivros();

    @WebMethod
    @WebResult(name = "livro")
    Livro atualizarLivro(@WebParam(name = "id") int id,
                         @WebParam(name = "titulo") String titulo,
                         @WebParam(name = "isbn") String isbn,
                         @WebParam(name = "anoPublicacao") int anoPublicacao,
                         @WebParam(name = "quantidadeExemplares") int quantidadeExemplares);

    @WebMethod
    @WebResult(name = "mensagem")
    String excluirLivro(@WebParam(name = "id") int id);

    @WebMethod
    @WebResult(name = "livro")
    Livro adicionarAutorAoLivro(@WebParam(name = "idLivro") int idLivro,
                                @WebParam(name = "idAutor") int idAutor);

    @WebMethod
    @WebResult(name = "livro")
    Livro removerAutorDoLivro(@WebParam(name = "idLivro") int idLivro,
                              @WebParam(name = "idAutor") int idAutor);
}
