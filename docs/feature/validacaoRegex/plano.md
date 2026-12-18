# Plano de implementação: validação do formulário de tarefa com Regex

Implementa `docs/feature/validacaoRegex/spec.md`. Os códigos `RN-xx` e `CA-xx` são as regras e os critérios de aceite da spec.

Situação: **aprovado; tarefas 1 a 6 implementadas.**

## Decisões de implementação

| Tema | Decisão |
| --- | --- |
| Testes | `node:test` + `node:assert/strict`, em `src/test/javascript/front_end/ValidacaoTarefa.test.js`. Cobrem a classe `ValidacaoTarefa`; a ligação com a tela é conferida manualmente |
| Organização do código | Classe nova `ValidacaoTarefa` em `ValidacaoTarefa.js`, sem DOM, com o relógio injetado no construtor: `new ValidacaoTarefa(() => new Date())`. O `main.js` só liga a classe ao formulário |
| API da classe | `validarPrioridade(valor)`, `validarData(valor, dataGravada)` e `validarTexto(valor, mensagem)` devolvem a mensagem de erro ou `null`. `validar(dados, dataGravada)` devolve `{ campo: mensagem }` só com os campos inválidos; objeto vazio quando está tudo válido. As chaves de `dados` e do retorno são as do modelo: `name`, `description`, `date`, `priority`, `category` |
| Ordem | Teste antes do código: escrever, ver falhar, implementar, ver passar, rodar a suíte inteira |
| Commits | O autor faz os commits, um por tarefa, com prefixo `feat:` (ou `docs:` para documentação) em português. O agente entrega a mensagem sugerida e para |

## Estrutura ao final

```
docs/feature/validacaoRegex/
├── spec.md
└── plano.md
src/main/javascript/front_end/
├── ValidacaoTarefa.js          # novo
├── index.html                  # novalidate, mensagens de erro, <script> da classe
├── main.js                     # validação no envio, exibição e limpeza dos erros
└── style.css                   # campo inválido e mensagem de erro
src/test/javascript/front_end/
└── ValidacaoTarefa.test.js     # novo
AGENTS.md, src/README.md        # documentação
```

## Como rodar os testes

```bash
node --test "src/test/javascript/**/*.test.js"
```

Verificado com o Node 24 (30 testes passando antes da feature). Os testes cobrem as regras RN-02 a RN-06 e os critérios CA-03, CA-05, CA-06 e CA-07. A exibição dos erros, o foco, o `novalidate` e a gravação (RN-01, RN-07 a RN-09) dependem de conferência manual no navegador, servindo `src/main/javascript/front_end/` por HTTP.

## Tarefas

### 1. Prioridade e textos

- **O que:** criar a classe `ValidacaoTarefa` com o construtor que recebe o relógio, `validarPrioridade` (Regex `^[1-5]$`) e `validarTexto` (Regex `\S`) (RN-02, RN-06).
- **Arquivos:** criar `src/main/javascript/front_end/ValidacaoTarefa.js` e `src/test/javascript/front_end/ValidacaoTarefa.test.js`.
- **Testes (escritos antes):**
  - given prioridades de `"1"` a `"5"`, when validar, then devolve `null`;
  - given `""`, `"0"`, `"6"`, `"10"`, `"-1"`, `"2.5"`, `"05"`, `"+3"` e `"abc"`, when validar, then devolve "A prioridade deve ser um número inteiro de 1 a 5.";
  - given um texto com letras, when validar, then devolve `null`;
  - given `"  Estudar "`, when validar, then devolve `null`;
  - given `""` ou só espaços, when validar com a mensagem do campo, then devolve essa mensagem.
- **Validação:** testes passam (CA-03). Nada muda na tela.
- **Situação:** concluída.

### 2. Data de término

- **O que:** `validarData` com o Regex do formato, a checagem de data existente no calendário, a comparação até o minuto com o relógio injetado e a exceção da edição quando a data não mudou (RN-03, RN-04, RN-05).
- **Arquivos:** `ValidacaoTarefa.js` e `ValidacaoTarefa.test.js`.
- **Testes (escritos antes),** com o relógio fixo em 10/01/2030 10:00:
  - given `""`, when validar, then devolve "Informe a data de término.";
  - given `2030-13-10T18:00`, `2030-01-32T18:00`, `2030-01-10T24:00`, `2030-04-31T10:00`, `2029-02-29T10:00`, `10/01/2030 18:00` e `2030-01-10`, when validar, then devolve "Data de término inválida.";
  - given `2030-01-10T09:59`, when validar, then devolve "A data de término não pode ser anterior à data e hora atuais.";
  - given `2030-01-10T10:00` e `2030-01-10T10:01`, when validar, then devolve `null`;
  - given o relógio em 10:00:45 e a data `2030-01-10T10:00`, when validar, then devolve `null` (comparação até o minuto);
  - given uma data passada igual à `dataGravada`, when validar, then devolve `null`;
  - given uma data passada diferente da `dataGravada`, when validar, then devolve a mensagem da RN-04;
  - given uma data fora do formato igual à `dataGravada`, when validar, then devolve "Data de término inválida.".
- **Validação:** testes passam (CA-05, CA-06, CA-07). Nada muda na tela.
- **Situação:** concluída.

### 3. Validação completa

- **O que:** `validar(dados, dataGravada)` aplica as regras aos cinco campos e devolve todos os erros de uma vez (RN-01, RN-06).
- **Arquivos:** `ValidacaoTarefa.js` e `ValidacaoTarefa.test.js`.
- **Testes (escritos antes):**
  - given todos os campos válidos, when validar, then devolve `{}`;
  - given todos os campos vazios, when validar, then devolve os cinco erros com as mensagens de nome, descrição, data, prioridade e categoria;
  - given só a prioridade e a categoria inválidas, when validar, then devolve só essas duas chaves;
  - given uma data passada igual à `dataGravada`, when validar, then não há erro de data.
- **Validação:** testes passam. Nada muda na tela.
- **Situação:** concluída.

### 4. Ligação com o formulário

- **O que:** no envio, validar, mostrar as mensagens abaixo dos campos, marcar `aria-invalid`, focar o primeiro campo inválido e só gravar quando não houver erro. Na edição, passar a data gravada da tarefa como `dataGravada` (RN-01, RN-05, RN-07, RN-08).
- **Arquivos:**
  - `index.html`: `novalidate` no `#criarCardForm`, um elemento de mensagem abaixo de cada campo validado e o `<script src="ValidacaoTarefa.js">` antes do `main.js`;
  - `main.js`: validação no `submit` do formulário;
  - `style.css`: estilo do campo inválido e da mensagem.
- **Testes:** não há teste automatizado para a tela; a suíte inteira precisa continuar passando.
- **Validação manual:** CA-01, CA-02, CA-04 e CA-08 a CA-11. Conferir também que uma criação válida continua aparecendo no quadro e sobrevivendo à recarga.
- **Situação:** implementada, aguardando conferência do autor. O agente conferiu CA-01, CA-02, CA-04 e CA-08 a CA-11 no Chrome por script e o layout por captura de tela; a recarga e a interação com o teclado não foram conferidas.

### 5. Limpar os erros

- **O que:** o erro de um campo some no evento `input` daquele campo; "Criar nova tarefa" e o botão de editar de um card abrem o formulário sem erros (RN-09).
- **Arquivos:** `main.js`.
- **Testes:** suíte inteira continua passando.
- **Validação manual:** CA-12 e CA-13.
- **Situação:** implementada, aguardando conferência do autor. O agente conferiu CA-12 no Chrome com teclas reais no campo de prioridade e CA-13 por script, pelos dois caminhos de abertura.

### 6. Regressão e documentação

- **O que:** atualizar o `AGENTS.md` (classe nova, regras de validação, estrutura e testes), o `src/README.md` (seção sobre a validação, pedida pelo desafio) e a situação da spec e deste plano.
- **Arquivos:** `AGENTS.md`, `src/README.md`, `docs/feature/validacaoRegex/spec.md`, `docs/feature/validacaoRegex/plano.md`.
- **Validação:**
  - `node --test "src/test/javascript/**/*.test.js"` e `./gradlew build` passam;
  - todos os critérios de aceite repassados, dizendo como cada um foi verificado;
  - funcionalidades da seção "Impacto" da spec conferidas: criar, editar, remover, status em massa, alarmes e recarga;
  - nenhum arquivo fora do escopo alterado em relação à `main`.
- **Situação:** concluída. Resultado:
  - `node --test "src/test/javascript/**/*.test.js"`: 50 de 50; `./gradlew test --rerun`: sucesso (51 specs Spock).
  - Critérios por teste unitário: CA-03, CA-05, CA-06, CA-07. Pelo agente no Chrome, por script: CA-01, CA-02, CA-04, CA-08 a CA-11 e CA-13; CA-12 com teclas reais. Conferência do autor pendente para as tarefas 4 e 5.
  - Regressão no Chrome: criar em TODO, editar a prioridade (reordena), adicionar e excluir alarme, status em massa, recarga (dados mantidos) e remover. Tudo funcionou.
  - Escopo: em relação à `main`, além dos arquivos da feature, só entraram `.idea/vcs.xml`, a formatação de `ConfigTarefas.java` e a mudança de pasta das specs antigas, que já estavam pendentes antes da branch e foram commitadas pelo autor no primeiro commit.

## Pendências

- Push da branch para o GitHub, pedido pelo desafio: só com autorização do autor, depois da tarefa 6.
- Alterações que vieram da `main` sem commit e não são desta feature: `.idea/vcs.xml`, `src/main/java/org/example/ConfigTarefas.java` (só formatação) e `src/main/javascript/front_end/main.js` (uma linha em branco). O `main.js` será alterado na tarefa 4; a linha em branco vai junto, a menos que o autor a descarte ou a commite antes.
