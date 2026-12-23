package org.example.model;

import java.time.format.DateTimeFormatter;

/**
 * @author Guilherme Lima Conte
 */

public class MensagemTarefa {
    private static final int TAMANHO_MAXIMO_TELEGRAM = 4096;
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public String montar(TipoAviso tipo, Tarefa tarefa) {
        String texto = String.format(
                "%s\n\nNome: %s\nDescrição: %s\nTérmino: %s\nPrioridade: %d\nCategoria: %s\nStatus: %s",
                tipo.getTitulo(), tarefa.getName(), tarefa.getDescription(), tarefa.getDate().format(FORMATO_DATA),
                tarefa.getPriority(), tarefa.getCategory().nome(), tarefa.getStatus()
        );
        return texto.substring(0, Math.min(texto.length(), TAMANHO_MAXIMO_TELEGRAM));
    }
}
