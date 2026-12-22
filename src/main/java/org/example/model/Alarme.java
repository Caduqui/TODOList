package org.example.model;

import java.time.LocalDateTime;

/**
 * @author Guilherme Lima Conte
 */

public class Alarme {
    public static final int PRIORIDADE_MINIMA = 1;
    public static final int PRIORIDADE_MAXIMA = 5;

    private final int prioridade;
    private boolean disparado;

    public Alarme(int prioridade) {
        if (prioridade < PRIORIDADE_MINIMA || prioridade > PRIORIDADE_MAXIMA) {
            throw new IllegalArgumentException(
                    "Prioridade do alarme deve ser entre " + PRIORIDADE_MINIMA + " e " + PRIORIDADE_MAXIMA
            );
        }

        this.prioridade = prioridade;
        this.disparado = false;
    }

    public int getPrioridade() {
        return prioridade;
    }

    public boolean isDisparado() {
        return disparado;
    }

    public void setDisparado(boolean disparado) {
        this.disparado = disparado;
    }

    public long getHorasAntecedencia() {
        return switch (prioridade) {
            case 1 -> 2;
            case 2 -> 4;
            case 3 -> 6;
            case 4 -> 12;
            case 5 -> 24;
            default -> throw new IllegalStateException(
                    "Prioridade inválida"
            );
        };
    }

    public LocalDateTime calcularHorarioDisparo(LocalDateTime vencimento) {
        return vencimento.minusHours(getHorasAntecedencia());
    }
}
