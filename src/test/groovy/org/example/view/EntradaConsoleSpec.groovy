package org.example.view

import org.example.model.Tarefa

import spock.lang.Specification

import java.time.LocalDateTime
import java.time.format.DateTimeParseException

/**
 * @author Guilherme Lima Conte
 */

class EntradaConsoleSpec extends Specification {

    static final LocalDateTime VENCIMENTO = LocalDateTime.of(2030, 1, 10, 18, 0)

    def saida = new ByteArrayOutputStream()

    private EntradaConsole entradaCom(String texto) {
        new EntradaConsole(new Scanner(texto + "\n"), new PrintStream(saida, true, "UTF-8"))
    }

    def "ler texto mostra o rótulo e devolve a linha"() {
        given: "uma linha digitada"
        def entrada = entradaCom("Estudar")

        when: "lê o texto"
        def texto = entrada.lerTexto("Nome: ")

        then: "devolve a linha e o rótulo aparece na saída"
        texto == "Estudar"
        saida.toString("UTF-8") == "Nome: "
    }

    def "ler data no formato dd/MM/yyyy HH:mm"() {
        given: "uma data digitada"
        def entrada = entradaCom("10/01/2030 18:00")

        when: "lê a data"
        def data = entrada.lerData("Data: ")

        then: "devolve a data convertida"
        data == VENCIMENTO
    }

    def "ler #tipo inválido lança #erro.simpleName"() {
        given: "um valor inválido digitado"
        def entrada = entradaCom(digitado)

        when: "lê o valor"
        entrada."$metodo"("Valor: ")

        then: "lança o erro do tipo"
        thrown(erro)

        where:
        tipo         | metodo          | digitado     || erro
        "inteiro"    | "lerInteiro"    | "abc"        || NumberFormatException
        "data"       | "lerData"       | "2030-01-10" || DateTimeParseException
        "prioridade" | "lerPrioridade" | "6"          || IllegalArgumentException
    }

    def "ler status ignorando maiúsculas e minúsculas"() {
        given: "um status digitado em minúsculas"
        def entrada = entradaCom("doing")

        when: "lê o status"
        def status = entrada.lerStatus("Novo status")

        then: "devolve o status e o rótulo lista os disponíveis"
        status == Tarefa.TarefaStatus.DOING
        saida.toString("UTF-8") == "Novo status (BACKLOG, TODO, DOING, DONE): "
    }

    def "ler status que não existe"() {
        given: "um status desconhecido digitado"
        def entrada = entradaCom("FEITO")

        when: "lê o status"
        entrada.lerStatus("Novo status")

        then: "a mensagem lista os status aceitos"
        def erro = thrown(IllegalArgumentException)
        erro.message == "Status inválido: use BACKLOG, TODO, DOING, DONE."
    }

    def "deixar em branco mantém o valor atual"() {
        given: "três linhas em branco"
        def entrada = entradaCom("\n\n")

        when: "lê um texto, uma data e uma prioridade com valor atual"
        def texto = entrada.lerTextoOuManter("Nome", "Estudar")
        def data = entrada.lerDataOuManter("Data", VENCIMENTO)
        def prioridade = entrada.lerPrioridadeOuManter("Prioridade", 3 as byte)

        then: "devolve os valores atuais, mostrados entre colchetes"
        texto == "Estudar"
        data == VENCIMENTO
        prioridade == 3 as byte
        saida.toString("UTF-8") == "Nome [Estudar]: Data [10/01/2030 18:00]: Prioridade [3]: "
    }

    def "digitar um valor substitui o atual"() {
        given: "valores novos digitados"
        def entrada = entradaCom("Trabalhar\n01/02/2031 09:30\n5")

        when: "lê um texto, uma data e uma prioridade com valor atual"
        def texto = entrada.lerTextoOuManter("Nome", "Estudar")
        def data = entrada.lerDataOuManter("Data", VENCIMENTO)
        def prioridade = entrada.lerPrioridadeOuManter("Prioridade", 3 as byte)

        then: "devolve os valores digitados"
        texto == "Trabalhar"
        data == LocalDateTime.of(2031, 2, 1, 9, 30)
        prioridade == 5 as byte
    }
}
