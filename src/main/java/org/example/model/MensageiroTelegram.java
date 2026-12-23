package org.example.model;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * @author Guilherme Lima Conte
 */

public class MensageiroTelegram implements Mensageiro {
    private static final String URL_TELEGRAM = "https://api.telegram.org";
    private static final Duration TEMPO_LIMITE = Duration.ofSeconds(10);
    private static final int HTTP_OK = 200;

    private final HttpClient cliente = HttpClient.newHttpClient();
    private final ConfiguracaoTelegram configuracao;
    private final URI endereco;
    private final Duration tempoLimite;

    public MensageiroTelegram(ConfiguracaoTelegram configuracao) {
        this(configuracao, URL_TELEGRAM, TEMPO_LIMITE);
    }

    MensageiroTelegram(ConfiguracaoTelegram configuracao, String urlBase, Duration tempoLimite) {
        this.configuracao = configuracao;
        this.endereco = URI.create(urlBase + "/bot" + codificarToken(configuracao.token()) + "/sendMessage");
        this.tempoLimite = tempoLimite;
    }

    @Override
    public void enviar(String texto) throws FalhaEnvioException {
        int codigo = enviarRequisicao(criarRequisicao(texto));

        if (codigo != HTTP_OK) {
            throw new FalhaEnvioException("HTTP " + codigo);
        }
    }

    private HttpRequest criarRequisicao(String texto) {
        String corpo = "chat_id=" + codificar(configuracao.chatId()) + "&text=" + codificar(texto);

        return HttpRequest.newBuilder(endereco)
                .timeout(tempoLimite)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(corpo))
                .build();
    }

    private int enviarRequisicao(HttpRequest requisicao) throws FalhaEnvioException {
        try {
            return cliente.send(requisicao, HttpResponse.BodyHandlers.discarding()).statusCode();
        } catch (IOException erro) {
            throw new FalhaEnvioException("sem conexão");
        } catch (InterruptedException erro) {
            Thread.currentThread().interrupt();
            throw new FalhaEnvioException("envio interrompido");
        }
    }

    // Sem codificar, um token malformado faria o URI.create lançar um erro com o token na mensagem.
    private static String codificarToken(String token) {
        return codificar(token).replace("%3A", ":");
    }

    private static String codificar(String valor) {
        return URLEncoder.encode(valor, StandardCharsets.UTF_8);
    }
}
