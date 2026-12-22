package org.example.controller

import org.example.model.Categoria
import org.example.model.RepositorioTarefas
import org.example.model.Tarefa
import spock.lang.Specification

import java.time.LocalDateTime

/**
 * @author Guilherme Lima Conte
 */

class TarefaControllerSpec extends Specification {

    static final LocalDateTime VENCIMENTO = LocalDateTime.of(2030, 1, 10, 18, 0)
    static final int ID_INEXISTENTE = -1

    RepositorioTarefas repositorioTarefas = new RepositorioTarefas()
    TarefaController controller = new TarefaController(repositorioTarefas)

    private Tarefa tarefaCadastrada(String name = "Estudar", int priority = 3, String category = "Estudos") {
        def tarefa = new Tarefa(name, "Descrição", VENCIMENTO, priority as byte, new Categoria(category))
        repositorioTarefas.adicionarTarefa(tarefa)
        tarefa
    }

    def "adicionar cria a tarefa com os dados recebidos"() {
        given: "nenhuma tarefa cadastrada"

        when: "adiciona uma tarefa"
        controller.adicionar("Estudar", "Ler MVC", VENCIMENTO, 5 as byte, new Categoria("Estudos"))

        then: "ela fica guardada com esses dados"
        repositorioTarefas.todasTarefas.size() == 1
        with(repositorioTarefas.todasTarefas.first()) {
            name == "Estudar"
            description == "Ler MVC"
            date == VENCIMENTO
            priority == 5
            category == new Categoria("Estudos")
        }
    }

    def "adicionar com prioridade inválida não guarda a tarefa"() {
        given: "nenhuma tarefa cadastrada"

        when: "adiciona com prioridade 6"
        controller.adicionar("Estudar", "Ler MVC", VENCIMENTO, 6 as byte, new Categoria("Estudos"))

        then: "o erro do model chega a quem chamou e nada é guardado"
        thrown(IllegalArgumentException)
        repositorioTarefas.todasTarefas.isEmpty()
    }

    def "listar devolve as tarefas da maior para a menor prioridade"() {
        given: "duas tarefas cadastradas"
        def baixa = tarefaCadastrada("Baixa", 1)
        def alta = tarefaCadastrada("Alta", 5)

        when: "lista"
        def tarefas = controller.listar()

        then: "a de maior prioridade vem primeiro"
        tarefas == [alta, baixa]
    }

    def "#filtro devolve só a tarefa que atende"() {
        given: "uma tarefa que atende ao filtro e outra que não"
        def atende = tarefaCadastrada("Atende", 5, "Casa")
        atende.status = Tarefa.TarefaStatus.DOING
        tarefaCadastrada("Outra", 1, "Trabalho")

        when: "filtra"
        def tarefas = controller."$filtro"(valor)

        then: "só a primeira é devolvida"
        tarefas == [atende]

        where:
        filtro                 | valor
        "filtrarPorCategoria"  | "casa"
        "filtrarPorPrioridade" | 5
        "filtrarPorStatus"     | Tarefa.TarefaStatus.DOING
    }

    def "buscar por id"() {
        given: "uma tarefa cadastrada"
        def tarefa = tarefaCadastrada()

        when: "busca pelo id dela e por um que não existe"
        def encontrada = controller.buscarPorId(tarefa.id)
        def inexistente = controller.buscarPorId(ID_INEXISTENTE)

        then: "só o primeiro devolve uma tarefa"
        encontrada.get() == tarefa
        inexistente.isEmpty()
    }

    def "editar troca os campos da tarefa"() {
        given: "uma tarefa cadastrada"
        def tarefa = tarefaCadastrada()

        when: "edita todos os campos"
        def editou = controller.editar(tarefa.id, "Correr", "No parque", VENCIMENTO.plusDays(1), 4 as byte, new Categoria("Saúde"))

        then: "a tarefa fica com os valores novos"
        editou
        tarefa.name == "Correr"
        tarefa.description == "No parque"
        tarefa.date == VENCIMENTO.plusDays(1)
        tarefa.priority == 4
        tarefa.category == new Categoria("Saúde")
    }

    def "atualizar status"() {
        given: "uma tarefa cadastrada"
        def tarefa = tarefaCadastrada()

        when: "muda o status para DOING"
        def atualizou = controller.atualizarStatus(tarefa.id, Tarefa.TarefaStatus.DOING)

        then: "a tarefa muda de status"
        atualizou
        tarefa.status == Tarefa.TarefaStatus.DOING
    }

    def "remover"() {
        given: "uma tarefa cadastrada"
        def tarefa = tarefaCadastrada()

        when: "remove pelo id"
        def removeu = controller.remover(tarefa.id)

        then: "ela sai da lista"
        removeu
        repositorioTarefas.todasTarefas.isEmpty()
    }

    def "id que não existe devolve false"() {
        given: "nenhuma tarefa cadastrada"

        when: "edita, atualiza o status e remove um id desconhecido"
        def resultados = [
                controller.editar(ID_INEXISTENTE, "Correr", "No parque", VENCIMENTO, 4 as byte, new Categoria("Saúde")),
                controller.atualizarStatus(ID_INEXISTENTE, Tarefa.TarefaStatus.DONE),
                controller.remover(ID_INEXISTENTE)
        ]

        then: "nenhuma operação encontra a tarefa"
        resultados == [false, false, false]
    }
}
