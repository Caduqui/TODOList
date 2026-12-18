# Spec: validação do formulário de tarefa com Regex

Branch: `feature/validacaoRegex` · Escopo: front-end (`src/main/javascript/front_end/`). O CLI não muda.

Situação: **aprovada, em implementação.** Plano em `docs/feature/validacaoRegex/plano.md`.

## 1. Contexto e objetivo

O formulário de criar e editar tarefa do front-end pede nome, descrição, data de término, prioridade (1 a 5), categoria e status. Hoje a única checagem é a do próprio navegador (`required`, `min`/`max` no campo de prioridade), que:

- aceita nome, descrição e categoria preenchidos só com espaços;
- aceita data de término no passado;
- mostra os balões padrão do navegador, em vez de mensagens da aplicação.

O desafio pede validações com Regex e JavaScript que devolvam mensagens de erro ao usuário, com dois requisitos obrigatórios: validar a prioridade com Regex e validar a data de término com Regex, sem aceitar data anterior à atual.

Caso de uso de referência: o usuário Sandubinha abre "Criar nova tarefa", preenche os campos e clica em "Adicionar Tarefa". A validação avisa que a prioridade é inválida; ele corrige para um número de 1 a 5 e a tarefa é criada.

## 2. Regras de negócio

**RN-01 — Validação ao enviar.** Ao clicar em "Adicionar Tarefa", tanto na criação quanto na edição, todos os campos validados nesta spec são conferidos de uma vez. Se houver ao menos um erro, nada é gravado: a lista de tarefas, o local storage e o quadro ficam como estavam, e o formulário continua aberto com o que foi digitado.

**RN-02 — Prioridade com Regex.** A prioridade só é válida se o valor do campo casar com `^[1-5]$`: um único dígito de 1 a 5. Vazio, `0`, `6`, `10`, `-1`, `2.5` e texto são recusados. Mensagem: **"A prioridade deve ser um número inteiro de 1 a 5."**

**RN-03 — Formato da data com Regex.** A data de término é obrigatória e precisa casar com o formato do campo `datetime-local`, `aaaa-mm-ddThh:mm`, com mês de 01 a 12, dia de 01 a 31, hora de 00 a 23 e minuto de 00 a 59:

```
^\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\d|3[01])T([01]\d|2[0-3]):[0-5]\d$
```

Além do Regex, a data precisa existir no calendário (31/04 e 29/02 de ano não bissexto são recusados).

- Campo vazio. Mensagem: **"Informe a data de término."**
- Preenchido, mas fora do formato ou inexistente. Mensagem: **"Data de término inválida."**

**RN-04 — Data não pode ser anterior à atual.** Uma data de término com formato válido é recusada se for anterior à data e hora atuais, comparadas até o minuto, no fuso do navegador. Um vencimento no minuto atual é aceito. Exemplo: às 10:00 de hoje, hoje às 09:59 é recusado e hoje às 10:00 é aceito. Mensagem: **"A data de término não pode ser anterior à data e hora atuais."**

**RN-05 — Edição sem mudar a data.** Na edição, se a data de término enviada for igual à data gravada na tarefa, a RN-04 não é aplicada: uma tarefa já vencida pode ter outros campos alterados sem adiar o vencimento. O formato (RN-03) continua sendo exigido. Se a data mudou, a nova data precisa obedecer à RN-04.

**RN-06 — Textos não vazios com Regex.** Nome, descrição e categoria precisam ter ao menos um caractere que não seja espaço em branco (Regex `\S`). Vazio ou só espaços é recusado. Mensagens:

- nome: **"Informe o nome da tarefa."**
- descrição: **"Informe a descrição da tarefa."**
- categoria: **"Informe a categoria da tarefa."**

O valor é gravado como foi digitado: espaços nas pontas não são removidos.

**RN-07 — Exibição dos erros.** Cada erro aparece logo abaixo do campo correspondente, e o campo fica destacado como inválido. Todos os erros aparecem ao mesmo tempo. O foco vai para o primeiro campo com erro, na ordem do formulário.

**RN-08 — Mensagens da aplicação, não do navegador.** O formulário deixa de usar a validação nativa do navegador (balões de `required`, `min`, `max`); as regras desta spec a substituem.

**RN-09 — Quando os erros somem.** O erro de um campo some assim que o usuário altera aquele campo; a validação completa roda de novo no próximo envio. Abrir o formulário, seja por "Criar nova tarefa" ou pelo botão de editar de um card, começa sem nenhum erro aparente.

### Casos de borda

| Caso | Comportamento esperado |
| --- | --- |
| Vários campos inválidos ao mesmo tempo | Todas as mensagens aparecem; foco no primeiro campo inválido (RN-07) |
| Prioridade digitada como texto (`abc`) | O campo numérico entrega valor vazio; recusada pela RN-02 |
| Prioridade `05` ou `+3` | Recusada: não casa com `^[1-5]$` |
| Data inexistente (31/04) | "Data de término inválida." (RN-03) |
| Data e hora no minuto atual | Aceita (RN-04) |
| Formulário aberto por muito tempo, data válida que passa a ser passada antes do envio | Recusada no envio: a comparação usa o horário do envio |
| Edição de tarefa vencida sem mexer na data | Aceita (RN-05) |
| Edição de tarefa vencida, mudando a data para outra data passada | Recusada (RN-04) |
| Edição de uma tarefa do `tarefas.json` (data só `aaaa-mm-dd`) | O campo de data abre vazio, como já acontece hoje; é preciso informar uma data futura (RN-03 e RN-04) |
| Nome com espaços nas pontas (`"  Estudar "`) | Aceito e gravado como digitado (RN-06) |
| Envio corrigido depois de um erro | Tarefa gravada, formulário fecha e limpa, como hoje |
| Status | Não é validado: o seletor só oferece os quatro valores válidos |

## 3. Critérios de aceite

**CA-01 — Prioridade fora da faixa (caso do Sandubinha)**
- Dado o formulário de criação preenchido com tudo válido e prioridade `7`
- Quando clico em "Adicionar Tarefa"
- Então aparece "A prioridade deve ser um número inteiro de 1 a 5." abaixo do campo, nenhuma tarefa é criada e o formulário continua aberto com os dados

**CA-02 — Correção da prioridade**
- Dado o cenário do CA-01
- Quando troco a prioridade para `3` e clico em "Adicionar Tarefa"
- Então a mensagem some, a tarefa aparece na coluna escolhida e continua lá depois de recarregar a página

**CA-03 — Prioridades recusadas e aceitas**
- Dado o validador
- Quando valido as prioridades `""`, `0`, `6`, `10`, `-1`, `2.5`, `05`, `abc` e `1` a `5`
- Então só `1`, `2`, `3`, `4` e `5` são aceitas

**CA-04 — Data vazia**
- Dado o formulário com a data em branco e o resto válido
- Quando envio
- Então aparece "Informe a data de término." e nada é gravado

**CA-05 — Formato de data**
- Dado o validador
- Quando valido `2030-01-10T18:00`, `2030-13-10T18:00`, `2030-01-32T18:00`, `2030-01-10T24:00`, `2030-04-31T10:00`, `10/01/2030 18:00` e `2030-01-10`
- Então só `2030-01-10T18:00` passa no formato; os outros dão "Data de término inválida."

**CA-06 — Data no passado**
- Dado que agora são 10:00 de um dia qualquer
- Quando valido o vencimento desse dia às 09:59
- Então é recusado com "A data de término não pode ser anterior à data e hora atuais."

**CA-07 — Data no minuto atual e no futuro**
- Dado que agora são 10:00
- Quando valido o vencimento do mesmo dia às 10:00 e às 10:01
- Então os dois são aceitos

**CA-08 — Editar tarefa vencida sem mudar a data**
- Dada uma tarefa gravada com vencimento no passado, em formato `aaaa-mm-ddThh:mm`
- Quando a edito, mudo só o nome e envio
- Então a edição é gravada sem erro

**CA-09 — Editar tarefa mudando para data passada**
- Dada a tarefa do CA-08
- Quando troco a data por outra também no passado e envio
- Então aparece a mensagem da RN-04 e a tarefa continua como estava

**CA-10 — Textos só com espaços**
- Dado o formulário com nome, descrição e categoria preenchidos só com espaços
- Quando envio
- Então aparecem as três mensagens da RN-06, uma abaixo de cada campo

**CA-11 — Vários erros e foco**
- Dado o formulário todo em branco
- Quando envio
- Então aparecem as mensagens de nome, descrição, data, prioridade e categoria, sem nenhum balão do navegador, e o foco vai para o nome

**CA-12 — Erro some ao corrigir o campo**
- Dado o formulário exibindo erro na prioridade e na categoria
- Quando digito na prioridade
- Então só o erro da prioridade some; o da categoria continua até ser corrigido ou até o próximo envio

**CA-13 — Formulário reaberto sem erros**
- Dado o formulário exibindo erros
- Quando clico em "Criar nova tarefa" ou no botão de editar de um card
- Então o formulário abre sem nenhuma mensagem de erro e sem campo destacado

**Como verificar:** CA-03, CA-05, CA-06 e CA-07, além das regras RN-02 a RN-06, são cobertos por testes unitários (`node --test`), com a data e hora atual passada ao validador para o teste ser determinístico. CA-01, CA-02, CA-04 e CA-08 a CA-13 dependem da tela e são conferidos manualmente no navegador.

## 4. Impacto no que já existe

| Funcionalidade atual | Impacto |
| --- | --- |
| Criar tarefa | Passa a recusar os casos das RN-02 a RN-06 com mensagem; o caminho feliz não muda |
| Editar tarefa | Mesmas validações, com a exceção da RN-05 para a data. Tarefas do `tarefas.json` continuam exigindo data nova ao editar (já era assim) |
| Validação nativa do formulário | Removida (RN-08). O `required` e o `min`/`max` deixam de bloquear; as regras desta spec cobrem os mesmos casos e mais |
| Tarefas já gravadas e o seed | Sem impacto: a validação só roda no envio do formulário, não na carga. Tarefas vencidas continuam no quadro |
| Persistência no local storage | Sem mudança de formato nem de chave. Um envio inválido não grava nada |
| Ordenação, colunas, status em massa | Sem impacto |
| Alarmes (formulário, disparo, lista) | Sem impacto. Uma tarefa nova não pode mais nascer vencida, o que só evita alarmes que nunca disparariam |
| CLI (Java) | Sem impacto |

## 5. Fora do escopo

Esta feature **não** vai:

- validar o formulário de alarme nem o status (o seletor já restringe os valores);
- validar no CLI Java;
- validar ou corrigir as tarefas já gravadas ou o `tarefas.json` (incluindo o formato `aaaa-mm-dd` do seed);
- remover espaços nas pontas dos textos nem impor tamanho máximo ou caracteres permitidos;
- corrigir os pontos de atenção do `AGENTS.md`, como o texto inserido sem escape no `innerHTML` ou o alarme não rearmado ao editar a data;
- mudar a ordem, os nomes ou os tipos dos campos do formulário.

## 6. Decisões

Confirmadas pelo autor:

- Além da prioridade e da data, validar nome, descrição e categoria como "não vazio nem só espaços".
- A data é comparada com data e hora atuais, até o minuto.
- Na edição, a regra de "não anterior à atual" só vale se a data mudou.
- Branch `feature/validacaoRegex`; documentos em `docs/feature/validacaoRegex/`.
- Erros mostrados abaixo de cada campo, todos de uma vez, com foco no primeiro (RN-07).
- Formulário com `novalidate`, substituindo os balões do navegador (RN-08).
- Erro de um campo some ao alterar o campo (RN-09).
- Vencimento no minuto atual é aceito ("não pode ser menor" permite igual) (RN-04).
- Data inexistente no calendário é recusada, além do Regex (RN-03).
- Textos gravados como digitados, sem `trim` (RN-06).
- O texto das mensagens das RN-02 a RN-06.

Premissas a confirmar: nenhuma.
