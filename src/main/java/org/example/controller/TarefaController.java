package org.example.controller;

import org.example.model.Categoria;
import org.example.model.FiltroTarefa;
import org.example.model.RepositorioTarefas;
import org.example.model.Tarefa;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * @author Guilherme Lima Conte
 */

public class TarefaController {
    private final RepositorioTarefas repositorioTarefas;

    public TarefaController(RepositorioTarefas repositorioTarefas) {
        this.repositorioTarefas = repositorioTarefas;
    }

    public void adicionar(String name, String description, LocalDateTime date, byte priority, Categoria category) {
        repositorioTarefas.adicionarTarefa(new Tarefa(name, description, date, priority, category));
    }

    public List<Tarefa> listar() {
        return repositorioTarefas.getTodasTarefas();
    }

    public List<Tarefa> filtrarPorCategoria(String category) {
        return repositorioTarefas.filtrar(FiltroTarefa.porCategoria(category));
    }

    public List<Tarefa> filtrarPorPrioridade(int priority) {
        return repositorioTarefas.filtrar(FiltroTarefa.porPrioridade(priority));
    }

    public List<Tarefa> filtrarPorStatus(Tarefa.TarefaStatus status) {
        return repositorioTarefas.filtrar(FiltroTarefa.porStatus(status));
    }

    public Optional<Tarefa> buscarPorId(int id) {
        return repositorioTarefas.buscarTarefaPorId(id);
    }

    public boolean editar(int id, String name, String description, LocalDateTime date, byte priority, Categoria category) {
        return repositorioTarefas.editarTarefa(id, name, description, date, priority, category);
    }

    public boolean atualizarStatus(int id, Tarefa.TarefaStatus novoStatus) {
        return repositorioTarefas.atualizarStatus(id, novoStatus);
    }

    public boolean remover(int id) {
        return repositorioTarefas.removerTarefa(id);
    }
}
