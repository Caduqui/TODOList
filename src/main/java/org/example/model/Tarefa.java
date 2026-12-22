package org.example.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Guilherme Lima Conte
 */

public class Tarefa {
    public enum TarefaStatus {
        BACKLOG(false), TODO(true), DOING(true), DONE(false);

        private final boolean permiteAlarme;

        TarefaStatus(boolean permiteAlarme) {
            this.permiteAlarme = permiteAlarme;
        }

        public boolean permiteAlarme() {
            return permiteAlarme;
        }
    }

    public static final int PRIORIDADE_MINIMA = 1;
    public static final int PRIORIDADE_MAXIMA = 5;

    private static int proximoId = 1;
    private final int id;
    private String name;
    private String description;
    private LocalDateTime date;
    private byte priority;
    private String category;
    private TarefaStatus status;
    private final List<Alarme> alarmes;

    public Tarefa(String name, String description, LocalDateTime date, byte priority, String category) {
        validarPrioridade(priority);
        this.id = proximoId++;
        this.name = name;
        this.description = description;
        this.date = date;
        this.priority = priority;
        this.category = category;
        this.status = TarefaStatus.BACKLOG;
        this.alarmes = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public byte getPriority() {
        return priority;
    }

    public void setPriority(byte priority) {
        validarPrioridade(priority);
        this.priority = priority;
    }

    public static void validarPrioridade(int priority) {
        if (priority < PRIORIDADE_MINIMA || priority > PRIORIDADE_MAXIMA) {
            throw new IllegalArgumentException(
                    "Prioridade deve ser entre " + PRIORIDADE_MINIMA + " e " + PRIORIDADE_MAXIMA
            );
        }
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public TarefaStatus getStatus() {
        return status;
    }

    public void setStatus(TarefaStatus status) {
        this.status = status;
    }

    public void adicionarAlarme(Alarme alarme) {
        alarmes.add(alarme);
    }

    public List<Alarme> getAlarmes() {
        return new ArrayList<>(alarmes);
    }

    @Override
    public String toString() {
        return String.format("Id: %d\n Nome: %s\n Descrição: %s\n data: %s\n prioridade: %d\n categoria: %s\n Status: %s",
                id, name, description, date, priority, category, status);
    }
}


