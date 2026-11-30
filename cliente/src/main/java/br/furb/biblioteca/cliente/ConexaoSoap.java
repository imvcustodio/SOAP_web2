package br.furb.biblioteca.cliente;

import br.furb.biblioteca.cliente.ws.BibliotecaService;
import br.furb.biblioteca.cliente.ws.BibliotecaWebService;
import jakarta.xml.ws.BindingProvider;

/**
 * Cria o "port" (stub) usado para chamar o servidor.
 *
 * As classes BibliotecaService e BibliotecaWebService NÃO foram escritas à mão:
 * o wsimport as gerou a partir do contrato WSDL único da biblioteca
 * (src/main/resources/wsdl/biblioteca.wsdl). O cliente não conhece nenhuma
 * classe do servidor, só o contrato.
 */
public class ConexaoSoap {

    public static final String URL_PADRAO = "http://localhost:8080/biblioteca";

    private final BibliotecaWebService biblioteca;

    public ConexaoSoap(String url) {
        // 1) Service gerado lê o WSDL empacotado no cliente (contrato)
        // 2) getBibliotecaPort() devolve o stub que implementa a interface do serviço
        biblioteca = new BibliotecaService().getBibliotecaPort();

        // 3) Define o endereço real do servidor (endpoint) para onde o XML será enviado
        ((BindingProvider) biblioteca).getRequestContext()
                .put(BindingProvider.ENDPOINT_ADDRESS_PROPERTY, url);
    }

    /** Port único com todas as operações da biblioteca (autores, livros e N:N). */
    public BibliotecaWebService biblioteca() {
        return biblioteca;
    }
}
