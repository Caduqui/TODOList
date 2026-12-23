package org.example.model

import spock.lang.Specification

/**
 * @author Guilherme Lima Conte
 */

class ConfiguracaoTelegramSpec extends Specification {

    def "ler as duas variáveis de ambiente, sem espaços nas pontas"() {
        when: "lê um ambiente com as duas variáveis"
        def configuracao = ConfiguracaoTelegram.ler([TELEGRAM_BOT_TOKEN: " 123:abc ", TELEGRAM_CHAT_ID: " 42 "])

        then: "devolve a configuração"
        configuracao.get() == new ConfiguracaoTelegram("123:abc", "42")
    }

    def "sem as duas variáveis preenchidas não há configuração: #ambiente"() {
        expect: "devolve um Optional vazio"
        ConfiguracaoTelegram.ler(ambiente).isEmpty()

        where:
        ambiente << [
                [:],
                [TELEGRAM_BOT_TOKEN: "123:abc"],
                [TELEGRAM_CHAT_ID: "42"],
                [TELEGRAM_BOT_TOKEN: "  ", TELEGRAM_CHAT_ID: "42"],
                [TELEGRAM_BOT_TOKEN: "123:abc", TELEGRAM_CHAT_ID: ""]
        ]
    }

    def "o texto da configuração não mostra o token"() {
        expect: "o token fica de fora"
        !new ConfiguracaoTelegram("123:abc", "42").toString().contains("123:abc")
    }
}
