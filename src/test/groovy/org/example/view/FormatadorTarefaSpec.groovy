package org.example.view

import org.example.model.Categoria
import org.example.model.Tarefa
import spock.lang.Specification

import java.time.LocalDateTime

/**
 * @author Guilherme Lima Conte
 */

class FormatadorTarefaSpec extends Specification {

    def "formatar mostra um campo por linha"() {
        given: "uma tarefa"
        def tarefa = new Tarefa("Pagar conta", "Conta de luz",
                LocalDateTime.of(2030, 1, 10, 18, 0), 3 as byte, new Categoria("Casa"))

        when: "formata"
        def texto = new FormatadorTarefa().formatar(tarefa)

        then: "todos os campos aparecem, na ordem exibida no terminal"
        texto.readLines() == [
                "Id: " + tarefa.id,
                " Nome: Pagar conta",
                " Descrição: Conta de luz",
                " data: 2030-01-10T18:00",
                " prioridade: 3",
                " categoria: Casa",
                " Status: BACKLOG"
        ]
    }
}
