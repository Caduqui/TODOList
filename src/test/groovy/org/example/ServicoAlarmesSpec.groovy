package org.example

import spock.lang.Specification

import java.time.Clock
import java.time.Duration
import java.time.LocalDateTime
import java.time.ZoneOffset

/**
 * @author Guilherme Lima Conte
 */

class ServicoAlarmesSpec extends Specification {

    static final LocalDateTime VENCIMENTO = LocalDateTime.of(2030, 1, 10, 18, 0)

    Agendador agendador = Mock()
    NotificadorAlarme notificador = Mock()

    private ServicoAlarmes servicoEm(LocalDateTime agora) {
        new ServicoAlarmes(agendador, notificador, Clock.fixed(agora.toInstant(ZoneOffset.UTC), ZoneOffset.UTC))
    }

    private static Tarefa tarefaEm(Tarefa.TarefaStatus status) {
        def tarefa = new Tarefa("Pagar conta", "Conta de luz", VENCIMENTO, 3 as byte, "Casa")
        tarefa.status = status
        tarefa
    }

    def "alarme com horário no futuro é agendado sem disparar"() {
        given: "uma tarefa em TODO e um alarme que toca daqui a 1 hora"
        def servico = servicoEm(VENCIMENTO.minusHours(3))
        def tarefa = tarefaEm(Tarefa.TarefaStatus.TODO)
        def alarme = new Alarme(1)

        when: "adiciona o alarme"
        servico.adicionarAlarme(tarefa, alarme)

        then: "ele fica na tarefa, agendado para daqui a 1 hora, sem avisar"
        1 * agendador.agendar(_, Duration.ofHours(1))
        0 * notificador._
        tarefa.alarmes == [alarme]
        !alarme.disparado
    }

    def "adicionar alarme às #agora.toLocalTime() numa tarefa em TODO que vence às 18h: avisos = #avisos"() {
        given: "uma tarefa em TODO e um alarme das 16h, que já passou"
        def servico = servicoEm(agora)
        def tarefa = tarefaEm(Tarefa.TarefaStatus.TODO)
        def alarme = new Alarme(1)

        when: "adiciona o alarme"
        servico.adicionarAlarme(tarefa, alarme)

        then: "avisa na hora só se ainda não venceu, e nada é agendado"
        avisos * notificador.notificar(tarefa, alarme)
        0 * agendador._
        alarme.disparado == (avisos == 1)

        where:
        agora                        | avisos
        VENCIMENTO.minusHours(2)     | 1
        VENCIMENTO.minusMinutes(1)   | 1
        VENCIMENTO                   | 0
    }

    def "alarme agendado chega na hora com a tarefa em #status: avisos = #avisos"() {
        given: "um alarme agendado, com a ação guardada para rodar no teste"
        Runnable disparo = null
        agendador.agendar(_, _) >> { Runnable acao, Duration espera -> disparo = acao }
        def tarefa = tarefaEm(Tarefa.TarefaStatus.TODO)
        def alarme = new Alarme(1)
        servicoEm(VENCIMENTO.minusHours(3)).adicionarAlarme(tarefa, alarme)
        tarefa.status = status

        when: "o agendador executa a ação"
        disparo.run()

        then: "só avisa e marca como disparado em TODO e DOING"
        avisos * notificador.notificar(tarefa, alarme)
        alarme.disparado == (avisos == 1)

        where:
        status                      | avisos
        Tarefa.TarefaStatus.BACKLOG | 0
        Tarefa.TarefaStatus.TODO    | 1
        Tarefa.TarefaStatus.DOING   | 1
        Tarefa.TarefaStatus.DONE    | 0
    }

    def "disparar pendentes avisa uma única vez"() {
        given: "uma tarefa em TODO com um alarme na janela de disparo"
        def servico = servicoEm(VENCIMENTO.minusHours(1))
        def tarefa = tarefaEm(Tarefa.TarefaStatus.TODO)
        def alarme = new Alarme(1)
        tarefa.adicionarAlarme(alarme)

        when: "dispara os pendentes duas vezes"
        servico.dispararPendentes(tarefa)
        servico.dispararPendentes(tarefa)

        then: "o segundo pedido não avisa de novo"
        1 * notificador.notificar(tarefa, alarme)
    }

    def "disparar pendentes ignora alarme fora da janela"() {
        given: "uma tarefa em TODO com um alarme que ainda não chegou na hora"
        def servico = servicoEm(VENCIMENTO.minusMinutes(121))
        def tarefa = tarefaEm(Tarefa.TarefaStatus.TODO)
        def alarme = new Alarme(1)
        tarefa.adicionarAlarme(alarme)

        when: "dispara os pendentes"
        servico.dispararPendentes(tarefa)

        then: "não avisa e o alarme continua pendente"
        0 * notificador._
        !alarme.disparado
    }
}
