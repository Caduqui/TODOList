package org.example.model;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * @author Guilherme Lima Conte
 */

public class ServicoAlarmes implements ObservadorTarefas {
    private final Agendador agendador;
    private final NotificadorAlarme notificador;
    private final Clock relogio;

    public ServicoAlarmes(Agendador agendador, NotificadorAlarme notificador, Clock relogio) {
        this.agendador = agendador;
        this.notificador = notificador;
        this.relogio = relogio;
    }

    public void adicionarAlarme(Tarefa tarefa, Alarme alarme) {
        tarefa.adicionarAlarme(alarme);

        LocalDateTime agora = LocalDateTime.now(relogio);
        LocalDateTime horarioDisparo = alarme.calcularHorarioDisparo(tarefa.getDate());

        if (agora.isBefore(horarioDisparo)) {
            agendador.agendar(() -> dispararAlarme(tarefa, alarme), Duration.between(agora, horarioDisparo));
        } else if (estaNaJanelaDeDisparo(tarefa, alarme, agora)) {
            dispararAlarme(tarefa, alarme);
        }
    }

    @Override
    public void statusAlterado(Tarefa tarefa, Tarefa.TarefaStatus statusAnterior) {
        if (statusAnterior == Tarefa.TarefaStatus.BACKLOG) {
            dispararPendentes(tarefa);
        }
    }

    private void dispararPendentes(Tarefa tarefa) {
        LocalDateTime agora = LocalDateTime.now(relogio);

        for (Alarme alarme : tarefa.getAlarmes()) {
            if (estaNaJanelaDeDisparo(tarefa, alarme, agora)) {
                dispararAlarme(tarefa, alarme);
            }
        }
    }

    private void dispararAlarme(Tarefa tarefa, Alarme alarme) {
        if (!podeDisparar(tarefa, alarme)) {
            return;
        }

        notificador.notificar(tarefa, alarme);
        alarme.setDisparado(true);
    }

    private boolean podeDisparar(Tarefa tarefa, Alarme alarme) {
        return tarefa.getStatus().permiteAlarme() && !alarme.isDisparado();
    }

    private boolean estaNaJanelaDeDisparo(Tarefa tarefa, Alarme alarme, LocalDateTime agora) {
        LocalDateTime vencimento = tarefa.getDate();
        return !agora.isBefore(alarme.calcularHorarioDisparo(vencimento)) && agora.isBefore(vencimento);
    }
}
