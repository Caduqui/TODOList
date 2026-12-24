package org.example.model

import spock.lang.Specification

import java.time.LocalDateTime
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/**
 * @author Guilherme Lima Conte
 */

class RepositorioTarefasSpec extends Specification {

    static final LocalDateTime VENCIMENTO = LocalDateTime.of(2030, 1, 10, 18, 0)

    RepositorioTarefas repositorioTarefas = new RepositorioTarefas()

    private static Tarefa novaTarefa(String name, int priority, String category) {
        new Tarefa(name, "Descrição de " + name, VENCIMENTO, priority as byte, new Categoria(category))
    }

    def "adicionar tarefa numa lista vazia"() {
        given: "uma lista vazia e uma tarefa"
        def tarefa = novaTarefa("Estudar", 3, "Estudos")

        when: "adiciona a tarefa"
        repositorioTarefas.adicionarTarefa(tarefa)

        then: "a lista passa a ter só essa tarefa"
        repositorioTarefas.todasTarefas == [tarefa]
    }

    def "adicionar tarefas fora de ordem deixa a lista ordenada por prioridade"() {
        given: "tarefas de prioridades 1, 5 e 3"
        def baixa = novaTarefa("Baixa", 1, "Casa")
        def alta = novaTarefa("Alta", 5, "Casa")
        def media = novaTarefa("Média", 3, "Casa")

        when: "adiciona nessa ordem"
        repositorioTarefas.adicionarTarefa(baixa)
        repositorioTarefas.adicionarTarefa(alta)
        repositorioTarefas.adicionarTarefa(media)

        then: "a lista fica em ordem decrescente de prioridade"
        repositorioTarefas.todasTarefas*.name == ["Alta", "Média", "Baixa"]
    }

    def "adicionar tarefa avisa todos os observadores, com a tarefa já na lista"() {
        given: "dois observadores inscritos"
        def primeiro = Mock(ObservadorTarefas)
        def segundo = Mock(ObservadorTarefas)
        repositorioTarefas.adicionarObservador(primeiro)
        repositorioTarefas.adicionarObservador(segundo)
        def tarefa = novaTarefa("Estudar", 3, "Estudos")

        when: "adiciona a tarefa"
        repositorioTarefas.adicionarTarefa(tarefa)

        then: "cada um é avisado uma vez"
        1 * primeiro.tarefaAdicionada(tarefa) >> { assert repositorioTarefas.todasTarefas == [tarefa] }
        1 * segundo.tarefaAdicionada(tarefa)
        0 * _
    }

    def "a lista pode ser lida por outra thread enquanto muda"() {
        given: "uma thread que lista as tarefas sem parar"
        def terminou = new AtomicBoolean()
        def leitura = CompletableFuture.runAsync {
            while (!terminou.get()) {
                repositorioTarefas.todasTarefas.each { it.name }
            }
        }

        when: "adiciona e remove tarefas ao mesmo tempo"
        500.times { numero ->
            def tarefa = novaTarefa("Tarefa $numero", 1 + numero % 5, "Casa")
            repositorioTarefas.adicionarTarefa(tarefa)
            if (numero % 2) {
                repositorioTarefas.removerTarefa(tarefa.id)
            }
        }
        terminou.set(true)
        leitura.get(10, TimeUnit.SECONDS)

        then: "a leitura não falha e a lista fica certa"
        noExceptionThrown()
        repositorioTarefas.todasTarefas.size() == 250
    }

    def "listar tarefas de uma lista vazia"() {
        given: "uma lista vazia"

        when: "lista as tarefas"
        def tarefas = repositorioTarefas.todasTarefas

        then: "devolve uma lista vazia"
        tarefas.isEmpty()
    }

    def "a lista de tarefas devolvida é uma cópia"() {
        given: "uma tarefa cadastrada"
        repositorioTarefas.adicionarTarefa(novaTarefa("Estudar", 3, "Estudos"))

        when: "altera a lista devolvida"
        repositorioTarefas.todasTarefas.clear()

        then: "as tarefas cadastradas não mudam"
        repositorioTarefas.todasTarefas.size() == 1
    }

    def "buscar tarefa pelo id"() {
        given: "uma tarefa cadastrada"
        def tarefa = novaTarefa("Estudar", 3, "Estudos")
        repositorioTarefas.adicionarTarefa(tarefa)

        when: "busca pelo id dela"
        def encontrada = repositorioTarefas.buscarTarefaPorId(tarefa.id)

        then: "devolve essa tarefa"
        encontrada.get().is(tarefa)
    }

    def "buscar tarefa por id que não existe"() {
        given: "uma tarefa cadastrada"
        repositorioTarefas.adicionarTarefa(novaTarefa("Estudar", 3, "Estudos"))

        when: "busca por um id que não existe"
        def encontrada = repositorioTarefas.buscarTarefaPorId(-1)

        then: "devolve um Optional vazio"
        encontrada.isEmpty()
    }

    def "filtrar devolve só as tarefas aceitas pelo filtro, na ordem da lista"() {
        given: "três tarefas e um filtro que recusa a de nome Média"
        repositorioTarefas.adicionarTarefa(novaTarefa("Baixa", 1, "Casa"))
        repositorioTarefas.adicionarTarefa(novaTarefa("Média", 3, "Casa"))
        repositorioTarefas.adicionarTarefa(novaTarefa("Alta", 5, "Casa"))
        FiltroTarefa filtro = { Tarefa tarefa -> tarefa.name != "Média" }

        when: "filtra"
        def filtradas = repositorioTarefas.filtrar(filtro)

        then: "devolve as outras duas, por prioridade decrescente"
        filtradas*.name == ["Alta", "Baixa"]
    }

    def "filtrar sem nenhuma tarefa aceita"() {
        given: "uma tarefa cadastrada e um filtro que recusa todas"
        repositorioTarefas.adicionarTarefa(novaTarefa("Estudar", 3, "Estudos"))
        FiltroTarefa filtro = { Tarefa tarefa -> false }

        when: "filtra"
        def filtradas = repositorioTarefas.filtrar(filtro)

        then: "devolve uma lista vazia"
        filtradas.isEmpty()
    }

    def "atualizar o status de uma tarefa"() {
        given: "uma tarefa em BACKLOG"
        def tarefa = novaTarefa("Estudar", 3, "Estudos")
        repositorioTarefas.adicionarTarefa(tarefa)

        when: "atualiza o status para TODO"
        def atualizou = repositorioTarefas.atualizarStatus(tarefa.id, Tarefa.TarefaStatus.TODO)

        then: "devolve true e a tarefa fica em TODO"
        atualizou
        tarefa.status == Tarefa.TarefaStatus.TODO
    }

    def "atualizar o status de um id que não existe"() {
        given: "uma tarefa cadastrada"
        repositorioTarefas.adicionarTarefa(novaTarefa("Estudar", 3, "Estudos"))

        when: "atualiza o status de um id que não existe"
        def atualizou = repositorioTarefas.atualizarStatus(-1, Tarefa.TarefaStatus.DONE)

        then: "devolve false"
        !atualizou
    }

    def "mudar o status avisa todos os observadores"() {
        given: "uma tarefa em BACKLOG e dois observadores inscritos"
        def tarefa = novaTarefa("Estudar", 3, "Estudos")
        repositorioTarefas.adicionarTarefa(tarefa)
        def primeiro = Mock(ObservadorTarefas)
        def segundo = Mock(ObservadorTarefas)
        repositorioTarefas.adicionarObservador(primeiro)
        repositorioTarefas.adicionarObservador(segundo)

        when: "atualiza o status para TODO"
        repositorioTarefas.atualizarStatus(tarefa.id, Tarefa.TarefaStatus.TODO)

        then: "o primeiro recebe a tarefa já em TODO e o status anterior"
        1 * primeiro.statusAlterado({ it.is(tarefa) && it.status == Tarefa.TarefaStatus.TODO }, Tarefa.TarefaStatus.BACKLOG)

        then: "o segundo é avisado depois dele"
        1 * segundo.statusAlterado(tarefa, Tarefa.TarefaStatus.BACKLOG)
    }

    def "atualizar para o mesmo status não avisa os observadores"() {
        given: "uma tarefa em BACKLOG e um observador inscrito"
        def tarefa = novaTarefa("Estudar", 3, "Estudos")
        repositorioTarefas.adicionarTarefa(tarefa)
        def observador = Mock(ObservadorTarefas)
        repositorioTarefas.adicionarObservador(observador)

        when: "atualiza o status para BACKLOG"
        def atualizou = repositorioTarefas.atualizarStatus(tarefa.id, Tarefa.TarefaStatus.BACKLOG)

        then: "devolve true, sem avisar"
        atualizou
        0 * observador._
    }

    def "atualizar o status de um id que não existe não avisa os observadores"() {
        given: "um observador inscrito"
        def observador = Mock(ObservadorTarefas)
        repositorioTarefas.adicionarObservador(observador)

        when: "atualiza o status de um id que não existe"
        repositorioTarefas.atualizarStatus(-1, Tarefa.TarefaStatus.DONE)

        then: "não avisa"
        0 * observador._
    }

    def "editar todos os campos de uma tarefa"() {
        given: "uma tarefa cadastrada e um vencimento novo"
        def tarefa = novaTarefa("Estudar", 3, "Estudos")
        repositorioTarefas.adicionarTarefa(tarefa)
        def novoVencimento = LocalDateTime.of(2031, 2, 1, 9, 30)

        when: "edita todos os campos"
        def editou = repositorioTarefas.editarTarefa(tarefa.id, "Trabalhar", "Fechar a sprint",
                novoVencimento, 4 as byte, new Categoria("Trabalho"))

        then: "devolve true e a tarefa fica com os valores novos"
        editou
        tarefa.name == "Trabalhar"
        tarefa.description == "Fechar a sprint"
        tarefa.date == novoVencimento
        tarefa.priority == 4
        tarefa.category == new Categoria("Trabalho")
    }

    def "editar uma tarefa mantém o id, o status e os alarmes"() {
        given: "uma tarefa em DOING com alarme"
        def tarefa = novaTarefa("Estudar", 3, "Estudos")
        repositorioTarefas.adicionarTarefa(tarefa)
        repositorioTarefas.atualizarStatus(tarefa.id, Tarefa.TarefaStatus.DOING)
        def alarme = new Alarme(5)
        tarefa.adicionarAlarme(alarme)
        def id = tarefa.id

        when: "edita a tarefa"
        repositorioTarefas.editarTarefa(id, "Estudar mais", "Outra descrição",
                VENCIMENTO.plusDays(1), 2 as byte, new Categoria("Estudos"))

        then: "o id, o status e os alarmes continuam os mesmos"
        tarefa.id == id
        tarefa.status == Tarefa.TarefaStatus.DOING
        tarefa.alarmes == [alarme]
    }

    def "editar a prioridade reordena a lista"() {
        given: "tarefas de prioridades 4 e 1"
        def alta = novaTarefa("Alta", 4, "Casa")
        def baixa = novaTarefa("Baixa", 1, "Casa")
        repositorioTarefas.adicionarTarefa(alta)
        repositorioTarefas.adicionarTarefa(baixa)

        when: "a de prioridade 1 passa a 5"
        repositorioTarefas.editarTarefa(baixa.id, "Baixa", baixa.description,
                baixa.date, 5 as byte, new Categoria("Casa"))

        then: "ela vai para o início da lista"
        repositorioTarefas.todasTarefas*.name == ["Baixa", "Alta"]
    }

    def "editar um id que não existe"() {
        given: "uma tarefa cadastrada"
        def tarefa = novaTarefa("Estudar", 3, "Estudos")
        repositorioTarefas.adicionarTarefa(tarefa)

        when: "edita um id que não existe"
        def editou = repositorioTarefas.editarTarefa(-1, "Outro", "Outra", VENCIMENTO, 1 as byte, new Categoria("Outra"))

        then: "devolve false e nenhuma tarefa muda"
        !editou
        tarefa.name == "Estudar"
    }

    def "editar com prioridade inválida não altera nenhum campo"() {
        given: "uma tarefa cadastrada"
        def tarefa = novaTarefa("Estudar", 3, "Estudos")
        repositorioTarefas.adicionarTarefa(tarefa)

        when: "edita com prioridade 6"
        repositorioTarefas.editarTarefa(tarefa.id, "Trabalhar", "Fechar a sprint",
                VENCIMENTO.plusDays(1), 6 as byte, new Categoria("Trabalho"))

        then: "lança IllegalArgumentException e nenhum campo muda"
        thrown(IllegalArgumentException)
        tarefa.name == "Estudar"
        tarefa.description == "Descrição de Estudar"
        tarefa.date == VENCIMENTO
        tarefa.priority == 3
        tarefa.category == new Categoria("Estudos")
    }

    def "editar o vencimento não rearma alarme já disparado"() {
        given: "uma tarefa com alarme já disparado"
        def tarefa = novaTarefa("Estudar", 3, "Estudos")
        repositorioTarefas.adicionarTarefa(tarefa)
        def alarme = new Alarme(1)
        alarme.disparado = true
        tarefa.adicionarAlarme(alarme)

        when: "edita o vencimento"
        repositorioTarefas.editarTarefa(tarefa.id, "Estudar", tarefa.description,
                VENCIMENTO.plusDays(7), 3 as byte, new Categoria("Estudos"))

        then: "o alarme continua disparado"
        alarme.disparado
    }

    def "remover tarefa pelo id"() {
        given: "duas tarefas cadastradas"
        def fica = novaTarefa("Fica", 3, "Casa")
        def sai = novaTarefa("Sai", 2, "Casa")
        repositorioTarefas.adicionarTarefa(fica)
        repositorioTarefas.adicionarTarefa(sai)

        when: "remove uma pelo id"
        def removeu = repositorioTarefas.removerTarefa(sai.id)

        then: "devolve true e só a outra continua na lista"
        removeu
        repositorioTarefas.todasTarefas == [fica]
    }

    def "remover tarefa por id que não existe"() {
        given: "uma tarefa cadastrada"
        def tarefa = novaTarefa("Estudar", 3, "Estudos")
        repositorioTarefas.adicionarTarefa(tarefa)

        when: "remove um id que não existe"
        def removeu = repositorioTarefas.removerTarefa(-1)

        then: "devolve false e a lista não muda"
        !removeu
        repositorioTarefas.todasTarefas == [tarefa]
    }
}
