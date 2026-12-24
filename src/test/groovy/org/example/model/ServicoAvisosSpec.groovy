package org.example.model

import spock.lang.Specification

import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.concurrent.Executor

/**
 * @author Guilherme Lima Conte
 */

class ServicoAvisosSpec extends Specification {

    static final LocalDateTime SEGUNDA_9H = LocalDateTime.of(2030, 1, 7, 9, 0)
    static final LocalDateTime TERCA_18H = LocalDateTime.of(2030, 1, 8, 18, 0)

    static class RelogioAjustavel extends Clock {
        LocalDateTime agora = SEGUNDA_9H

        ZoneId getZone() { ZoneOffset.UTC }

        Clock withZone(ZoneId zona) { this }

        Instant instant() { agora.toInstant(ZoneOffset.UTC) }
    }

    static class FilaManual implements Executor {
        List<Runnable> envios = []

        void execute(Runnable envio) { envios << envio }

        void executarTudo() {
            def pendentes = envios
            envios = []
            pendentes*.run()
        }
    }

    RelogioAjustavel relogio = new RelogioAjustavel()
    FilaManual fila = new FilaManual()
    RepositorioTarefas repositorio = new RepositorioTarefas()
    List<String> enviadas = []
    List<String> falhas = []
    String motivoFalha = null
    Mensageiro mensageiro = { String texto ->
        if (motivoFalha) {
            throw new FalhaEnvioException(motivoFalha)
        }
        enviadas << texto
    }
    Agendador agendador = Mock()
    ServicoAvisos servico = new ServicoAvisos(
            repositorio, mensageiro, fila, agendador, { String motivo -> falhas << motivo }, relogio
    )

    private Tarefa cadastrar(LocalDateTime termino = TERCA_18H, String name = "Certificado") {
        def tarefa = new Tarefa(name, "Entregar", termino, 5 as byte, new Categoria("Estudos"))
        repositorio.adicionarTarefa(tarefa)
        tarefa
    }

    private void observar() {
        repositorio.adicionarObservador(servico)
    }

    private void editarTermino(Tarefa tarefa, LocalDateTime termino) {
        repositorio.editarTarefa(tarefa.id, tarefa.name, tarefa.description, termino, tarefa.priority, tarefa.category)
    }

    private void verificar() {
        servico.verificar()
        fila.executarTudo()
    }

    private List<String> titulos() {
        enviadas.collect { it.readLines().first() }
    }

    def "criar tarefa envia a mensagem com os dados dela"() {
        given: "o serviço inscrito no repositório"
        observar()

        when: "cria uma tarefa"
        def tarefa = cadastrar()
        fila.executarTudo()

        then: "sai uma mensagem de criação"
        enviadas == [new MensagemTarefa().montar(TipoAviso.CRIADA, tarefa)]
    }

    def "a mensagem de criação guarda os dados do momento em que a tarefa foi criada"() {
        given: "uma tarefa criada, com a mensagem ainda na fila"
        observar()
        def tarefa = cadastrar()

        when: "o status muda antes do envio"
        repositorio.atualizarStatus(tarefa.id, Tarefa.TarefaStatus.DOING)
        fila.executarTudo()

        then: "a mensagem mostra o status inicial"
        enviadas.size() == 1
        enviadas.first().endsWith("Status: BACKLOG")
    }

    def "mudar o status para #status envia #esperados"() {
        given: "uma tarefa cadastrada antes de inscrever o serviço"
        def tarefa = cadastrar()
        observar()

        when: "muda o status"
        repositorio.atualizarStatus(tarefa.id, status)
        fila.executarTudo()

        then: "só DONE gera mensagem"
        titulos() == esperados

        where:
        status                    | esperados
        Tarefa.TarefaStatus.TODO  | []
        Tarefa.TarefaStatus.DOING | []
        Tarefa.TarefaStatus.DONE  | ["Tarefa concluída"]
    }

    def "definir DONE em tarefa já concluída não envia de novo"() {
        given: "uma tarefa"
        def tarefa = cadastrar()
        observar()

        when: "define DONE duas vezes"
        2.times { repositorio.atualizarStatus(tarefa.id, Tarefa.TarefaStatus.DONE) }
        fila.executarTudo()

        then: "sai uma mensagem só, com o novo status"
        enviadas.size() == 1
        enviadas.first().endsWith("Status: DONE")
    }

    def "a verificação avisa só as tarefas com prazo próximo ou atrasadas"() {
        given: "uma tarefa para amanhã, uma vencida e uma distante"
        cadastrar(TERCA_18H, "Amanhã")
        cadastrar(SEGUNDA_9H.minusHours(1), "Vencida")
        cadastrar(TERCA_18H.plusDays(4), "Distante")

        when: "verifica"
        verificar()

        then: "saem os dois avisos"
        enviadas.collect { it.readLines()[0, 2] } as Set == [
                ["Prazo vencendo", "Nome: Amanhã"], ["Tarefa atrasada", "Nome: Vencida"]
        ] as Set
    }

    def "prazo e atraso saem uma vez cada por data de término"() {
        given: "uma tarefa para amanhã"
        cadastrar()

        when: "verifica duas vezes antes do término e duas depois"
        2.times { verificar() }
        relogio.agora = TERCA_18H
        2.times { verificar() }

        then: "sai um aviso de cada"
        titulos() == ["Prazo vencendo", "Tarefa atrasada"]
    }

    def "um aviso que ainda está na fila não entra de novo"() {
        given: "uma tarefa para amanhã"
        cadastrar()

        when: "verifica duas vezes sem a fila andar"
        2.times { servico.verificar() }

        then: "há um envio só na fila"
        fila.envios.size() == 1
    }

    def "mudar o término dá direito a novo aviso; mudar só o nome, não"() {
        given: "uma tarefa já avisada"
        def tarefa = cadastrar()
        verificar()

        when: "muda o nome e verifica"
        tarefa.name = "Outro nome"
        verificar()

        then: "não avisa de novo"
        enviadas.size() == 1

        when: "muda o término e verifica"
        editarTermino(tarefa, TERCA_18H.plusHours(1))
        verificar()

        then: "avisa de novo"
        titulos() == ["Prazo vencendo", "Prazo vencendo"]
    }

    def "tarefa #situacao antes da vez dela na fila não gera aviso de prazo"() {
        given: "um aviso de prazo na fila"
        def tarefa = cadastrar()
        servico.verificar()

        when: "a tarefa muda antes do envio"
        mudanca(repositorio, tarefa)
        fila.executarTudo()

        then: "o aviso não sai"
        enviadas.isEmpty()

        where:
        situacao    | mudanca
        "concluída" | { repo, alvo -> repo.atualizarStatus(alvo.id, Tarefa.TarefaStatus.DONE) }
        "removida"  | { repo, alvo -> repo.removerTarefa(alvo.id) }
        "adiada"    | { repo, alvo -> alvo.date = TERCA_18H.plusDays(7) }
    }

    def "tarefa reaberta recebe o aviso que não tinha saído"() {
        given: "uma tarefa concluída com o aviso ainda na fila"
        def tarefa = cadastrar()
        servico.verificar()
        tarefa.status = Tarefa.TarefaStatus.DONE
        fila.executarTudo()

        when: "ela volta para DOING"
        tarefa.status = Tarefa.TarefaStatus.DOING
        verificar()

        then: "o aviso sai"
        titulos() == ["Prazo vencendo"]
    }

    def "aviso de prazo que falhou é tentado de novo só após 15 minutos"() {
        given: "um envio recusado"
        cadastrar()
        motivoFalha = "HTTP 401"
        verificar()

        when: "o envio volta a funcionar e verifica após 1 minuto"
        motivoFalha = null
        relogio.agora = SEGUNDA_9H.plusMinutes(1)
        verificar()

        then: "a falha foi mostrada e não há nova tentativa"
        falhas == ["HTTP 401"]
        enviadas.isEmpty()

        when: "verifica após 15 minutos"
        relogio.agora = SEGUNDA_9H.plusMinutes(15)
        verificar()

        then: "o aviso sai"
        titulos() == ["Prazo vencendo"]
    }

    def "criação e conclusão que falharam não são tentadas de novo"() {
        given: "uma tarefa distante criada e concluída com o envio recusado"
        observar()
        motivoFalha = "sem conexão"
        def tarefa = cadastrar(TERCA_18H.plusDays(30))
        repositorio.atualizarStatus(tarefa.id, Tarefa.TarefaStatus.DONE)
        fila.executarTudo()

        when: "o envio volta a funcionar e verifica uma hora depois"
        motivoFalha = null
        relogio.agora = SEGUNDA_9H.plusHours(1)
        verificar()

        then: "as duas falhas foram mostradas e nada sai"
        falhas == ["sem conexão", "sem conexão"]
        enviadas.isEmpty()
    }

    def "iniciar verifica na hora e agenda a próxima verificação para 60 segundos"() {
        given: "uma tarefa para amanhã e outra para depois"
        cadastrar()
        def outra = cadastrar(TERCA_18H.plusDays(7), "Outra")
        Runnable proxima = null

        when: "inicia"
        servico.iniciar()
        fila.executarTudo()

        then: "o primeiro aviso sai e a próxima verificação fica agendada"
        1 * agendador.agendar(_, Duration.ofSeconds(60)) >> { Runnable acao, Duration espera -> proxima = acao }
        enviadas.size() == 1

        when: "a verificação agendada roda, com a outra tarefa vencida"
        outra.date = SEGUNDA_9H
        proxima.run()
        fila.executarTudo()

        then: "o novo aviso sai e a verificação se reagenda"
        1 * agendador.agendar(_, Duration.ofSeconds(60))
        titulos() == ["Prazo vencendo", "Tarefa atrasada"]
    }
}
