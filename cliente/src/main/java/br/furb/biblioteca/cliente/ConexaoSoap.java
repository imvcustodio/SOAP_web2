package br.furb.biblioteca.cliente;

import br.furb.biblioteca.cliente.ws.autor.AutorService;
import br.furb.biblioteca.cliente.ws.autor.AutorWebService;
import br.furb.biblioteca.cliente.ws.livro.LivroService;
import br.furb.biblioteca.cliente.ws.livro.LivroWebService;
import jakarta.xml.ws.BindingProvider;

/**
 * Cria os "ports" (stubs) usados para chamar o servidor.
 *
 * As classes AutorService, AutorWebService, LivroService e LivroWebService
 * NÃO foram escritas à mão: o wsimport as gerou a partir do contrato WSDL
 * (src/main/resources/wsdl). O cliente não conhece nenhuma classe do servidor,
 * só o contrato.
 */
public class ConexaoSoap {

    public static final String URL_PADRAO = "http://localhost:8080/biblioteca";

    private final AutorWebService autores;
    private final LivroWebService livros;

    public ConexaoSoap(String urlBase) {
        // 1) Service gerado lê o WSDL empacotado no cliente (contrato)
        // 2) getXxxPort() devolve o stub que implementa a interface do serviço
        autores = new AutorService().getAutorPort();
        livros = new LivroService().getLivroPort();

        // 3) Define o endereço real do servidor (endpoint) para onde o XML será enviado
        apontarPara(autores, urlBase + "/autores");
        apontarPara(livros, urlBase + "/livros");
    }

    private static void apontarPara(Object port, String endereco) {
        ((BindingProvider) port).getRequestContext()
                .put(BindingProvider.ENDPOINT_ADDRESS_PROPERTY, endereco);
    }

    public AutorWebService autores() {
        return autores;
    }

    public LivroWebService livros() {
        return livros;
    }
}
