package org.example.controller;

import org.example.model.Alarme;
import org.example.model.RepositorioTarefas;
import org.example.model.ServicoAlarmes;
import org.example.model.Tarefa;

import java.util.Optional;

/**
 * @author Guilherme Lima Conte
 */

public class AlarmeController {
    private final RepositorioTarefas repositorioTarefas;
    private final ServicoAlarmes servicoAlarmes;

    public AlarmeController(RepositorioTarefas repositorioTarefas, ServicoAlarmes servicoAlarmes) {
        this.repositorioTarefas = repositorioTarefas;
        this.servicoAlarmes = servicoAlarmes;
    }

    public boolean adicionar(int idTarefa, int prioridade) {
        Optional<Tarefa> tarefa = repositorioTarefas.buscarTarefaPorId(idTarefa);
        if (tarefa.isEmpty()) {
            return false;
        }

        servicoAlarmes.adicionarAlarme(tarefa.get(), new Alarme(prioridade));
        return true;
    }
}
