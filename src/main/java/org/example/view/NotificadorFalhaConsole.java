package org.example.view;

import org.example.model.NotificadorFalha;

import java.io.PrintStream;

/**
 * @author Guilherme Lima Conte
 */

public class NotificadorFalhaConsole implements NotificadorFalha {
    private final PrintStream saida;

    public NotificadorFalhaConsole(PrintStream saida) {
        this.saida = saida;
    }

    @Override
    public void notificar(String motivo) {
        saida.println("Não foi possível enviar a mensagem do Telegram: " + motivo + ".");
    }
}
