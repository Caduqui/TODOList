package org.example.model;

/**
 * @author Guilherme Lima Conte
 */

public enum TipoAviso {
    CRIADA("Tarefa criada"),
    CONCLUIDA("Tarefa concluída"),
    PRAZO("Prazo vencendo"),
    ATRASO("Tarefa atrasada");

    private final String titulo;

    TipoAviso(String titulo) {
        this.titulo = titulo;
    }

    public String getTitulo() {
        return titulo;
    }
}
