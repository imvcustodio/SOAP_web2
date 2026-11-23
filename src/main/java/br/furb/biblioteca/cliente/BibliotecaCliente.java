package br.furb.biblioteca.cliente;

import br.furb.biblioteca.model.Autor;
import br.furb.biblioteca.model.Livro;
import br.furb.biblioteca.service.AutorWebService;
import br.furb.biblioteca.service.BibliotecaNamespace;
import br.furb.biblioteca.service.LivroWebService;
import jakarta.xml.ws.Service;
import jakarta.xml.ws.soap.SOAPFaultException;

import javax.xml.namespace.QName;
import java.net.URI;
import java.net.URL;
import java.util.List;

/**
 * Aplicação cliente que consome o Web Service SOAP da biblioteca
 * e testa todas as operações do CRUD (inclusive os casos de erro).
 *
 * Execute com o argumento "--xml" para ver os envelopes SOAP trafegados.
 */
public class BibliotecaCliente {

    private static final String URL_BASE = "http://localhost:8080/biblioteca";

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("--xml")) {
            // Imprime no console as mensagens SOAP enviadas e recebidas
            System.setProperty("com.sun.xml.ws.transport.http.client.HttpTransportPipe.dump", "true");
        }

        // 1) Lê o WSDL e cria o "stub" (proxy) de cada serviço
        AutorWebService autorWS = criarPorta(URL_BASE + "/autores?wsdl", "AutorService", "AutorPort", AutorWebService.class);
        LivroWebService livroWS = criarPorta(URL_BASE + "/livros?wsdl", "LivroService", "LivroPort", LivroWebService.class);

        titulo("AUTOR - CREATE (cadastrarAutor)");
        Autor tolkien = autorWS.cadastrarAutor("J. R. R. Tolkien", "Britânica", 1892);
        Autor gaiman = autorWS.cadastrarAutor("Neil Gaiman", "Britânica", 1960);
        Autor pratchett = autorWS.cadastrarAutor("Terry Pratchett", "Britânica", 1948);
        System.out.println("Cadastrado: " + tolkien);
        System.out.println("Cadastrado: " + gaiman);
        System.out.println("Cadastrado: " + pratchett);

        titulo("AUTOR - READ (buscarAutor / listarAutores)");
        System.out.println("Busca id " + gaiman.getId() + ": " + autorWS.buscarAutor(gaiman.getId()));
        imprimirAutores(autorWS.listarAutores());

        titulo("AUTOR - UPDATE (atualizarAutor)");
        System.out.println("Atualizado: " + autorWS.atualizarAutor(tolkien.getId(), "John Ronald Reuel Tolkien", "Britânica", 1892));

        titulo("LIVRO - CREATE (cadastrarLivro)");
        Livro hobbit = livroWS.cadastrarLivro("O Hobbit", "978-85-9508-078-8", 1937, 4);
        Livro belasMaldicoes = livroWS.cadastrarLivro("Belas Maldições", "978-85-286-1863-7", 1990, 2);
        System.out.println("Cadastrado: " + hobbit);
        System.out.println("Cadastrado: " + belasMaldicoes);

        titulo("RELACIONAMENTO N:N (adicionarAutorAoLivro)");
        livroWS.adicionarAutorAoLivro(hobbit.getId(), tolkien.getId());
        livroWS.adicionarAutorAoLivro(belasMaldicoes.getId(), gaiman.getId());
        // um livro com vários autores:
        System.out.println(livroWS.adicionarAutorAoLivro(belasMaldicoes.getId(), pratchett.getId()));
        System.out.println("Livros do autor " + gaiman.getNome() + ":");
        imprimirLivros(autorWS.listarLivrosDoAutor(gaiman.getId()));

        titulo("LIVRO - READ (buscarLivro / listarLivros)");
        System.out.println("Busca id " + hobbit.getId() + ": " + livroWS.buscarLivro(hobbit.getId()));
        imprimirLivros(livroWS.listarLivros());

        titulo("LIVRO - UPDATE (atualizarLivro)");
        System.out.println("Atualizado: " + livroWS.atualizarLivro(hobbit.getId(), "O Hobbit - Edição Ilustrada", "978-85-9508-078-8", 1937, 10));

        titulo("RELACIONAMENTO N:N (removerAutorDoLivro)");
        System.out.println(livroWS.removerAutorDoLivro(belasMaldicoes.getId(), pratchett.getId()));

        titulo("DELETE (excluirLivro / excluirAutor)");
        System.out.println(livroWS.excluirLivro(belasMaldicoes.getId()));
        System.out.println(autorWS.excluirAutor(pratchett.getId()));
        imprimirLivros(livroWS.listarLivros());
        imprimirAutores(autorWS.listarAutores());

        titulo("VALIDAÇÕES - erros retornados como SOAP Fault");
        testarErro("Nome em branco", () -> autorWS.cadastrarAutor("   ", "Brasileira", 1950));
        testarErro("Ano de nascimento no futuro", () -> autorWS.cadastrarAutor("Fulano de Tal", "Brasileira", 3000));
        testarErro("Nacionalidade nula", () -> autorWS.cadastrarAutor("Fulano de Tal", null, 1950));
        testarErro("Título em branco", () -> livroWS.cadastrarLivro("", "9788535902771", 2000, 1));
        testarErro("ISBN inválido", () -> livroWS.cadastrarLivro("Livro X", "123", 2000, 1));
        testarErro("ISBN duplicado", () -> livroWS.cadastrarLivro("Outro", "978-85-9508-078-8", 2000, 1));
        testarErro("Exemplares negativos", () -> livroWS.cadastrarLivro("Livro Y", "9788535902771", 2000, -5));
        testarErro("Livro inexistente", () -> livroWS.buscarLivro(999));
        testarErro("Autor inexistente", () -> autorWS.excluirAutor(999));
        testarErro("Autor já vinculado", () -> livroWS.adicionarAutorAoLivro(hobbit.getId(), tolkien.getId()));

        titulo("LIMPEZA - remove os registros criados por este teste");
        System.out.println(livroWS.excluirLivro(hobbit.getId()));
        System.out.println(autorWS.excluirAutor(tolkien.getId()));
        System.out.println(autorWS.excluirAutor(gaiman.getId()));

        System.out.println("\nTodos os testes foram executados.");
    }

    private static <T> T criarPorta(String wsdl, String servico, String porta, Class<T> sei) throws Exception {
        URL url = URI.create(wsdl).toURL();
        Service service = Service.create(url, new QName(BibliotecaNamespace.NS, servico));
        return service.getPort(new QName(BibliotecaNamespace.NS, porta), sei);
    }

    private static void testarErro(String descricao, Runnable chamada) {
        try {
            chamada.run();
            System.out.println("[FALHOU] " + descricao + ": nenhum erro foi retornado!");
        } catch (SOAPFaultException e) {
            System.out.println("[OK] " + descricao + " -> SOAP Fault: " + e.getFault().getFaultString());
        }
    }

    private static void imprimirAutores(List<Autor> autores) {
        System.out.println("Autores cadastrados:");
        if (autores == null || autores.isEmpty()) {
            System.out.println("  (nenhum)");
            return;
        }
        for (Autor a : autores) System.out.println("  " + a);
    }

    private static void imprimirLivros(List<Livro> livros) {
        System.out.println("Livros:");
        if (livros == null || livros.isEmpty()) {
            System.out.println("  (nenhum)");
            return;
        }
        for (Livro l : livros) System.out.println("  " + l);
    }

    private static void titulo(String texto) {
        System.out.println("\n==== " + texto + " ====");
    }
}
