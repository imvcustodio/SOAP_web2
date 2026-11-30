package br.furb.biblioteca.service;

import br.furb.biblioteca.model.Autor;
import br.furb.biblioteca.model.Livro;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import jakarta.jws.soap.SOAPBinding;

import java.util.List;

/**
 * SEI (Service Endpoint Interface) da Biblioteca.
 * Um único Web Service (e portanto um único WSDL) gerencia toda a biblioteca:
 * autores, livros e o relacionamento N:N entre eles.
 * Cada método vira uma operação no WSDL (wsdl:operation).
 */
@WebService(name = "BibliotecaWebService", targetNamespace = BibliotecaNamespace.NS)
@SOAPBinding(style = SOAPBinding.Style.DOCUMENT, use = SOAPBinding.Use.LITERAL)
public interface BibliotecaWebService {

    // ---------------------------------------------------------------- AUTOR

    @WebMethod
    @WebResult(name = "autor")
    Autor cadastrarAutor(@WebParam(name = "nome") String nome,
                         @WebParam(name = "nacionalidade") String nacionalidade,
                         @WebParam(name = "anoNascimento") int anoNascimento);

    @WebMethod
    @WebResult(name = "autor")
    Autor buscarAutor(@WebParam(name = "id") int id);

    @WebMethod
    @WebResult(name = "autor")
    List<Autor> listarAutores();

    @WebMethod
    @WebResult(name = "autor")
    Autor atualizarAutor(@WebParam(name = "id") int id,
                         @WebParam(name = "nome") String nome,
                         @WebParam(name = "nacionalidade") String nacionalidade,
                         @WebParam(name = "anoNascimento") int anoNascimento);

    @WebMethod
    @WebResult(name = "mensagem")
    String excluirAutor(@WebParam(name = "id") int id);

    @WebMethod
    @WebResult(name = "livro")
    List<Livro> listarLivrosDoAutor(@WebParam(name = "idAutor") int idAutor);

    // ---------------------------------------------------------------- LIVRO

    @WebMethod
    @WebResult(name = "livro")
    Livro cadastrarLivro(@WebParam(name = "titulo") String titulo,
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
                         @WebParam(name = "anoPublicacao") int anoPublicacao,
                         @WebParam(name = "quantidadeExemplares") int quantidadeExemplares);

    @WebMethod
    @WebResult(name = "mensagem")
    String excluirLivro(@WebParam(name = "id") int id);

    // ------------------------------------------------- RELACIONAMENTO N:N

    @WebMethod
    @WebResult(name = "livro")
    Livro adicionarAutorAoLivro(@WebParam(name = "idLivro") int idLivro,
                                @WebParam(name = "idAutor") int idAutor);

    @WebMethod
    @WebResult(name = "livro")
    Livro removerAutorDoLivro(@WebParam(name = "idLivro") int idLivro,
                              @WebParam(name = "idAutor") int idAutor);
}
