package br.furb.biblioteca.publisher;

import br.furb.biblioteca.controller.AutorService;
import br.furb.biblioteca.controller.LivroService;
import br.furb.biblioteca.model.Autor;
import br.furb.biblioteca.model.Livro;
import br.furb.biblioteca.service.BibliotecaWebServiceImpl;
import jakarta.xml.ws.Endpoint;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Publica localmente o Web Service SOAP da biblioteca.
 *
 * Um único serviço (BibliotecaService) gerencia autores, livros e o N:N,
 * então existe um único WSDL, gerado automaticamente em:
 *   http://localhost:8080/biblioteca?wsdl
 */
public class BibliotecaPublisher {

    public static final String URL = "http://localhost:8080/biblioteca";

    public static void main(String[] args) {
        // Não envia a stack trace do servidor dentro do SOAP Fault
        System.setProperty("com.sun.xml.ws.fault.SOAPFaultBuilder.disableCaptureStackTrace", "true");

        carregarDadosIniciais();

        // Uma única thread atende as requisições, em ordem (os Maps não são thread-safe)
        ExecutorService executor = Executors.newSingleThreadExecutor();

        Endpoint endpoint = Endpoint.create(new BibliotecaWebServiceImpl());
        endpoint.setExecutor(executor);
        endpoint.publish(URL);

        System.out.println("=====================================================");
        System.out.println(" Web Service SOAP - Biblioteca publicado!");
        System.out.println(" Endpoint: " + URL);
        System.out.println(" WSDL    : " + URL + "?wsdl");
        System.out.println(" (Ctrl+C para encerrar)");
        System.out.println("=====================================================");
    }

    /** Alguns registros para facilitar testes pelo navegador/SoapUI. */
    private static void carregarDadosIniciais() {
        AutorService autores = AutorService.getInstancia();
        LivroService livros = LivroService.getInstancia();

        Autor machado = autores.inserir(new Autor("Machado de Assis", "Brasileira", 1839));
        Autor clarice = autores.inserir(new Autor("Clarice Lispector", "Brasileira", 1920));

        Livro domCasmurro = livros.inserir(new Livro("Dom Casmurro", 1899, 3));
        Livro horaEstrela = livros.inserir(new Livro("A Hora da Estrela", 1977, 2));

        livros.adicionarAutor(domCasmurro.getId(), machado.getId());
        livros.adicionarAutor(horaEstrela.getId(), clarice.getId());
    }
}
