package org.example.model

import spock.lang.Specification

import java.time.Duration
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * @author Guilherme Lima Conte
 */

class FilaMensagensSpec extends Specification {

    static final Duration INTERVALO = Duration.ofMillis(100)
    static final Duration ESPERA_LONGA = Duration.ofSeconds(10)

    List<String> executados = new CopyOnWriteArrayList<>()
    FilaMensagens fila = new FilaMensagens(INTERVALO, ESPERA_LONGA)

    def cleanup() {
        fila.encerrar()
    }

    private static Duration medir(Closure acao) {
        def inicio = System.nanoTime()
        acao()
        Duration.ofNanos(System.nanoTime() - inicio)
    }

    def "os envios saem na ordem em que entraram"() {
        given: "três envios na fila"
        ["a", "b", "c"].each { nome -> fila.execute { executados << nome } }

        when: "encerra, esperando a fila terminar"
        fila.encerrar()

        then: "todos saíram, na ordem"
        executados == ["a", "b", "c"]
    }

    def "entre dois envios há o intervalo mínimo"() {
        given: "dois envios que anotam a hora"
        def horarios = new CopyOnWriteArrayList<Long>()
        2.times { fila.execute { horarios << System.nanoTime() } }

        when: "espera a fila terminar"
        fila.encerrar()

        then: "o segundo respeitou o intervalo"
        Duration.ofNanos(horarios[1] - horarios[0]) >= INTERVALO
    }

    def "quem enfileira não espera o envio"() {
        given: "um envio que só termina quando liberado"
        def liberar = new CountDownLatch(1)

        when: "enfileira"
        fila.execute {
            liberar.await()
            executados << "enviado"
        }
        def enviadosAoVoltar = executados.size()
        liberar.countDown()
        fila.encerrar()

        then: "a chamada voltou antes do envio, que saiu depois"
        enviadosAoVoltar == 0
        executados == ["enviado"]
    }

    def "um envio com erro inesperado não para a fila"() {
        given: "um envio que falha e outro normal"
        fila.execute { throw new IllegalStateException("erro proposital do teste") }
        fila.execute { executados << "seguinte" }

        when: "espera a fila terminar"
        fila.encerrar()

        then: "o seguinte saiu"
        executados == ["seguinte"]
    }

    def "encerrar com a fila vazia é imediato, mesmo logo após um envio"() {
        given: "uma fila de intervalo longo que acabou de enviar"
        def filaLenta = new FilaMensagens(ESPERA_LONGA, ESPERA_LONGA)
        def enviou = new CountDownLatch(1)
        filaLenta.execute { enviou.countDown() }
        enviou.await(5, TimeUnit.SECONDS)

        when: "encerra"
        def duracao = medir { filaLenta.encerrar() }

        then: "não espera o intervalo"
        duracao < Duration.ofSeconds(2)
    }

    def "encerrar interrompe o envio que passa da espera máxima e descarta o resto"() {
        given: "um envio que não termina e outro atrás dele"
        def filaPresa = new FilaMensagens(INTERVALO, Duration.ofMillis(200))
        def interrompido = new CountDownLatch(1)
        filaPresa.execute {
            try {
                new CountDownLatch(1).await()
            } catch (InterruptedException ignored) {
                interrompido.countDown()
            }
        }
        filaPresa.execute { executados << "descartado" }

        when: "encerra"
        def duracao = medir { filaPresa.encerrar() }

        then: "desiste depois da espera máxima"
        duracao >= Duration.ofMillis(200)
        duracao < Duration.ofSeconds(5)
        interrompido.await(5, TimeUnit.SECONDS)
        executados.isEmpty()
    }
}
