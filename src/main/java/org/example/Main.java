package org.example;

import java.time.Clock;
import java.util.Scanner;

/**
 * @author Guilherme Lima Conte
 */

public class Main {
    public static void main(String[] args) {
        AgendadorExecutor agendador = new AgendadorExecutor();
        ServicoAlarmes servicoAlarmes = new ServicoAlarmes(
                agendador, new NotificadorConsole(System.out), Clock.systemDefaultZone()
        );
        ConfigTarefas configTarefas = new ConfigTarefas();
        configTarefas.adicionarObservador(servicoAlarmes);
        EntradaConsole entrada = new EntradaConsole(new Scanner(System.in), System.out);

        new MenuTarefas(configTarefas, servicoAlarmes, entrada, System.out).executar();
        agendador.encerrar();
    }
}
