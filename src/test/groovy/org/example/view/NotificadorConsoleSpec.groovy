package org.example.view

import org.example.model.Alarme
import org.example.model.Categoria
import org.example.model.Tarefa

import spock.lang.Specification

import java.time.LocalDateTime

/**
 * @author Guilherme Lima Conte
 */

class NotificadorConsoleSpec extends Specification {

    def "escrever o aviso do alarme na saída"() {
        given: "uma saída em memória, uma tarefa e um alarme de prioridade 1"
        def saida = new ByteArrayOutputStream()
        def notificador = new NotificadorConsole(new PrintStream(saida, true, "UTF-8"))
        def tarefa = new Tarefa("Pagar conta", "Conta de luz",
                LocalDateTime.of(2030, 1, 10, 18, 0), 3 as byte, new Categoria("Casa"))

        when: "notifica"
        notificador.notificar(tarefa, new Alarme(1))

        then: "o aviso traz a tarefa, a prioridade, o vencimento e a antecedência"
        saida.toString("UTF-8").readLines() == [
                "ALARME!!!",
                "Tarefa: Pagar conta",
                "Prioridade do alarme: 1",
                "Vencimento: 2030-01-10T18:00",
                "Antecedência: 2hr"
        ]
    }
}
