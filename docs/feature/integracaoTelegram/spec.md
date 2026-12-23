# Spec: mensagens automáticas no Telegram

Branch: `feature/integracaoTelegram` · Escopo: back-end (CLI Java). O front-end não muda.

Situação: **implementada**, com o envio real (CA-09) confirmado pelo autor. Plano em `docs/feature/integracaoTelegram/plano.md`.

## 1. Contexto e objetivo

O CLI só avisa sobre prazos por alarmes no próprio terminal, cadastrados tarefa a tarefa. O desafio pede integrar o back-end à API do Telegram e ter pelo menos um alerta automático enviado por ela.

Caso de uso de referência: Sandubinha tem três atividades na semana, com término na terça (certificado de curso), na quinta (projeto introdutório) e no sábado (ZG-HERO Project). Quando chega o dia anterior ao término de cada uma, a aplicação envia uma mensagem no Telegram dizendo qual atividade está com o prazo vencendo.

## 2. Regras de negócio

**RN-01 — Alertas.** Quatro situações geram mensagem:

| Alerta | Quando | Primeira linha da mensagem |
| --- | --- | --- |
| Tarefa criada | ao adicionar a tarefa | `Tarefa criada` |
| Tarefa concluída | quando o status muda para `DONE` | `Tarefa concluída` |
| Prazo próximo | `00:00 do dia anterior ao término ≤ agora < término` | `Prazo vencendo` |
| Tarefa atrasada | `agora ≥ término` | `Tarefa atrasada` |

**RN-02 — Status.** Prazo próximo e atraso valem para `BACKLOG`, `TODO` e `DOING`, nunca para `DONE`. Isso difere dos alarmes, que ignoram `BACKLOG`.

**RN-03 — Sem repetição.** Prazo próximo e atraso saem uma vez cada por tarefa e data de término. Se a data mudar, a nova data dá direito a novos avisos. O registro fica em memória, como as tarefas.

**RN-04 — Verificação.** Prazo e atraso são verificados ao iniciar o CLI e a cada 60 segundos. Com o CLI fechado, nada é enviado.

**RN-05 — Conteúdo.** Texto puro, sem formatação do Telegram, para que caracteres digitados na tarefa não quebrem a mensagem:

```text
Prazo vencendo

Nome: Certificado de curso
Descrição: Entregar o certificado
Término: 29/12/2026 18:00
Prioridade: 5
Categoria: Estudos
Status: TODO
```

O Telegram aceita até 4096 caracteres; um texto maior é cortado nesse limite.

**RN-06 — Configuração.** O token do bot vem da variável de ambiente `TELEGRAM_BOT_TOKEN` e o destino, de `TELEGRAM_CHAT_ID`. Se uma delas faltar ou estiver em branco, nenhuma mensagem é enviada, o resto do CLI funciona como hoje e o início mostra: `Telegram desativado: defina TELEGRAM_BOT_TOKEN e TELEGRAM_CHAT_ID.`

**RN-07 — Envio.** `POST https://api.telegram.org/bot<token>/sendMessage`, em `application/x-www-form-urlencoded` e UTF-8, com `chat_id` e `text`. Usa o `HttpClient` do Java, com tempo limite de 10 segundos. Só a resposta HTTP 200 conta como enviada.

**RN-08 — Segundo plano.** O envio não trava o menu. As mensagens saem uma por vez, com 1,1 s entre elas, porque o Telegram pede no máximo uma por segundo na mesma conversa.

**RN-09 — Falha.** O terminal mostra `Não foi possível enviar a mensagem do Telegram: <motivo>.` O motivo é o código HTTP, `sem conexão` (inclui o tempo limite) ou `envio interrompido` (o CLI fechou no meio do envio). Prazo e atraso são tentados de novo após 15 minutos, se ainda valerem; criação e conclusão, não. Uma falha não impede as outras mensagens. Sucesso não mostra nada no terminal.

**RN-10 — Credenciais.** O token nunca é impresso, nem em mensagem de erro, e nenhum token ou chat ID real vai para o repositório.

**RN-11 — Encerramento.** Ao sair, o CLI espera até 5 segundos pelas mensagens já na fila e depois encerra. Sem mensagem na fila, sai na hora.

### Casos de borda

| Caso | Comportamento esperado |
| --- | --- |
| Tarefa criada com término amanhã | Mensagem de criação e, em até 60 s, a de prazo |
| Tarefa criada com término no passado (o CLI permite) | Mensagem de criação e, em até 60 s, a de atraso |
| CLI aberto só depois do término | Não se aplica: as tarefas se perdem ao fechar |
| Tarefa concluída ou removida antes da vez dela na fila | O aviso de prazo ou atraso não sai |
| `DONE` definido em tarefa que já está em `DONE` | Nenhuma mensagem |
| Tarefa sai de `DONE` e volta para `DONE` | Nova mensagem de conclusão |
| Só o nome é editado depois do aviso | Não avisa de novo |

## 3. Critérios de aceite

**CA-01 — Semana do Sandubinha**
- Dadas tarefas com término na terça, na quinta e no sábado, às 18:00, fora de `DONE`
- Quando a verificação roda na segunda, na quarta e na sexta às 09:00
- Então cada uma envia o aviso de prazo só da tarefa que termina no dia seguinte

**CA-02 — Limites**
- Dada uma tarefa com término na terça às 18:00
- Quando a verificação roda no domingo às 23:59, na segunda às 00:00, na terça às 17:59 e na terça às 18:00
- Então o resultado é, nesta ordem: nada, prazo, prazo e atraso (cada caso sem aviso anterior)

**CA-03 — Status:** prazo e atraso saem em `BACKLOG`, `TODO` e `DOING`, e não em `DONE`.

**CA-04 — Sem repetição:** depois de um aviso enviado, a verificação seguinte não envia de novo; mudar o término para outra data que peça aviso envia um novo.

**CA-05 — Criação e conclusão:** adicionar uma tarefa envia a mensagem com os seis campos; mudar para `DONE` envia a de conclusão com o novo status; mudar para outro status não envia nada.

**CA-06 — Falha:** com envio recusado, o terminal mostra o motivo sem o token; o aviso de prazo não é tentado após 1 minuto e é após 15.

**CA-07 — Sem configuração:** sem as variáveis, o CLI mostra o aviso da RN-06, o menu funciona e nenhuma requisição é feita.

**CA-08 — Encerramento:** concluir uma tarefa e sair em seguida ainda entrega a mensagem de conclusão, se ela couber nos 5 segundos.

**CA-09 — Envio real:** com um bot real e uma tarefa com término amanhã, as mensagens de criação e de prazo chegam no Telegram.

**Como verificar:** CA-01 a CA-07 por specs Spock, com relógio e envio falsos e sem chamada real ao Telegram. O CA-08 combina spec e conferência manual. O CA-09 depende do bot do autor.

## 4. Impacto no que já existe

| Funcionalidade atual | Impacto |
| --- | --- |
| Adicionar tarefa e atualizar status | Passam a gerar mensagem; o que aparece no terminal não muda |
| `ObservadorTarefas` | Passa a avisar também a criação de tarefa |
| `RepositorioTarefas` | Passa a ser lido também pela verificação em segundo plano; o acesso à lista precisa ser seguro entre threads |
| Alarmes | Sem impacto; continuam só no terminal |
| Início do CLI | Uma linha a mais quando o Telegram não está configurado |
| Sair | Pode levar até 5 segundos, só com mensagem na fila |
| Privacidade | Com o Telegram ativo, os dados das tarefas passam pelos servidores dele |
| Front-end | Sem impacto |

## 5. Fora do escopo

Esta feature **não** vai:

- enviar relatório semanal;
- receber comandos pelo Telegram;
- enviar os alarmes pelo Telegram;
- persistir tarefas ou avisos, nem enviar com o CLI fechado;
- adicionar dependências;
- integrar o front-end ao back-end;
- corrigir os pontos de atenção do `AGENTS.md`.

Fontes: [Bot API](https://core.telegram.org/bots/api#sendmessage), [limites de envio](https://core.telegram.org/bots/faq#my-bot-is-hitting-limits-how-do-i-avoid-this).

## 6. Decisões

Confirmadas pelo autor:

- Branch `feature/integracaoTelegram`, criada a partir de `origin/main`.
- Quatro alertas: prazo próximo, criada, concluída e atrasada.
- Credenciais em variáveis de ambiente (RN-06).
- Janela de prazo igual à do lembrete por e-mail, incluindo `BACKLOG` (RN-01 e RN-02).
- Aviso no terminal em caso de falha e nova tentativa após 15 minutos só para prazo e atraso (RN-09).
- `HttpClient` do Java, envio em segundo plano, verificação a cada 60 s e atraso avisado uma vez por data de término.
- Espera de até 5 segundos ao sair (RN-11).
- Textos das mensagens (RN-01, RN-05, RN-06 e RN-09).

Premissas a confirmar: nenhuma.
