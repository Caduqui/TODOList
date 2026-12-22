package org.example.model

import spock.lang.Specification

/**
 * @author Guilherme Lima Conte
 */

class RepositorioCategoriasSpec extends Specification {

    RepositorioCategorias repositorioCategorias = new RepositorioCategorias()

    def "adicionar guarda as categorias na ordem de cadastro"() {
        given: "nenhuma categoria cadastrada"

        when: "adiciona duas categorias"
        repositorioCategorias.adicionarSeNova(new Categoria("Estudos"))
        repositorioCategorias.adicionarSeNova(new Categoria("Casa"))

        then: "as duas ficam cadastradas"
        repositorioCategorias.todasCategorias*.nome() == ["Estudos", "Casa"]
    }

    def "adicionar '#nome' com Estudos já cadastrada mantém um só cadastro"() {
        given: "a categoria Estudos cadastrada"
        repositorioCategorias.adicionarSeNova(new Categoria("Estudos"))

        when: "adiciona o mesmo nome"
        repositorioCategorias.adicionarSeNova(new Categoria(nome))

        then: "fica só a primeira"
        repositorioCategorias.todasCategorias*.nome() == ["Estudos"]

        where:
        nome << ["Estudos", "estudos"]
    }

    def "a lista devolvida é uma cópia"() {
        given: "nenhuma categoria cadastrada"

        when: "altera a lista devolvida"
        repositorioCategorias.todasCategorias.add(new Categoria("Casa"))

        then: "o cadastro não muda"
        repositorioCategorias.todasCategorias.isEmpty()
    }
}
