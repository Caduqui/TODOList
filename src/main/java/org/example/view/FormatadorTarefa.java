package org.example.view;

import org.example.model.Tarefa;

/**
 * @author Guilherme Lima Conte
 */

public class FormatadorTarefa {
    public String formatar(Tarefa tarefa) {
        return String.format("Id: %d\n Nome: %s\n Descrição: %s\n data: %s\n prioridade: %d\n categoria: %s\n Status: %s",
                tarefa.getId(), tarefa.getName(), tarefa.getDescription(), tarefa.getDate(),
                tarefa.getPriority(), tarefa.getCategory().nome(), tarefa.getStatus());
    }
}
