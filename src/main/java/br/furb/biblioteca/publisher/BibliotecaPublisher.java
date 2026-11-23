package br.furb.biblioteca.publisher;

import br.furb.biblioteca.controller.AutorController;
import br.furb.biblioteca.controller.LivroController;
import br.furb.biblioteca.model.Autor;
import br.furb.biblioteca.model.Livro;
import br.furb.biblioteca.service.AutorWebServiceImpl;
import br.furb.biblioteca.service.LivroWebServiceImpl;
import jakarta.xml.ws.Endpoint;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Publica localmente os Web Services SOAP da biblioteca.
 *
 * WSDLs gerados automaticamente:
 *   http://localhost:8080/biblioteca/autores?wsdl
 *   http://localhost:8080/biblioteca/livros?wsdl
 */
public class BibliotecaPublisher {

    public static final String URL_BASE = "http://localhost:8080/biblioteca";

    public static void main(String[] args) {
        // Não envia a stack trace do servidor dentro do SOAP Fault
        System.setProperty("com.sun.xml.ws.fault.SOAPFaultBuilder.disableCaptureStackTrace", "true");

        carregarDadosIniciais();

        // Uma única thread atende as requisições, em ordem (os Maps não são thread-safe)
        ExecutorService executor = Executors.newSingleThreadExecutor();

        publicar(URL_BASE + "/autores", new AutorWebServiceImpl(), executor);
        publicar(URL_BASE + "/livros", new LivroWebServiceImpl(), executor);

        System.out.println("=====================================================");
        System.out.println(" Web Service SOAP - Biblioteca publicado!");
        System.out.println(" WSDL Autores: " + URL_BASE + "/autores?wsdl");
        System.out.println(" WSDL Livros : " + URL_BASE + "/livros?wsdl");
        System.out.println(" (Ctrl+C para encerrar)");
        System.out.println("=====================================================");
    }

    private static void publicar(String url, Object implementacao, ExecutorService executor) {
        Endpoint endpoint = Endpoint.create(implementacao);
        endpoint.setExecutor(executor);
        endpoint.publish(url);
    }

    /** Alguns registros para facilitar testes pelo navegador/SoapUI. */
    private static void carregarDadosIniciais() {
        AutorController autores = AutorController.getInstancia();
        LivroController livros = LivroController.getInstancia();

        Autor machado = autores.inserir(new Autor("Machado de Assis", "Brasileira", 1839));
        Autor clarice = autores.inserir(new Autor("Clarice Lispector", "Brasileira", 1920));

        Livro domCasmurro = livros.inserir(new Livro("Dom Casmurro", "978-85-359-0277-1", 1899, 3));
        Livro horaEstrela = livros.inserir(new Livro("A Hora da Estrela", "9788532508126", 1977, 2));

        livros.adicionarAutor(domCasmurro.getId(), machado.getId());
        livros.adicionarAutor(horaEstrela.getId(), clarice.getId());
    }
}
