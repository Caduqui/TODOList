package org.example.view;

import org.example.model.Tarefa;

import java.io.PrintStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Scanner;
import java.util.stream.Collectors;

/**
 * @author Guilherme Lima Conte
 */

public class EntradaConsole {
    private static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final String STATUS_DISPONIVEIS = Arrays.stream(Tarefa.TarefaStatus.values())
            .map(Enum::name)
            .collect(Collectors.joining(", "));

    private final Scanner scanner;
    private final PrintStream saida;

    public EntradaConsole(Scanner scanner, PrintStream saida) {
        this.scanner = scanner;
        this.saida = saida;
    }

    public String lerLinha() {
        return scanner.nextLine();
    }

    public String lerTexto(String rotulo) {
        saida.print(rotulo);
        return lerLinha();
    }

    public int lerInteiro(String rotulo) {
        return Integer.parseInt(lerTexto(rotulo));
    }

    public LocalDateTime lerData(String rotulo) {
        return converterData(lerTexto(rotulo));
    }

    public byte lerPrioridade(String rotulo) {
        return converterPrioridade(lerTexto(rotulo));
    }

    public Tarefa.TarefaStatus lerStatus(String rotulo) {
        String status = lerTexto(rotulo + " (" + STATUS_DISPONIVEIS + "): ").toUpperCase();

        try {
            return Tarefa.TarefaStatus.valueOf(status);
        } catch (IllegalArgumentException erro) {
            throw new IllegalArgumentException("Status inválido: use " + STATUS_DISPONIVEIS + ".");
        }
    }

    public String lerTextoOuManter(String rotulo, String valorAtual) {
        String entrada = lerTexto(rotulo + " [" + valorAtual + "]: ");
        return entrada.isBlank() ? valorAtual : entrada;
    }

    public LocalDateTime lerDataOuManter(String rotulo, LocalDateTime valorAtual) {
        return converterData(lerTextoOuManter(rotulo, valorAtual.format(FORMATO_DATA_HORA)));
    }

    public byte lerPrioridadeOuManter(String rotulo, byte valorAtual) {
        return converterPrioridade(lerTextoOuManter(rotulo, String.valueOf(valorAtual)));
    }

    private LocalDateTime converterData(String texto) {
        return LocalDateTime.parse(texto, FORMATO_DATA_HORA);
    }

    private byte converterPrioridade(String texto) {
        int prioridade = Integer.parseInt(texto);
        Tarefa.validarPrioridade(prioridade);
        return (byte) prioridade;
    }
}
