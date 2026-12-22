package org.example.controller

import org.example.model.Agendador
import org.example.model.Categoria
import org.example.model.NotificadorAlarme
import org.example.model.RepositorioTarefas
import org.example.model.ServicoAlarmes
import org.example.model.Tarefa
import spock.lang.Specification

import java.time.Clock
import java.time.Duration
import java.time.LocalDateTime
import java.time.ZoneOffset

/**
 * @author Guilherme Lima Conte
 */

class AlarmeControllerSpec extends Specification {

    static final LocalDateTime VENCIMENTO = LocalDateTime.of(2030, 1, 10, 18, 0)
    static final Clock RELOGIO = Clock.fixed(VENCIMENTO.minusDays(5).toInstant(ZoneOffset.UTC), ZoneOffset.UTC)

    Agendador agendador = Mock()
    RepositorioTarefas repositorioTarefas = new RepositorioTarefas()
    AlarmeController controller = new AlarmeController(
            repositorioTarefas, new ServicoAlarmes(agendador, Mock(NotificadorAlarme), RELOGIO)
    )

    private Tarefa tarefaCadastrada() {
        def tarefa = new Tarefa("Estudar", "Ler MVC", VENCIMENTO, 3 as byte, new Categoria("Estudos"))
        repositorioTarefas.adicionarTarefa(tarefa)
        tarefa
    }

    def "adicionar guarda o alarme na tarefa e agenda o disparo"() {
        given: "uma tarefa que vence em 5 dias"
        def tarefa = tarefaCadastrada()

        when: "adiciona um alarme de prioridade 5, 24 horas antes"
        def adicionou = controller.adicionar(tarefa.id, 5)

        then: "o alarme fica na tarefa e é agendado para daqui a 4 dias"
        1 * agendador.agendar(_, Duration.ofDays(4))
        adicionou
        tarefa.alarmes*.prioridade == [5]
    }

    def "adicionar em tarefa que não existe devolve false"() {
        given: "nenhuma tarefa cadastrada"

        when: "adiciona um alarme a um id desconhecido"
        def adicionou = controller.adicionar(-1, 5)

        then: "nada é agendado"
        0 * agendador.agendar(_, _)
        !adicionou
    }

    def "adicionar com prioridade inválida não muda a tarefa"() {
        given: "uma tarefa sem alarmes"
        def tarefa = tarefaCadastrada()

        when: "adiciona um alarme de prioridade 6"
        controller.adicionar(tarefa.id, 6)

        then: "o erro do model chega a quem chamou e a tarefa continua sem alarmes"
        thrown(IllegalArgumentException)
        tarefa.alarmes.isEmpty()
    }
}
