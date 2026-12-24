# Plano de implementação: mensagens automáticas no Telegram

Implementa `docs/feature/integracaoTelegram/spec.md`. Os códigos `RN-xx` e `CA-xx` são as regras e os critérios de aceite da spec.

## Como trabalhar

- Teste Spock antes do código, sem dependência nova e sem chamada real ao Telegram.
- Uma tarefa por commit. O agente mostra o resultado e espera o "ok" do autor para commit e push.
- Linha de base: `./gradlew test` passa (o Gradle reaproveitou o resultado, sem reexecutar).
- Por tarefa: specs afetadas. Ao fechar cada uma: `./gradlew build`, como pede o `AGENTS.md`.

## T1. Regra e texto dos avisos (RN-01, RN-02, RN-05)

- Novos em `model/`: `TipoAviso` (título de cada alerta), `RegraAviso` (qual aviso é devido agora), `MensagemTarefa` (texto e corte em 4096).
- Testes: semana do Sandubinha, limites da janela, status, seis campos (CA-01 a CA-03).
- Commit: `feat: adiciona regra e texto dos avisos de tarefa`
- Situação: concluída.

## T2. Envio ao Telegram (RN-06, RN-07, RN-10)

- Novos em `model/`: `Mensageiro` (interface), `MensageiroTelegram` (`HttpClient`), `FalhaEnvioException`, `ConfiguracaoTelegram` (lê as variáveis; o token não aparece no `toString`).
- Testes: servidor HTTP local do próprio JDK; acentos, código 401, sem conexão, token fora do erro.
- Commit: `feat: adiciona envio de mensagens ao Telegram`
- Situação: concluída.

## T3. Fila de envio (RN-08, RN-11)

- Novo em `model/`: `FilaMensagens`, com uma thread, 1,1 s entre envios e até 5 s de espera ao encerrar.
- Testes: ordem, falha que não para a fila, saída imediata com fila vazia (CA-08).
- Commit: `feat: adiciona fila de mensagens em segundo plano`
- Situação: concluída.

## T4. Avisar a criação de tarefa (impacto no que já existe)

- `ObservadorTarefas` ganha `tarefaAdicionada`, com implementação padrão vazia: `ServicoAlarmes` não muda.
- `RepositorioTarefas` avisa a criação e usa `CopyOnWriteArrayList`; os campos editáveis de `Tarefa` viram `volatile`, por causa da leitura em segundo plano.
- Testes: observador avisado na criação; specs atuais passam sem alteração.
- Commit: `feat: avisa os observadores ao criar tarefa`
- Situação: concluída.

## T5. Serviço de avisos (RN-01, RN-03, RN-04, RN-09)

- Novos: `model/ServicoAvisos` (criação, conclusão, verificação a cada 60 s, sem repetição, nova tentativa em 15 min), `model/NotificadorFalha` (interface) e `view/NotificadorFalhaConsole`.
- Confere a tarefa de novo na vez dela: concluída ou removida, o aviso de prazo ou atraso não sai.
- Testes: CA-04 a CA-06, com relógio e envio falsos.
- Commit: `feat: adiciona serviço de avisos de tarefa`
- Situação: concluída.

## T6. Ligação no `Main` (RN-04, RN-06, RN-11)

- Só `Main.java`: monta tudo se houver configuração; senão, mostra que o Telegram está desativado.
- Conferência: executar o CLI sem as variáveis (CA-07). O `Main` não tem teste automatizado.
- O autor confere o envio real com o próprio bot (CA-09); o token fica só no terminal dele.
- Commit: `feat: envia avisos de tarefa pelo Telegram`
- Situação: concluída; envio real (CA-09) confirmado pelo autor.

## T7. Regressão e documentação

- `src/README.md` (serviço, como criar o bot, variáveis, limitações), `AGENTS.md`, situação da spec e do plano.
- Todos os testes, critérios de aceite repassados e diff contra `origin/main` sem arquivo fora do escopo.
- Commit: `docs: documenta a integração com o Telegram`
- Situação: concluída.
