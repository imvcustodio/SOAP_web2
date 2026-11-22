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
 * SEI (Service Endpoint Interface) de Autor.
 * Cada método vira uma operação no WSDL (wsdl:operation).
 */
@WebService(name = "AutorWebService", targetNamespace = BibliotecaNamespace.NS)
@SOAPBinding(style = SOAPBinding.Style.DOCUMENT, use = SOAPBinding.Use.LITERAL)
public interface AutorWebService {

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
}
