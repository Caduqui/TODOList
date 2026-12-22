package org.example.controller

import org.example.model.Categoria
import org.example.model.RepositorioCategorias
import spock.lang.Specification

/**
 * @author Guilherme Lima Conte
 */

class CategoriaControllerSpec extends Specification {

    CategoriaController controller = new CategoriaController(new RepositorioCategorias())

    def "cadastrar devolve a categoria e a inclui na lista"() {
        given: "nenhuma categoria cadastrada"

        when: "cadastra Estudos"
        def categoria = controller.cadastrar("Estudos")

        then: "ela é devolvida e aparece na lista"
        categoria == new Categoria("Estudos")
        controller.listar() == [categoria]
    }

    def "cadastrar um nome repetido em outra caixa mantém o texto digitado"() {
        given: "a categoria Estudos cadastrada"
        controller.cadastrar("Estudos")

        when: "cadastra estudos, em minúsculas"
        def categoria = controller.cadastrar("estudos")

        then: "devolve o que foi digitado, sem um segundo cadastro"
        categoria.nome() == "estudos"
        controller.listar()*.nome() == ["Estudos"]
    }
}
