package org.example;

import org.example.controller.AlarmeController;
import org.example.controller.CategoriaController;
import org.example.controller.TarefaController;
import org.example.model.AgendadorExecutor;
import org.example.model.RepositorioCategorias;
import org.example.model.RepositorioTarefas;
import org.example.model.ServicoAlarmes;
import org.example.view.EntradaConsole;
import org.example.view.MenuTarefas;
import org.example.view.NotificadorConsole;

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
        RepositorioTarefas repositorioTarefas = new RepositorioTarefas();
        repositorioTarefas.adicionarObservador(servicoAlarmes);
        EntradaConsole entrada = new EntradaConsole(new Scanner(System.in), System.out);

        TarefaController tarefaController = new TarefaController(repositorioTarefas);
        AlarmeController alarmeController = new AlarmeController(repositorioTarefas, servicoAlarmes);
        CategoriaController categoriaController = new CategoriaController(new RepositorioCategorias());

        new MenuTarefas(tarefaController, alarmeController, categoriaController, entrada, System.out).executar();
        agendador.encerrar();
    }
}
