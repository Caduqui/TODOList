package org.example.model

import spock.lang.Specification

import java.time.LocalDateTime

/**
 * @author Guilherme Lima Conte
 */

class RegraAvisoSpec extends Specification {

    static final LocalDateTime SEGUNDA = LocalDateTime.of(2030, 1, 7, 9, 0)
    static final LocalDateTime TERCA_18H = LocalDateTime.of(2030, 1, 8, 18, 0)

    RegraAviso regra = new RegraAviso()

    private static Tarefa novaTarefa(String name, LocalDateTime termino) {
        new Tarefa(name, "Descrição", termino, 3 as byte, new Categoria("Estudos"))
    }

    def "na semana do Sandubinha, só a tarefa que termina no dia seguinte pede aviso de prazo"() {
        given: "tarefas com término na terça, na quinta e no sábado"
        def tarefas = [
                novaTarefa("Certificado", TERCA_18H),
                novaTarefa("Projeto introdutório", TERCA_18H.plusDays(2)),
                novaTarefa("ZG-HERO Project", TERCA_18H.plusDays(4))
        ]

        when: "verifica às 09:00 de um dos dias, #dias dia(s) depois da segunda"
        def comPrazo = tarefas.findAll {
            regra.avisoDevido(it, SEGUNDA.plusDays(dias)) == Optional.of(TipoAviso.PRAZO)
        }

        then: "só a do dia seguinte pede aviso"
        comPrazo*.name == [esperada]

        where:
        dias | esperada
        0    | "Certificado"
        2    | "Projeto introdutório"
        4    | "ZG-HERO Project"
    }

    def "com término na terça às 18:00, em #agora o aviso devido é #esperado"() {
        given: "uma tarefa com término na terça às 18:00"
        def tarefa = novaTarefa("Certificado", TERCA_18H)

        when: "verifica o aviso devido"
        def aviso = regra.avisoDevido(tarefa, agora)

        then: "o aviso segue os limites da janela"
        aviso == Optional.ofNullable(esperado)

        where:
        agora                                | esperado
        LocalDateTime.of(2030, 1, 6, 23, 59) | null
        LocalDateTime.of(2030, 1, 7, 0, 0)   | TipoAviso.PRAZO
        LocalDateTime.of(2030, 1, 8, 17, 59) | TipoAviso.PRAZO
        LocalDateTime.of(2030, 1, 8, 18, 0)  | TipoAviso.ATRASO
    }

    def "tarefa em #status: prazo #prazo e atraso #atraso"() {
        given: "uma tarefa nesse status"
        def tarefa = novaTarefa("Certificado", TERCA_18H)
        tarefa.status = status

        expect: "só DONE não pede aviso"
        regra.avisoDevido(tarefa, TERCA_18H.minusHours(1)) == Optional.ofNullable(prazo)
        regra.avisoDevido(tarefa, TERCA_18H.plusHours(1)) == Optional.ofNullable(atraso)

        where:
        status                      | prazo           | atraso
        Tarefa.TarefaStatus.BACKLOG | TipoAviso.PRAZO | TipoAviso.ATRASO
        Tarefa.TarefaStatus.TODO    | TipoAviso.PRAZO | TipoAviso.ATRASO
        Tarefa.TarefaStatus.DOING   | TipoAviso.PRAZO | TipoAviso.ATRASO
        Tarefa.TarefaStatus.DONE    | null            | null
    }
}
