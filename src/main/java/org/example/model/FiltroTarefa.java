package org.example.model;

/**
 * @author Guilherme Lima Conte
 */

@FunctionalInterface
public interface FiltroTarefa {
    boolean aceita(Tarefa tarefa);

    static FiltroTarefa porCategoria(String category) {
        return tarefa -> tarefa.getCategory().equalsIgnoreCase(category);
    }

    static FiltroTarefa porPrioridade(int priority) {
        return tarefa -> tarefa.getPriority() == priority;
    }

    static FiltroTarefa porStatus(Tarefa.TarefaStatus status) {
        return tarefa -> tarefa.getStatus() == status;
    }
}
