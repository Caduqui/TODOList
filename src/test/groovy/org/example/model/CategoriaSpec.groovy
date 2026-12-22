package org.example.model

import spock.lang.Specification

/**
 * @author Guilherme Lima Conte
 */

class CategoriaSpec extends Specification {

    def "a categoria Estudos tem o nome '#nome': #resultado"() {
        given: "a categoria Estudos"
        def categoria = new Categoria("Estudos")

        when: "compara o nome"
        def temNome = categoria.temNome(nome)

        then: "maiúsculas e minúsculas não fazem diferença"
        temNome == resultado

        where:
        nome      | resultado
        "Estudos" | true
        "ESTUDOS" | true
        "Estudo"  | false
        ""        | false
    }
}
