package br.furb.biblioteca.model;

import br.furb.biblioteca.exception.CampoObrigatorioException;
import br.furb.biblioteca.exception.ValorInvalidoException;

import java.time.Year;

/**
 * Classe modelo Autor.
 * Relacionamento N:N com {@link Livro}: um autor pode escrever vários livros
 * e um livro pode ter vários autores.
 *
 * Todas as validações ficam nos métodos set.
 */
public class Autor {

    private int id;
    private String nome;
    private String nacionalidade;
    private int anoNascimento;

    /** Construtor vazio exigido pelo JAXB (conversão objeto <-> XML). */
    public Autor() {
    }

    public Autor(String nome, String nacionalidade, int anoNascimento) {
        setNome(nome);
        setNacionalidade(nacionalidade);
        setAnoNascimento(anoNascimento);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id <= 0) {
            throw new ValorInvalidoException("id", "deve ser maior que zero.");
        }
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new CampoObrigatorioException("nome");
        }
        nome = nome.trim();
        if (nome.length() < 3 || nome.length() > 100) {
            throw new ValorInvalidoException("nome", "deve ter entre 3 e 100 caracteres.");
        }
        if (!nome.matches("[\\p{L} .'-]+")) {
            throw new ValorInvalidoException("nome", "deve conter apenas letras, espaços, ponto, apóstrofo ou hífen.");
        }
        this.nome = nome;
    }

    public String getNacionalidade() {
        return nacionalidade;
    }

    public void setNacionalidade(String nacionalidade) {
        if (nacionalidade == null || nacionalidade.isBlank()) {
            throw new CampoObrigatorioException("nacionalidade");
        }
        nacionalidade = nacionalidade.trim();
        if (nacionalidade.length() < 3 || nacionalidade.length() > 50) {
            throw new ValorInvalidoException("nacionalidade", "deve ter entre 3 e 50 caracteres.");
        }
        this.nacionalidade = nacionalidade;
    }

    public int getAnoNascimento() {
        return anoNascimento;
    }

    public void setAnoNascimento(int anoNascimento) {
        int anoAtual = Year.now().getValue();
        if (anoNascimento < 1000 || anoNascimento > anoAtual) {
            throw new ValorInvalidoException("anoNascimento", "deve estar entre 1000 e " + anoAtual + ".");
        }
        this.anoNascimento = anoNascimento;
    }

    @Override
    public String toString() {
        return "Autor{id=" + id + ", nome='" + nome + "', nacionalidade='" + nacionalidade
                + "', anoNascimento=" + anoNascimento + "}";
    }
}
