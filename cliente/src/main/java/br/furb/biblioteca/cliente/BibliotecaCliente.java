package br.furb.biblioteca.cliente;

import br.furb.biblioteca.cliente.ws.Autor;
import br.furb.biblioteca.cliente.ws.BibliotecaWebService;
import br.furb.biblioteca.cliente.ws.Livro;
import jakarta.xml.ws.WebServiceException;
import jakarta.xml.ws.soap.SOAPFaultException;

import java.util.List;

import static br.furb.biblioteca.cliente.Formatador.texto;

/**
 * Teste automático do Web Service SOAP: executa todo o CRUD, o relacionamento
 * N:N e os casos de erro (que voltam do servidor como SOAP Fault).
 *
 * Argumentos opcionais: [urlBase] [xml]
 *   urlBase  endpoint do serviço, padrão http://localhost:8080/biblioteca
 *   xml      imprime os envelopes SOAP enviados e recebidos
 */
public class BibliotecaCliente {

    private static int falhas = 0;

    public static void main(String[] args) {
        String urlBase = ConexaoSoap.URL_PADRAO;
        for (String arg : args) {
            if (arg.startsWith("http")) urlBase = arg;
            if (arg.equalsIgnoreCase("xml") || arg.equalsIgnoreCase("--xml")) {
                System.setProperty("com.sun.xml.ws.transport.http.client.HttpTransportPipe.dump", "true");
            }
        }

        try {
            executarTestes(urlBase);
        } catch (SOAPFaultException e) {
            throw e;
        } catch (WebServiceException e) {
            System.out.println("Não foi possível falar com o servidor em " + urlBase);
            System.out.println("Ele está rodando? (cd servidor && mvn compile exec:exec)");
            System.out.println("Detalhe: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void executarTestes(String urlBase) {
        // Um único port (do único WSDL) atende autores, livros e o N:N
        BibliotecaWebService biblioteca = new ConexaoSoap(urlBase).biblioteca();
        System.out.println("Servidor: " + urlBase);

        titulo("AUTOR - CREATE (cadastrarAutor)");
        Autor tolkien = biblioteca.cadastrarAutor("J. R. R. Tolkien", "Britânica", 1892);
        Autor gaiman = biblioteca.cadastrarAutor("Neil Gaiman", "Britânica", 1960);
        Autor pratchett = biblioteca.cadastrarAutor("Terry Pratchett", "Britânica", 1948);
        System.out.println("Cadastrado: " + texto(tolkien));
        System.out.println("Cadastrado: " + texto(gaiman));
        System.out.println("Cadastrado: " + texto(pratchett));

        titulo("AUTOR - READ (buscarAutor / listarAutores)");
        System.out.println("Busca id " + gaiman.getId() + ": " + texto(biblioteca.buscarAutor(gaiman.getId())));
        imprimirAutores(biblioteca.listarAutores());

        titulo("AUTOR - UPDATE (atualizarAutor)");
        System.out.println("Atualizado: " + texto(biblioteca.atualizarAutor(tolkien.getId(), "John Ronald Reuel Tolkien", "Britânica", 1892)));

        titulo("LIVRO - CREATE (cadastrarLivro)");
        Livro hobbit = biblioteca.cadastrarLivro("O Hobbit", 1937, 4);
        Livro belasMaldicoes = biblioteca.cadastrarLivro("Belas Maldições", 1990, 2);
        System.out.println("Cadastrado: " + texto(hobbit));
        System.out.println("Cadastrado: " + texto(belasMaldicoes));

        titulo("RELACIONAMENTO N:N (adicionarAutorAoLivro)");
        biblioteca.adicionarAutorAoLivro(hobbit.getId(), tolkien.getId());
        biblioteca.adicionarAutorAoLivro(belasMaldicoes.getId(), gaiman.getId());
        System.out.println(texto(biblioteca.adicionarAutorAoLivro(belasMaldicoes.getId(), pratchett.getId())));
        System.out.println("Livros do autor " + gaiman.getNome() + ":");
        for (Livro l : biblioteca.listarLivrosDoAutor(gaiman.getId())) {
            System.out.println("  " + texto(l));
        }

        titulo("LIVRO - READ (buscarLivro / listarLivros)");
        System.out.println("Busca id " + hobbit.getId() + ": " + texto(biblioteca.buscarLivro(hobbit.getId())));
        imprimirLivros(biblioteca.listarLivros());

        titulo("LIVRO - UPDATE (atualizarLivro)");
        System.out.println("Atualizado: " + texto(biblioteca.atualizarLivro(hobbit.getId(), "O Hobbit - Edição Ilustrada", 1937, 10)));

        titulo("RELACIONAMENTO N:N (removerAutorDoLivro)");
        System.out.println(texto(biblioteca.removerAutorDoLivro(belasMaldicoes.getId(), pratchett.getId())));

        titulo("DELETE (excluirLivro / excluirAutor)");
        System.out.println(biblioteca.excluirLivro(belasMaldicoes.getId()));
        System.out.println(biblioteca.excluirAutor(pratchett.getId()));
        imprimirLivros(biblioteca.listarLivros());
        imprimirAutores(biblioteca.listarAutores());

        titulo("VALIDAÇÕES - erros retornados como SOAP Fault");
        testarErro("Nome em branco", () -> biblioteca.cadastrarAutor("   ", "Brasileira", 1950));
        testarErro("Ano de nascimento no futuro", () -> biblioteca.cadastrarAutor("Fulano de Tal", "Brasileira", 3000));
        testarErro("Nacionalidade nula", () -> biblioteca.cadastrarAutor("Fulano de Tal", null, 1950));
        testarErro("Título em branco", () -> biblioteca.cadastrarLivro("", 2000, 1));
        testarErro("Ano de publicação inválido", () -> biblioteca.cadastrarLivro("Livro X", 1000, 1));
        testarErro("Exemplares negativos", () -> biblioteca.cadastrarLivro("Livro Y", 2000, -5));
        testarErro("Livro inexistente", () -> biblioteca.buscarLivro(999));
        testarErro("Autor inexistente", () -> biblioteca.excluirAutor(999));
        testarErro("Autor já vinculado", () -> biblioteca.adicionarAutorAoLivro(hobbit.getId(), tolkien.getId()));
        testarErro("Vincular autor inexistente", () -> biblioteca.adicionarAutorAoLivro(hobbit.getId(), 999));

        titulo("LIMPEZA - remove os registros criados por este teste");
        System.out.println(biblioteca.excluirLivro(hobbit.getId()));
        System.out.println(biblioteca.excluirAutor(tolkien.getId()));
        System.out.println(biblioteca.excluirAutor(gaiman.getId()));

        System.out.println(falhas == 0
                ? "\nTodos os testes foram executados com sucesso."
                : "\n" + falhas + " teste(s) de erro NÃO retornaram SOAP Fault!");
    }

    private static void testarErro(String descricao, Runnable chamada) {
        try {
            chamada.run();
            falhas++;
            System.out.println("[FALHOU] " + descricao + ": nenhum erro foi retornado!");
        } catch (SOAPFaultException e) {
            System.out.println("[OK] " + descricao + " -> SOAP Fault: " + e.getFault().getFaultString());
        }
    }

    private static void imprimirAutores(List<Autor> autores) {
        System.out.println("Autores cadastrados:");
        if (Formatador.vazio(autores)) {
            System.out.println("  (nenhum)");
            return;
        }
        for (Autor a : autores) System.out.println("  " + texto(a));
    }

    private static void imprimirLivros(List<Livro> livros) {
        System.out.println("Livros:");
        if (Formatador.vazio(livros)) {
            System.out.println("  (nenhum)");
            return;
        }
        for (Livro l : livros) System.out.println("  " + texto(l));
    }

    private static void titulo(String texto) {
        System.out.println("\n==== " + texto + " ====");
    }
}
