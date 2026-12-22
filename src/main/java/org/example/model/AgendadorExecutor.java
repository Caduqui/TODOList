package org.example.model;

import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * @author Guilherme Lima Conte
 */

public class AgendadorExecutor implements Agendador {
    private final ScheduledExecutorService executor = Executors.newScheduledThreadPool(1);

    @Override
    public void agendar(Runnable acao, Duration espera) {
        executor.schedule(acao, espera.toMillis(), TimeUnit.MILLISECONDS);
    }

    public void encerrar() {
        executor.shutdownNow();
    }
}
