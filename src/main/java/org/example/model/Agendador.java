package org.example.model;

import java.time.Duration;

/**
 * @author Guilherme Lima Conte
 */

public interface Agendador {
    void agendar(Runnable acao, Duration espera);
}
