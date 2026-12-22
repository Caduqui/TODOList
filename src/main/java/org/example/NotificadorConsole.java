package org.example;

import java.io.PrintStream;

/**
 * @author Guilherme Lima Conte
 */

public class NotificadorConsole implements NotificadorAlarme {
    private final PrintStream saida;

    public NotificadorConsole(PrintStream saida) {
        this.saida = saida;
    }

    @Override
    public void notificar(Tarefa tarefa, Alarme alarme) {
        saida.println("ALARME!!!");
        saida.println("Tarefa: " + tarefa.getName());
        saida.println("Prioridade do alarme: " + alarme.getPrioridade());
        saida.println("Vencimento: " + tarefa.getDate());
        saida.println("Antecedência: " + alarme.getHorasAntecedencia() + "hr");
    }
}
