package org.example.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/**
 * @author Guilherme Lima Conte
 */

public class RepositorioTarefas {
    private final List<Tarefa> tarefas;
    private final List<ObservadorTarefas> observadores;

    public RepositorioTarefas() {
        // A verificação de prazos lê a lista em outra thread enquanto o menu a altera.
        this.tarefas = new CopyOnWriteArrayList<>();
        this.observadores = new ArrayList<>();
    }

    public void adicionarObservador(ObservadorTarefas observador) {
        observadores.add(observador);
    }

    public void adicionarTarefa(Tarefa tarefa) {
        tarefas.add(tarefa);
        ordenarPorPrioridade();
        observadores.forEach(observador -> observador.tarefaAdicionada(tarefa));
    }

    public boolean removerTarefa(int id) {
        return tarefas.removeIf(tarefa -> tarefa.getId() == id);
    }

    public boolean atualizarStatus(int id, Tarefa.TarefaStatus novoStatus) {
        Optional<Tarefa> tarefaEncontrada = buscarTarefaPorId(id);
        if (tarefaEncontrada.isEmpty()) {
            return false;
        }

        Tarefa tarefa = tarefaEncontrada.get();
        Tarefa.TarefaStatus statusAnterior = tarefa.getStatus();
        tarefa.setStatus(novoStatus);

        if (statusAnterior != novoStatus) {
            observadores.forEach(observador -> observador.statusAlterado(tarefa, statusAnterior));
        }
        return true;
    }

    public boolean editarTarefa(int id, String name, String description, LocalDateTime date, byte priority, Categoria category) {
        Optional<Tarefa> tarefaEncontrada = buscarTarefaPorId(id);
        if (tarefaEncontrada.isEmpty()) {
            return false;
        }

        Tarefa tarefa = tarefaEncontrada.get();
        tarefa.setPriority(priority);
        tarefa.setName(name);
        tarefa.setDescription(description);
        tarefa.setDate(date);
        tarefa.setCategory(category);
        ordenarPorPrioridade();
        return true;
    }

    public List<Tarefa> getTodasTarefas() {
        return new ArrayList<>(tarefas);
    }

    public List<Tarefa> filtrar(FiltroTarefa filtro) {
        return tarefas.stream().filter(filtro::aceita).collect(Collectors.toList());
    }

    public Optional<Tarefa> buscarTarefaPorId(int id) {
        return tarefas.stream().filter(tarefa -> tarefa.getId() == id).findFirst();
    }

    private void ordenarPorPrioridade() {
        tarefas.sort(Comparator.comparing(Tarefa::getPriority).reversed());
    }
}
