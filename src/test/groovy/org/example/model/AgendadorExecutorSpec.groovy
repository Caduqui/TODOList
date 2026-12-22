package org.example.model

import spock.lang.Specification

import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.TimeUnit

/**
 * @author Guilherme Lima Conte
 */

class AgendadorExecutorSpec extends Specification {

    AgendadorExecutor agendador = new AgendadorExecutor()

    def cleanup() {
        agendador.encerrar()
    }

    def "executar a ação depois da espera"() {
        given: "uma ação que avisa quando roda"
        def executou = new CountDownLatch(1)

        when: "agenda a ação para daqui a 10 milissegundos"
        agendador.agendar({ executou.countDown() }, Duration.ofMillis(10))

        then: "ela é executada"
        executou.await(5, TimeUnit.SECONDS)
    }

    def "encerrar sem ações agendadas"() {
        given: "um agendador sem ações"

        when: "encerra"
        agendador.encerrar()

        then: "nenhum erro é lançado"
        noExceptionThrown()
    }

    def "depois de encerrar, o agendador não aceita ação nova"() {
        given: "um agendador encerrado"
        agendador.encerrar()

        when: "tenta agendar uma ação"
        agendador.agendar({ }, Duration.ofHours(1))

        then: "o agendamento é recusado"
        thrown(RejectedExecutionException)
    }
}
