# Spec: lembrete de prazo por e-mail

Branch: `feature/envioEmail` · Escopo: front-end (`src/main/javascript/front_end/`). O CLI não muda.

Situação: **implementada; envio real (CA-08) aguardando confirmação do autor.** Plano em `docs/feature/envioEmail/plano.md`.

## 1. Contexto e objetivo

O front-end só avisa sobre prazos por alarmes na própria página, cadastrados tarefa a tarefa. O desafio pede integrar o front-end com um serviço de e-mail e ter pelo menos um alerta enviado por ele.

Caso de uso de referência: Sandubinha tem três atividades na semana, com término na terça, na quinta e no sábado. Quando chega o dia anterior ao término de cada uma, a aplicação envia um e-mail dizendo qual atividade está com o prazo vencendo.

O serviço é o **EmailJS**. O navegador não fala SMTP; o EmailJS recebe uma requisição HTTP e envia o e-mail pela conta conectada nele. A senha do e-mail fica no EmailJS, e o front-end usa só a chave pública.

## 2. Regras de negócio

**RN-01 — Quando a tarefa pede lembrete.** Uma tarefa pede lembrete quando `00:00 do dia anterior ao término ≤ agora < término`, no fuso do navegador, e o status não é `DONE`. Tarefas em `BACKLOG` também recebem, ao contrário dos alarmes.

**RN-02 — Data sem hora.** O `tarefas.json` traz datas `aaaa-mm-dd`. Para o lembrete, elas valem no fuso do navegador e o término é o fim daquele dia.

**RN-03 — Um lembrete por prazo.** Cada tarefa recebe um único e-mail por data de término, mesmo depois de recarregar a página. Se a data de término mudar, a nova data dá direito a outro lembrete.

**RN-04 — Quando verifica.** Ao abrir a página, a cada 60 segundos e logo após salvar a configuração. Uma verificação não começa enquanto a anterior ainda está enviando.

**RN-05 — Página fechada.** Sem servidor, nada é enviado com a página fechada. O lembrete sai na próxima abertura, se o término ainda não passou; depois do término, não sai.

**RN-06 — Configuração.** Um formulário na página pede quatro campos, todos obrigatórios:

| Campo | Regra | Mensagem de erro |
| --- | --- | --- |
| E-mail do destinatário | Regex `^[^\s@]+@[^\s@]+\.[^\s@]+$` | "Informe um e-mail válido." |
| Service ID | ao menos um caractere que não seja espaço | "Informe o Service ID." |
| Template ID | ao menos um caractere que não seja espaço | "Informe o Template ID." |
| Chave pública | ao menos um caractere que não seja espaço | "Informe a chave pública." |

Os valores são gravados sem espaços nas pontas. Com erro, nada é gravado e as mensagens aparecem abaixo dos campos. Ao reabrir, o formulário mostra o que está gravado.

**RN-07 — Desligar.** O botão "Desativar lembretes" apaga a configuração. Sem configuração, nenhum e-mail é enviado e o resto da página funciona como hoje.

**RN-08 — Conteúdo do e-mail.** O assunto e o texto ficam no template do EmailJS, que recebe estes parâmetros:

| Parâmetro | Valor |
| --- | --- |
| `destinatario` | e-mail configurado |
| `tarefa_nome` | nome |
| `tarefa_descricao` | descrição |
| `tarefa_termino` | término em `dd/mm/aaaa hh:mm`, ou `dd/mm/aaaa` quando não há hora |
| `tarefa_prioridade` | prioridade |
| `tarefa_categoria` | categoria |
| `tarefa_status` | status |

**RN-09 — Envio.** `POST https://api.emailjs.com/api/v1.0/email/send`, em JSON, com `service_id`, `template_id`, `user_id` (a chave pública) e `template_params`. Vários lembretes saem um de cada vez, com mais de 1 segundo entre eles, porque o EmailJS aceita 1 requisição por segundo.

**RN-10 — Resultado na página.** Sucesso: "Lembrete de "<nome>" enviado para <e-mail>." Falha: "Não foi possível enviar o lembrete de "<nome>". Confira a configuração de e-mail." O nome entra como texto, não como HTML.

**RN-11 — Falha não conta como enviado.** O lembrete só é registrado quando o EmailJS responde com sucesso. Após uma falha, aquela tarefa é tentada de novo depois de 15 minutos, ao recarregar a página ou ao salvar a configuração. Uma falha não impede o envio das outras tarefas.

**RN-12 — Credenciais.** O front-end nunca pede, grava ou envia a senha do e-mail nem a chave privada do EmailJS. Nenhum identificador ou e-mail real vai para o repositório.

**RN-13 — Gravação.** A configuração fica em `todolist.configuracaoEmail` e o registro dos enviados em `todolist.lembretesEnviados`, no local storage. A chave `todolist.tarefas` não muda de formato. Se o storage falhar, configuração e registro valem só enquanto a página está aberta, e o aviso `#aviso_storage` aparece.

### Casos de borda

| Caso | Comportamento esperado |
| --- | --- |
| Tarefa criada já dentro da janela | O lembrete sai na próxima verificação, em até 60 s |
| Três tarefas na janela ao mesmo tempo | Três e-mails, um por vez |
| Tarefa concluída ou removida antes da vez dela na fila | O e-mail dela não sai |
| Tarefa vai para `DONE` e volta, já avisada | Não envia de novo |
| Só o nome é editado depois do envio | Não envia de novo |
| Cota mensal esgotada ou sem internet | Tratado como falha (RN-10 e RN-11) |
| Duas abas abertas | Pode sair e-mail repetido: as abas não se sincronizam |

## 3. Critérios de aceite

**CA-01 — Semana do Sandubinha**
- Dadas tarefas com término na terça, na quinta e no sábado, às 18:00, fora de `DONE`
- Quando verifico na segunda, na quarta e na sexta às 09:00
- Então cada verificação envia um e-mail, só da tarefa que termina no dia seguinte

**CA-02 — Limites da janela**
- Dada uma tarefa com término na terça às 18:00
- Quando verifico no domingo às 23:59, na segunda às 00:00, na terça às 17:59 e na terça às 18:00
- Então ela só pede lembrete na segunda às 00:00 e na terça às 17:59

**CA-03 — Status:** na janela, `BACKLOG`, `TODO` e `DOING` pedem lembrete; `DONE` não.

**CA-04 — Sem repetição**
- Dado um lembrete já enviado
- Quando recarrego a página e a verificação roda de novo
- Então nenhum e-mail sai; se eu mudar o término para outra data dentro da janela, sai um novo

**CA-05 — Falha e nova tentativa**
- Dado que o EmailJS recusa o envio
- Quando a verificação roda, e de novo após 1 e após 15 minutos
- Então aparece a mensagem de falha, não há tentativa após 1 minuto e há após 15

**CA-06 — Configuração inválida**
- Dado o formulário com e-mail `sandubinha` e chave pública vazia
- Quando salvo
- Então aparecem as duas mensagens e nada é gravado

**CA-07 — Sem configuração**
- Dado um navegador sem configuração
- Quando há tarefa na janela
- Então nenhuma requisição ao EmailJS é feita

**CA-08 — Envio real**
- Dada a configuração de uma conta real e uma tarefa com término amanhã
- Quando a verificação roda
- Então o e-mail chega com os dados da tarefa e a página mostra a mensagem de sucesso

**CA-09 — Desativar**
- Dada uma configuração gravada
- Quando clico em "Desativar lembretes" e recarrego
- Então o formulário abre vazio e nenhum e-mail sai

**Como verificar:** CA-01 a CA-07 por testes unitários (`node --test`), com relógio, storage e envio falsos. A tela (CA-06 e CA-09) é conferida manualmente. O CA-08 depende da conta do autor no EmailJS e só ele pode confirmar a chegada do e-mail.

## 4. Impacto no que já existe

| Funcionalidade atual | Impacto |
| --- | --- |
| Criar, editar, remover, status em massa | Sem impacto |
| Alarmes | Sem impacto; o lembrete por e-mail é independente deles |
| Local storage | Duas chaves novas; `todolist.tarefas` não muda |
| Página | Ganha o botão e o formulário de configuração e as mensagens de envio |
| Privacidade | Com lembretes ativos, os dados da tarefa e o e-mail do destinatário passam pelo EmailJS |
| CLI (Java) | Sem impacto |

## 5. Fora do escopo

Esta feature **não** vai:

- enviar e-mail de tarefa criada, concluída ou atrasada, nem relatório semanal;
- enviar com a página fechada ou criar servidor;
- permitir vários destinatários ou mudar a antecedência;
- adicionar o SDK do EmailJS ou outra dependência;
- corrigir os pontos de atenção do `AGENTS.md`.

### Limitações conhecidas

- A chave pública é visível no navegador. Segundo o EmailJS, quem a copiar só consegue disparar os templates da conta, mas isso ainda gasta a cota. Como o destinatário é um parâmetro, também poderia mandar esse template para outros endereços; fixar o destinatário no template do EmailJS evita isso.
- O plano grátis tem 200 requisições por mês e 2 templates, e não lista a restrição por domínio.

Fontes: [API de envio](https://www.emailjs.com/docs/rest-api/send/), [planos](https://www.emailjs.com/pricing/), [chave pública](https://www.emailjs.com/docs/faq/is-it-okay-to-expose-my-public-key/).

## 6. Decisões

Confirmadas pelo autor:

- Serviço EmailJS, chamado por `fetch`.
- Único alerta: prazo próximo, um e-mail por tarefa a partir do dia anterior, fora de `DONE`.
- Destinatário e identificadores em formulário na página, gravados em chave separada no local storage.
- Branch `feature/envioEmail`, criada a partir de `feature/refatoracaoMvc`.
- A janela começa às 00:00 do dia anterior, e não 24 horas antes do término (RN-01).
- Data sem hora vence no fim do dia (RN-02).
- Mudar a data de término dá direito a novo lembrete (RN-03).
- Nova tentativa 15 minutos após uma falha (RN-11).
- Botão "Desativar lembretes" (RN-07).
- Textos das mensagens (RN-06 e RN-10) e nomes dos parâmetros do template (RN-08).

Premissas a confirmar: nenhuma.
