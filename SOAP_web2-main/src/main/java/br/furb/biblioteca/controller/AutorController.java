package br.furb.biblioteca.controller;

import br.furb.biblioteca.exception.RegistroNaoEncontradoException;
import br.furb.biblioteca.model.Autor;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Classe controle de Autor: CRUD usando um Map para simular uma tabela do banco.
 * Singleton para que todos os serviços compartilhem os mesmos dados em memória.
 */
public class AutorController {

    private static final AutorController INSTANCIA = new AutorController();

    /** "Tabela" de autores: chave = id, valor = autor. */
    private final Map<Integer, Autor> autores = new LinkedHashMap<>();
    private int proximoId = 1;

    private AutorController() {
    }

    public static AutorController getInstancia() {
        return INSTANCIA;
    }

    // ---------- CREATE ----------
    public Autor inserir(Autor autor) {
        autor.setId(proximoId++);
        autores.put(autor.getId(), autor);
        return autor;
    }

    // ---------- READ ----------
    public Autor buscarPorId(int id) {
        Autor autor = autores.get(id);
        if (autor == null) {
            throw new RegistroNaoEncontradoException("Autor", id);
        }
        return autor;
    }

    public List<Autor> listar() {
        return new ArrayList<>(autores.values());
    }

    // ---------- UPDATE ----------
    /**
     * Atualiza os dados do autor. O objeto "dados" já chega validado
     * (foi construído pelos sets), então não há risco de atualização parcial.
     */
    public Autor atualizar(int id, Autor dados) {
        Autor autor = buscarPorId(id);
        autor.setNome(dados.getNome());
        autor.setNacionalidade(dados.getNacionalidade());
        autor.setAnoNascimento(dados.getAnoNascimento());
        return autor;
    }

    // ---------- DELETE ----------
    /** Exclui o autor e o remove de todos os livros em que aparecia. */
    public void excluir(int id) {
        buscarPorId(id);
        LivroController.getInstancia().removerAutorDeTodosOsLivros(id);
        autores.remove(id);
    }
}
