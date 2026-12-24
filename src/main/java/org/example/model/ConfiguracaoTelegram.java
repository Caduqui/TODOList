package org.example.model;

import java.util.Map;
import java.util.Optional;

/**
 * @author Guilherme Lima Conte
 */

public record ConfiguracaoTelegram(String token, String chatId) {
    public static final String VARIAVEL_TOKEN = "TELEGRAM_BOT_TOKEN";
    public static final String VARIAVEL_CHAT_ID = "TELEGRAM_CHAT_ID";

    public static Optional<ConfiguracaoTelegram> ler(Map<String, String> ambiente) {
        String token = ambiente.getOrDefault(VARIAVEL_TOKEN, "").strip();
        String chatId = ambiente.getOrDefault(VARIAVEL_CHAT_ID, "").strip();

        if (token.isEmpty() || chatId.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new ConfiguracaoTelegram(token, chatId));
    }

    // O toString gerado pelo record exporia o token.
    @Override
    public String toString() {
        return "ConfiguracaoTelegram[chatId=" + chatId + "]";
    }
}
