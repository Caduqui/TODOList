package org.example.model

import com.sun.net.httpserver.HttpServer
import spock.lang.Specification

import java.time.Duration
import java.util.concurrent.CountDownLatch

/**
 * @author Guilherme Lima Conte
 */

class MensageiroTelegramSpec extends Specification {

    static final String TOKEN = "123:abc"

    HttpServer servidor = HttpServer.create(new InetSocketAddress(InetAddress.loopbackAddress, 0), 0)
    String urlBase = "http://${servidor.address.hostString}:${servidor.address.port}"
    CountDownLatch liberarResposta = new CountDownLatch(0)
    int codigoResposta = 200
    Map<String, String> requisicao = [:]

    def setup() {
        servidor.createContext("/") { troca ->
            requisicao.metodo = troca.requestMethod
            requisicao.caminho = troca.requestURI.rawPath
            requisicao.tipo = troca.requestHeaders.getFirst("Content-Type")
            requisicao.corpo = troca.requestBody.getText("UTF-8")
            liberarResposta.await()
            troca.sendResponseHeaders(codigoResposta, -1)
            troca.close()
        }
        servidor.start()
    }

    def cleanup() {
        liberarResposta.countDown()
        servidor.stop(0)
    }

    private MensageiroTelegram novoMensageiro(String token = TOKEN, Duration tempoLimite = Duration.ofSeconds(5)) {
        new MensageiroTelegram(new ConfiguracaoTelegram(token, "42"), urlBase, tempoLimite)
    }

    private Map<String, String> camposEnviados() {
        requisicao.corpo.split("&").collectEntries { campo ->
            def (nome, valor) = campo.split("=", 2)
            [(nome): URLDecoder.decode(valor, "UTF-8")]
        }
    }

    def "enviar chama o sendMessage do bot com o chat e o texto"() {
        given: "um texto com acentos, quebra de linha e caracteres reservados"
        def texto = "Tarefa concluída\n\nNome: a&b=c + 100% 😀"

        when: "envia"
        novoMensageiro().enviar(texto)

        then: "a requisição segue o formato da API"
        requisicao.metodo == "POST"
        requisicao.caminho == "/bot123:abc/sendMessage"
        requisicao.tipo == "application/x-www-form-urlencoded"
        camposEnviados() == [chat_id: "42", text: texto]
    }

    def "resposta HTTP #codigo é falha, com o código no motivo e sem o token"() {
        given: "um servidor que recusa o envio"
        codigoResposta = codigo

        when: "envia"
        novoMensageiro().enviar("Oi")

        then: "a falha informa só o código"
        def falha = thrown(FalhaEnvioException)
        falha.message == "HTTP $codigo"

        where:
        codigo << [400, 401, 429, 500]
    }

    def "servidor fora do ar é falha por falta de conexão, sem o token"() {
        given: "um servidor parado"
        servidor.stop(0)

        when: "envia"
        novoMensageiro().enviar("Oi")

        then: "a falha não expõe o token"
        def falha = thrown(FalhaEnvioException)
        falha.message == "sem conexão"
        falha.cause == null
    }

    def "servidor que não responde no tempo limite é falha por falta de conexão"() {
        given: "um servidor que segura a resposta"
        liberarResposta = new CountDownLatch(1)

        when: "envia com tempo limite de 200 milissegundos"
        novoMensageiro(TOKEN, Duration.ofMillis(200)).enviar("Oi")

        then: "o envio desiste"
        def falha = thrown(FalhaEnvioException)
        falha.message == "sem conexão"
    }

    def "token com caracteres inválidos em URL não aparece no erro"() {
        given: "um servidor que recusa e um token malformado"
        codigoResposta = 404

        when: "envia"
        novoMensageiro("123:a b{").enviar("Oi")

        then: "a falha é a resposta do servidor"
        def falha = thrown(FalhaEnvioException)
        falha.message == "HTTP 404"
    }
}
