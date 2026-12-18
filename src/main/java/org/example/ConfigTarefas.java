package org.example;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author Guilherme Lima Conte
 */

public class ConfigTarefas {
    private final List<Tarefa> tarefas;
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    private final Clock relogio;

    public ConfigTarefas() {
        this(Clock.systemDefaultZone());
    }

    public ConfigTarefas(Clock relogio) {
        this.tarefas = new ArrayList<>();
        this.relogio = relogio;
    }

    public void adicionarTarefa(Tarefa tarefa) {
        tarefas.add(tarefa);
        ordenarPorPrioridade();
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
        boolean saiuDoBacklog = tarefa.getStatus() == Tarefa.TarefaStatus.BACKLOG
                && novoStatus != Tarefa.TarefaStatus.BACKLOG;
        tarefa.setStatus(novoStatus);

        if (saiuDoBacklog) {
            dispararAlarmesPendentes(tarefa);
        }
        return true;
    }

    public boolean editarTarefa(int id, String name, String description, LocalDateTime date, byte priority, String category) {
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

    public List<Tarefa> filtrarPorCategoria(String category) {
        return tarefas.stream().filter(tarefa -> tarefa.getCategory().equalsIgnoreCase(category)).collect(Collectors.toList());
    }

    public List<Tarefa> filtrarPorPrioridade(int priority) {
        return tarefas.stream().filter(tarefa -> tarefa.getPriority() == priority).collect(Collectors.toList());
    }

    public List<Tarefa> filtrarPorStatus(Tarefa.TarefaStatus status) {
        return tarefas.stream().filter(tarefa -> tarefa.getStatus() == status).collect(Collectors.toList());
    }

    public Optional<Tarefa> buscarTarefaPorId(int id) {
        return tarefas.stream().filter(tarefa -> tarefa.getId() == id).findFirst();
    }

    public void adicionarAlarme(Tarefa tarefa, Alarme alarme) {
        tarefa.adicionarAlarme(alarme);
        agendarAlarme(tarefa, alarme);
    }

    public void dispararAlarme(Tarefa tarefa, Alarme alarme) {
        if (!podeDisparar(tarefa, alarme)) {
            return;
        }

        exibirAviso(tarefa, alarme);
        alarme.setDisparado(true);
    }

    public void encerrar() {
        scheduler.shutdownNow();
    }

    private void ordenarPorPrioridade() {
        tarefas.sort(Comparator.comparing(Tarefa::getPriority).reversed());
    }

    private void agendarAlarme(Tarefa tarefa, Alarme alarme) {
        LocalDateTime agora = LocalDateTime.now(relogio);
        long esperaEmMilissegundos = Duration.between(agora, alarme.calcularHorarioDisparo(tarefa)).toMillis();

        if (esperaEmMilissegundos > 0) {
            scheduler.schedule(() -> dispararAlarme(tarefa, alarme), esperaEmMilissegundos, TimeUnit.MILLISECONDS);
        } else if (estaNaJanelaDeDisparo(tarefa, alarme, agora)) {
            dispararAlarme(tarefa, alarme);
        }
    }

    private void dispararAlarmesPendentes(Tarefa tarefa) {
        LocalDateTime agora = LocalDateTime.now(relogio);

        for (Alarme alarme : tarefa.getAlarmes()) {
            if (estaNaJanelaDeDisparo(tarefa, alarme, agora)) {
                dispararAlarme(tarefa, alarme);
            }
        }
    }

    private boolean estaNaJanelaDeDisparo(Tarefa tarefa, Alarme alarme, LocalDateTime agora) {
        return !agora.isBefore(alarme.calcularHorarioDisparo(tarefa)) && agora.isBefore(tarefa.getDate());
    }

    private boolean podeDisparar(Tarefa tarefa, Alarme alarme) {
        boolean statusPermiteAlarme = tarefa.getStatus() != Tarefa.TarefaStatus.BACKLOG
                && tarefa.getStatus() != Tarefa.TarefaStatus.DONE;
        return statusPermiteAlarme && !alarme.isDisparado();
    }

    private void exibirAviso(Tarefa tarefa, Alarme alarme) {
        System.out.println("ALARME!!!");
        System.out.println("Tarefa: " + tarefa.getName());
        System.out.println("Prioridade do alarme: " + alarme.getPrioridade());
        System.out.println("Vencimento: " + tarefa.getDate());
        System.out.println("Antecedência: " + alarme.getHorasAntecedencia() + "hr");
    }
}
