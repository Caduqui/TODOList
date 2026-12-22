package org.example.model;

/**
 * @author Guilherme Lima Conte
 */

public interface ObservadorTarefas {
    void statusAlterado(Tarefa tarefa, Tarefa.TarefaStatus statusAnterior);
}
