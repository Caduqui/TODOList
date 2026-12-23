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
    // volatile: a verificação de prazos lê estes campos em outra thread.
    private volatile String name;
    private volatile String description;
    private volatile LocalDateTime date;
    private volatile byte priority;
    private volatile Categoria category;
    private volatile TarefaStatus status;
    private final List<Alarme> alarmes;

    public Tarefa(String name, String description, LocalDateTime date, byte priority, Categoria category) {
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

    public Categoria getCategory() {
        return category;
    }

    public void setCategory(Categoria category) {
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
}


