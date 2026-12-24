package org.example.model

import spock.lang.Specification

import java.time.LocalDateTime

/**
 * @author Guilherme Lima Conte
 */

class MensagemTarefaSpec extends Specification {

    static final LocalDateTime TERMINO = LocalDateTime.of(2026, 12, 29, 18, 0)

    MensagemTarefa mensagem = new MensagemTarefa()

    private static Tarefa novaTarefa(String description) {
        new Tarefa("Certificado de curso", description, TERMINO, 5 as byte, new Categoria("Estudos"))
    }

    def "a mensagem traz o título do aviso e os seis campos da tarefa"() {
        given: "uma tarefa em TODO"
        def tarefa = novaTarefa("Entregar o certificado")
        tarefa.status = Tarefa.TarefaStatus.TODO

        when: "monta a mensagem de prazo"
        def texto = mensagem.montar(TipoAviso.PRAZO, tarefa)

        then: "o texto segue o modelo da spec"
        texto == """\
            Prazo vencendo

            Nome: Certificado de curso
            Descrição: Entregar o certificado
            Término: 29/12/2026 18:00
            Prioridade: 5
            Categoria: Estudos
            Status: TODO""".stripIndent()
    }

    def "o aviso #tipo começa com '#titulo'"() {
        expect: "a primeira linha identifica o aviso"
        mensagem.montar(tipo, novaTarefa("Entregar")).readLines().first() == titulo

        where:
        tipo                | titulo
        TipoAviso.CRIADA    | "Tarefa criada"
        TipoAviso.CONCLUIDA | "Tarefa concluída"
        TipoAviso.PRAZO     | "Prazo vencendo"
        TipoAviso.ATRASO    | "Tarefa atrasada"
    }

    def "texto maior que o limite do Telegram é cortado"() {
        given: "uma tarefa com descrição de 5000 caracteres"
        def tarefa = novaTarefa("a" * 5000)

        when: "monta a mensagem"
        def texto = mensagem.montar(TipoAviso.CRIADA, tarefa)

        then: "o texto fica com 4096 caracteres"
        texto.length() == 4096
        texto.startsWith("Tarefa criada")
    }
}
