package org.example.model;

import java.time.Duration;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * @author Guilherme Lima Conte
 */

public class FilaMensagens implements Executor {
    // O Telegram pede no máximo uma mensagem por segundo na mesma conversa.
    private static final Duration INTERVALO = Duration.ofMillis(1100);
    private static final Duration ESPERA_MAXIMA_AO_ENCERRAR = Duration.ofSeconds(5);

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Duration intervalo;
    private final Duration esperaMaxima;
    private volatile long proximoEnvioEmNanos = System.nanoTime();

    public FilaMensagens() {
        this(INTERVALO, ESPERA_MAXIMA_AO_ENCERRAR);
    }

    FilaMensagens(Duration intervalo, Duration esperaMaxima) {
        this.intervalo = intervalo;
        this.esperaMaxima = esperaMaxima;
    }

    @Override
    public void execute(Runnable envio) {
        executor.execute(() -> executarNaVez(envio));
    }

    public void encerrar() {
        executor.shutdown();
        try {
            executor.awaitTermination(esperaMaxima.toMillis(), TimeUnit.MILLISECONDS);
        } catch (InterruptedException erro) {
            Thread.currentThread().interrupt();
        } finally {
            executor.shutdownNow();
        }
    }

    private void executarNaVez(Runnable envio) {
        try {
            TimeUnit.NANOSECONDS.sleep(proximoEnvioEmNanos - System.nanoTime());
        } catch (InterruptedException encerrando) {
            Thread.currentThread().interrupt();
            return;
        }

        try {
            envio.run();
        } finally {
            proximoEnvioEmNanos = System.nanoTime() + intervalo.toNanos();
        }
    }
}
