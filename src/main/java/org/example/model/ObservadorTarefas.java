package org.example.model;

/**
 * @author Guilherme Lima Conte
 */

public interface ObservadorTarefas {
    default void tarefaAdicionada(Tarefa tarefa) {
    }

    void statusAlterado(Tarefa tarefa, Tarefa.TarefaStatus statusAnterior);
}
