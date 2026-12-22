package org.example.model

import spock.lang.Specification

import java.time.LocalDateTime

/**
 * @author Guilherme Lima Conte
 */

class FiltroTarefaSpec extends Specification {

    static final LocalDateTime VENCIMENTO = LocalDateTime.of(2030, 1, 10, 18, 0)

    Tarefa tarefa = new Tarefa("Estudar", "Ler sobre Strategy", VENCIMENTO, 3 as byte, new Categoria("Estudos"))

    def "por categoria #categoria numa tarefa de Estudos: aceita = #aceita"() {
        given: "o filtro da categoria"
        def filtro = FiltroTarefa.porCategoria(categoria)

        when: "avalia a tarefa"
        def resultado = filtro.aceita(tarefa)

        then: "só aceita a mesma categoria, ignorando maiúsculas e minúsculas"
        resultado == aceita

        where:
        categoria | aceita
        "Estudos" | true
        "ESTUDOS" | true
        "Casa"    | false
    }

    def "por prioridade #prioridade numa tarefa de prioridade 3: aceita = #aceita"() {
        given: "o filtro da prioridade"
        def filtro = FiltroTarefa.porPrioridade(prioridade)

        when: "avalia a tarefa"
        def resultado = filtro.aceita(tarefa)

        then: "só aceita a mesma prioridade"
        resultado == aceita

        where:
        prioridade | aceita
        2          | false
        3          | true
        4          | false
    }

    def "por status #status numa tarefa em DOING: aceita = #aceita"() {
        given: "uma tarefa em DOING e o filtro do status"
        tarefa.status = Tarefa.TarefaStatus.DOING
        def filtro = FiltroTarefa.porStatus(status)

        when: "avalia a tarefa"
        def resultado = filtro.aceita(tarefa)

        then: "só aceita o mesmo status"
        resultado == aceita

        where:
        status                    | aceita
        Tarefa.TarefaStatus.DOING | true
        Tarefa.TarefaStatus.TODO  | false
    }
}
