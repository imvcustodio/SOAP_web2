package br.furb.biblioteca.cliente;

import br.furb.biblioteca.model.Autor;
import br.furb.biblioteca.model.Livro;
import br.furb.biblioteca.service.AutorWebService;
import br.furb.biblioteca.service.BibliotecaNamespace;
import br.furb.biblioteca.service.LivroWebService;
import jakarta.xml.ws.Service;
import jakarta.xml.ws.WebServiceException;
import jakarta.xml.ws.soap.SOAPFaultException;

import javax.xml.namespace.QName;
import java.net.URI;
import java.util.List;
import java.util.Scanner;

/**
 * Interface de console (cliente SOAP) para o CRUD da biblioteca.
 * Toda validação é feita pelo servidor (setters do modelo); aqui só chamamos
 * os métodos dos serviços e exibimos o resultado ou a mensagem do SOAP Fault.
 *
 * Uso: java br.furb.biblioteca.client.ConsoleBiblioteca [urlBase]
 * Padrão: http://localhost:8080/biblioteca  (WSDLs em /autores?wsdl e /livros?wsdl)
 */
public class ConsoleBiblioteca {

    private static final String URL_BASE_PADRAO = "http://localhost:8080/biblioteca";

    private final Scanner in = new Scanner(System.in);
    private final AutorWebService autorWs;
    private final LivroWebService livroWs;

    @FunctionalInterface
    private interface Acao {
        void executar() throws Exception;
    }

    public ConsoleBiblioteca(String urlBase) throws Exception {
        String ns = BibliotecaNamespace.NS;

        Service autorService = Service.create(
                URI.create(urlBase + "/autores?wsdl").toURL(), new QName(ns, "AutorService"));
        autorWs = autorService.getPort(new QName(ns, "AutorPort"), AutorWebService.class);

        Service livroService = Service.create(
                URI.create(urlBase + "/livros?wsdl").toURL(), new QName(ns, "LivroService"));
        livroWs = livroService.getPort(new QName(ns, "LivroPort"), LivroWebService.class);
    }

    public static void main(String[] args) {
        String urlBase = args.length > 0 ? args[0] : URL_BASE_PADRAO;
        try {
            new ConsoleBiblioteca(urlBase).iniciar();
        } catch (Exception e) {
            System.out.println("Não foi possível conectar aos serviços em " + urlBase);
            System.out.println("Motivo: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------ menus

    private void iniciar() {
        int op;
        do {
            System.out.println("\n===== BIBLIOTECA =====");
            System.out.println("1 - Autores");
            System.out.println("2 - Livros");
            System.out.println("0 - Sair");
            op = lerInt("Opção: ");
            switch (op) {
                case 1 -> menuAutores();
                case 2 -> menuLivros();
                case 0 -> System.out.println("Até logo!");
                default -> System.out.println("Opção inválida.");
            }
        } while (op != 0);
    }

    private void menuAutores() {
        int op;
        do {
            System.out.println("\n--- AUTORES ---");
            System.out.println("1 - Cadastrar");
            System.out.println("2 - Listar");
            System.out.println("3 - Buscar por ID");
            System.out.println("4 - Atualizar");
            System.out.println("5 - Excluir");
            System.out.println("6 - Listar livros do autor");
            System.out.println("0 - Voltar");
            op = lerInt("Opção: ");
            switch (op) {
                case 1 -> executar(this::cadastrarAutor);
                case 2 -> executar(this::listarAutores);
                case 3 -> executar(this::buscarAutor);
                case 4 -> executar(this::atualizarAutor);
                case 5 -> executar(this::excluirAutor);
                case 6 -> executar(this::listarLivrosDoAutor);
                case 0 -> { }
                default -> System.out.println("Opção inválida.");
            }
        } while (op != 0);
    }

    private void menuLivros() {
        int op;
        do {
            System.out.println("\n--- LIVROS ---");
            System.out.println("1 - Cadastrar");
            System.out.println("2 - Listar");
            System.out.println("3 - Buscar por ID");
            System.out.println("4 - Atualizar");
            System.out.println("5 - Excluir");
            System.out.println("6 - Adicionar autor ao livro");
            System.out.println("7 - Remover autor do livro");
            System.out.println("0 - Voltar");
            op = lerInt("Opção: ");
            switch (op) {
                case 1 -> executar(this::cadastrarLivro);
                case 2 -> executar(this::listarLivros);
                case 3 -> executar(this::buscarLivro);
                case 4 -> executar(this::atualizarLivro);
                case 5 -> executar(this::excluirLivro);
                case 6 -> executar(this::adicionarAutorAoLivro);
                case 7 -> executar(this::removerAutorDoLivro);
                case 0 -> { }
                default -> System.out.println("Opção inválida.");
            }
        } while (op != 0);
    }

    // ----------------------------------------------------------------- Autor

    private void cadastrarAutor() {
        String nome = lerTexto("Nome: ");
        String nacionalidade = lerTexto("Nacionalidade: ");
        int ano = lerInt("Ano de nascimento: ");
        Autor autor = autorWs.cadastrarAutor(nome, nacionalidade, ano);
        System.out.println("Autor cadastrado: " + autor);
    }

    private void listarAutores() {
        List<Autor> autores = autorWs.listarAutores();
        if (autores.isEmpty()) {
            System.out.println("Nenhum autor cadastrado.");
            return;
        }
        for (Autor a : autores) {
            System.out.println(a);
        }
    }

    private void buscarAutor() {
        int id = lerInt("ID do autor: ");
        System.out.println(autorWs.buscarAutor(id));
    }

    private void atualizarAutor() {
        int id = lerInt("ID do autor: ");
        String nome = lerTexto("Novo nome: ");
        String nacionalidade = lerTexto("Nova nacionalidade: ");
        int ano = lerInt("Novo ano de nascimento: ");
        Autor autor = autorWs.atualizarAutor(id, nome, nacionalidade, ano);
        System.out.println("Autor atualizado: " + autor);
    }

    private void excluirAutor() {
        int id = lerInt("ID do autor: ");
        System.out.println(autorWs.excluirAutor(id));
    }

    private void listarLivrosDoAutor() {
        int id = lerInt("ID do autor: ");
        List<Livro> livros = autorWs.listarLivrosDoAutor(id);
        if (livros.isEmpty()) {
            System.out.println("Este autor não possui livros.");
            return;
        }
        for (Livro l : livros) {
            System.out.println(l);
        }
    }

    // ----------------------------------------------------------------- Livro

    private void cadastrarLivro() {
        String titulo = lerTexto("Título: ");
        int ano = lerInt("Ano de publicação: ");
        int qtd = lerInt("Quantidade de exemplares: ");
        Livro livro = livroWs.cadastrarLivro(titulo, ano, qtd);
        System.out.println("Livro cadastrado: " + livro);
        vincularAutoresPeloId(livro.getId());
    }

    /** Pede o ID de cada autor, busca o autor por esse ID e o vincula ao livro. */
    private void vincularAutoresPeloId(int idLivro) {
        while (true) {
            int idAutor = lerInt("ID do autor para vincular (0 para terminar): ");
            if (idAutor == 0) {
                return;
            }
            executar(() -> {
                Autor autor = autorWs.buscarAutor(idAutor);
                System.out.println("Autor encontrado: " + autor);
                Livro livro = livroWs.adicionarAutorAoLivro(idLivro, idAutor);
                System.out.println("Autor vinculado: " + livro);
            });
        }
    }

    private void listarLivros() {
        List<Livro> livros = livroWs.listarLivros();
        if (livros.isEmpty()) {
            System.out.println("Nenhum livro cadastrado.");
            return;
        }
        for (Livro l : livros) {
            System.out.println(l);
        }
    }

    private void buscarLivro() {
        int id = lerInt("ID do livro: ");
        System.out.println(livroWs.buscarLivro(id));
    }

    private void atualizarLivro() {
        int id = lerInt("ID do livro: ");
        String titulo = lerTexto("Novo título: ");
        int ano = lerInt("Novo ano de publicação: ");
        int qtd = lerInt("Nova quantidade de exemplares: ");
        Livro livro = livroWs.atualizarLivro(id, titulo, ano, qtd);
        System.out.println("Livro atualizado: " + livro);
    }

    private void excluirLivro() {
        int id = lerInt("ID do livro: ");
        System.out.println(livroWs.excluirLivro(id));
    }

    private void adicionarAutorAoLivro() {
        int idLivro = lerInt("ID do livro: ");
        int idAutor = lerInt("ID do autor: ");
        System.out.println(livroWs.adicionarAutorAoLivro(idLivro, idAutor));
    }

    private void removerAutorDoLivro() {
        int idLivro = lerInt("ID do livro: ");
        int idAutor = lerInt("ID do autor: ");
        System.out.println(livroWs.removerAutorDoLivro(idLivro, idAutor));
    }

    // ---------------------------------------------------------------- apoio

    /** Exibe a mensagem do SOAP Fault (erros de validação/negócio do servidor). */
    private void executar(Acao acao) {
        try {
            acao.executar();
        } catch (SOAPFaultException e) {
            System.out.println("Erro: " + e.getFault().getFaultString());
        } catch (WebServiceException e) {
            System.out.println("Falha de comunicação com o servidor: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Erro inesperado: " + e.getMessage());
        }
    }

    private String lerTexto(String prompt) {
        System.out.print(prompt);
        return in.nextLine();
    }

    private int lerInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(in.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro.");
            }
        }
    }
}
