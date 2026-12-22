package org.example.view

import org.example.controller.AlarmeController
import org.example.controller.CategoriaController
import org.example.controller.TarefaController
import org.example.model.Agendador
import org.example.model.Categoria
import org.example.model.NotificadorAlarme
import org.example.model.RepositorioCategorias
import org.example.model.RepositorioTarefas
import org.example.model.ServicoAlarmes
import org.example.model.Tarefa

import spock.lang.Specification

import java.time.Clock
import java.time.LocalDateTime
import java.time.ZoneOffset

/**
 * @author Guilherme Lima Conte
 */

class MenuTarefasSpec extends Specification {

    static final LocalDateTime VENCIMENTO = LocalDateTime.of(2030, 1, 10, 18, 0)
    static final Clock RELOGIO = Clock.fixed(VENCIMENTO.minusDays(5).toInstant(ZoneOffset.UTC), ZoneOffset.UTC)

    Agendador agendador = Mock()
    ServicoAlarmes servicoAlarmes = new ServicoAlarmes(agendador, Mock(NotificadorAlarme), RELOGIO)
    RepositorioTarefas repositorioTarefas = new RepositorioTarefas()
    RepositorioCategorias repositorioCategorias = new RepositorioCategorias()
    def saida = new ByteArrayOutputStream()

    private String executarCom(Object... linhas) {
        def saidaDoMenu = new PrintStream(saida, true, "UTF-8")
        def entrada = new EntradaConsole(new Scanner(linhas.join("\n") + "\n"), saidaDoMenu)
        new MenuTarefas(
                new TarefaController(repositorioTarefas),
                new AlarmeController(repositorioTarefas, servicoAlarmes),
                new CategoriaController(repositorioCategorias),
                entrada,
                saidaDoMenu
        ).executar()
        saida.toString("UTF-8")
    }

    private Tarefa tarefaCadastrada(String name = "Estudar", int priority = 3, String category = "Estudos") {
        def tarefa = new Tarefa(name, "Descrição de " + name, VENCIMENTO, priority as byte, new Categoria(category))
        repositorioTarefas.adicionarTarefa(tarefa)
        tarefa
    }

    def "mostrar as opções e sair"() {
        given: "a opção de sair digitada"

        when: "executa o menu"
        def texto = executarCom(10)

        then: "o menu aparece uma vez, com todas as opções em ordem"
        texto.readLines() == [
                "Escolha uma opção:",
                "1- Adicionar tarefa",
                "2- Listar tarefas",
                "3- Remover tarefa",
                "4- Filtrar por categoria",
                "5- Filtrar por prioridade",
                "6- Filtrar por status",
                "7- Atualizar status de uma tarefa",
                "8- Adicionar alarme",
                "9- Editar tarefa",
                "10- Sair"
        ]
    }

    def "o fim da entrada encerra o menu"() {
        given: "uma entrada que acaba sem a opção de sair"

        when: "executa o menu"
        executarCom(2)

        then: "o menu termina sem erro"
        noExceptionThrown()
    }

    def "adicionar tarefa"() {
        given: "os dados de uma tarefa digitados"

        when: "escolhe a opção 1"
        def texto = executarCom(1, "Estudar", "Ler SOLID", "10/01/2030 18:00", 5, "Estudos", 10)

        then: "a tarefa é cadastrada com esses dados"
        texto.contains("Tarefa adicionada!")
        with(repositorioTarefas.todasTarefas.first()) {
            name == "Estudar"
            description == "Ler SOLID"
            date == VENCIMENTO
            priority == 5
            category == new Categoria("Estudos")
        }
    }

    def "adicionar tarefas cadastra cada categoria uma vez e mantém o texto digitado"() {
        given: "duas tarefas com a mesma categoria, escrita de formas diferentes"

        when: "escolhe a opção 1 duas vezes e lista"
        def texto = executarCom(
                1, "Estudar", "Ler MVC", "10/01/2030 18:00", 5, "Estudos",
                1, "Revisar", "Reler MVC", "10/01/2030 18:00", 4, "estudos",
                2, 10
        )

        then: "há um só cadastro, e cada tarefa exibe o que foi digitado"
        repositorioCategorias.todasCategorias*.nome() == ["Estudos"]
        texto.contains(" categoria: Estudos")
        texto.contains(" categoria: estudos")
    }

    def "erro ao adicionar uma tarefa não cadastra a categoria"() {
        given: "uma tarefa com prioridade inválida"

        when: "escolhe a opção 1"
        executarCom(1, "Estudar", "Ler MVC", "10/01/2030 18:00", 9, "Estudos", 10)

        then: "nem a tarefa nem a categoria são cadastradas"
        repositorioTarefas.todasTarefas.isEmpty()
        repositorioCategorias.todasCategorias.isEmpty()
    }

    def "editar a categoria cadastra a nova, e remover a tarefa mantém o cadastro"() {
        given: "uma tarefa cadastrada"
        def tarefa = tarefaCadastrada()

        when: "troca a categoria e depois remove a tarefa"
        executarCom(9, tarefa.id, "", "", "", "", "Lazer", 3, tarefa.id, 10)

        then: "a categoria continua cadastrada"
        repositorioTarefas.todasTarefas.isEmpty()
        repositorioCategorias.todasCategorias*.nome() == ["Lazer"]
    }

    def "categoria vazia continua aceita"() {
        given: "os dados de uma tarefa sem categoria"

        when: "escolhe a opção 1"
        executarCom(1, "Estudar", "Ler MVC", "10/01/2030 18:00", 5, "", 10)

        then: "a tarefa é cadastrada"
        repositorioTarefas.todasTarefas*.category == [new Categoria("")]
    }

    def "a opção #opcao com #filtro lista só a tarefa que atende"() {
        given: "uma tarefa que atende ao filtro e outra que não"
        tarefaCadastrada("Atende", 5, "Casa").status = Tarefa.TarefaStatus.DOING
        tarefaCadastrada("Outra", 1, "Trabalho")

        when: "filtra"
        def texto = executarCom(opcao, filtro, 10)

        then: "só a primeira aparece"
        texto.contains("Nome: Atende")
        !texto.contains("Nome: Outra")

        where:
        opcao | filtro
        4     | "casa"
        5     | "5"
        6     | "doing"
    }

    def "listar sem tarefas"() {
        given: "nenhuma tarefa cadastrada"

        when: "escolhe a opção 2"
        def texto = executarCom(2, 10)

        then: "avisa que não há tarefas"
        texto.contains("Nenhuma tarefa encontrada")
    }

    def "remover tarefa"() {
        given: "uma tarefa cadastrada"
        def tarefa = tarefaCadastrada()

        when: "escolhe a opção 3 com o id dela"
        def texto = executarCom(3, tarefa.id, 10)

        then: "ela sai da lista"
        texto.contains("Tarefa removida!")
        repositorioTarefas.todasTarefas.isEmpty()
    }

    def "atualizar status"() {
        given: "uma tarefa cadastrada"
        def tarefa = tarefaCadastrada()

        when: "escolhe a opção 7 com o status doing"
        def texto = executarCom(7, tarefa.id, "doing", 10)

        then: "a tarefa muda de status"
        texto.contains("Status atualizado!")
        tarefa.status == Tarefa.TarefaStatus.DOING
    }

    def "adicionar alarme"() {
        given: "uma tarefa cadastrada"
        def tarefa = tarefaCadastrada()

        when: "escolhe a opção 8 com prioridade 4"
        def texto = executarCom(8, tarefa.id, 4, 10)

        then: "o alarme fica na tarefa e é agendado"
        1 * agendador.agendar(_, _)
        texto.contains("Alarme adicionado")
        tarefa.alarmes*.prioridade == [4]
    }

    def "editar só o nome mantém os outros campos"() {
        given: "uma tarefa cadastrada"
        def tarefa = tarefaCadastrada()

        when: "escolhe a opção 9, digita o nome e deixa o resto em branco"
        def texto = executarCom(9, tarefa.id, "Trabalhar", "", "", "", "", 10)

        then: "só o nome muda"
        texto.contains("Tarefa editada!")
        tarefa.name == "Trabalhar"
        tarefa.description == "Descrição de Estudar"
        tarefa.date == VENCIMENTO
        tarefa.priority == 3
        tarefa.category == new Categoria("Estudos")
    }

    def "a opção #opcao com id que não existe avisa"() {
        given: "nenhuma tarefa cadastrada"

        when: "escolhe a opção com um id desconhecido"
        def texto = executarCom(*([opcao, -1] + resto + [10]))

        then: "informa que a tarefa não foi encontrada"
        texto.contains("Tarefa não encontrada")

        where:
        opcao | resto
        3     | []
        7     | ["DONE"]
        8     | []
        9     | []
    }

    def "entrada inválida mostra a mensagem e o menu continua: #mensagem"() {
        given: "linhas com um valor inválido"

        when: "executa o menu"
        def texto = executarCom(*(linhas + [10]))

        then: "a mensagem aparece e o menu é mostrado de novo"
        texto.contains(mensagem)
        texto.count("Escolha uma opção:") == 2

        where:
        linhas                       | mensagem
        ["abc"]                      | "Erro: Valor inválido: digite um número inteiro."
        [42]                         | "Opção inválida"
        [1, "X", "Y", "data ruim"]   | "Erro: Data inválida: use o formato dd/MM/aaaa HH:mm."
        [5, 9]                       | "Erro: Prioridade deve ser entre 1 e 5"
        [6, "FEITO"]                 | "Erro: Status inválido: use BACKLOG, TODO, DOING, DONE."
    }
}
