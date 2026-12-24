package org.example.view

import spock.lang.Specification

/**
 * @author Guilherme Lima Conte
 */

class NotificadorFalhaConsoleSpec extends Specification {

    def "a falha de envio aparece com o motivo"() {
        given: "um notificador que escreve em memória"
        def saida = new ByteArrayOutputStream()
        def notificador = new NotificadorFalhaConsole(new PrintStream(saida, true, "UTF-8"))

        when: "um envio falha"
        notificador.notificar("HTTP 401")

        then: "o terminal mostra o motivo"
        saida.toString("UTF-8").trim() == "Não foi possível enviar a mensagem do Telegram: HTTP 401."
    }
}
