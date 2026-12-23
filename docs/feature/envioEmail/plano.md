# Plano de implementação: lembrete de prazo por e-mail

Implementa `docs/feature/envioEmail/spec.md`. Os códigos `RN-xx` e `CA-xx` são as regras e os critérios de aceite da spec.

Situação: **aprovado; tarefas 1 a 8 implementadas; falta o autor confirmar o envio real (CA-08).**

## Decisões de implementação

| Tema | Decisão |
| --- | --- |
| Testes | `node:test` + `node:assert/strict`, nas pastas `model/` e `controller/` dos testes. View, `main.js` e CSS são conferidos manualmente |
| Organização do código | Quatro classes em `model/`, uma em `controller/` e uma em `view/`; o `main.js` só monta e liga |
| Dependências | Relógio, storage, `fetch` e espera entram pelo construtor. Nenhuma biblioteca nova |
| Ordem | Teste antes do código: escrever, ver falhar, implementar, ver passar, rodar a suíte inteira |
| Commits | O autor faz os commits, um por tarefa. O agente entrega a mensagem sugerida e para |

## Estrutura ao final

```
src/main/javascript/front_end/
├── index.html                        # formulário de configuração, mensagens e <script>
├── main.js                           # montagem e verificação periódica
├── style.css                         # formulário e mensagens
├── model/
│   ├── RegraLembrete.js              # novo
│   ├── RegistroLembretes.js          # novo
│   ├── ConfiguracaoEmail.js          # novo
│   └── ServicoEmail.js               # novo
├── view/
│   └── LembreteView.js               # novo
└── controller/
    └── LembreteController.js         # novo
src/test/javascript/front_end/
├── model/                            # um teste para cada classe nova
└── controller/
    └── LembreteController.test.js    # novo
AGENTS.md, src/README.md              # documentação
```

## Como rodar os testes

```bash
node --test "src/test/javascript/**/*.test.js"
```

Antes da feature, 103 testes passando. Nenhum teste chama o EmailJS de verdade.

## Tarefas

### 1. Plano no repositório

- **O que:** criar este plano e registrar na spec a aprovação e as premissas confirmadas.
- **Arquivos:** `docs/feature/envioEmail/plano.md` e `spec.md`.
- **Validação:** leitura do autor.
- **Situação:** concluída.

### 2. Regra do lembrete

- **O que:** `RegraLembrete`, com o relógio no construtor: término da tarefa, janela desde as 00:00 do dia anterior e tarefas que pedem lembrete agora (RN-01, RN-02).
- **Arquivos:** `model/RegraLembrete.js` e o teste.
- **Testes (escritos antes):**
  - given as três tarefas da semana, when verificar na segunda, na quarta e na sexta, then só a que termina no dia seguinte pede lembrete;
  - given uma tarefa que termina na terça às 18:00, when verificar nos quatro horários do CA-02, then só os dois de dentro da janela pedem;
  - given cada status, when verificar na janela, then só `DONE` fica de fora;
  - given término no dia 1º, when verificar no último dia do mês anterior, then pede lembrete;
  - given data `aaaa-mm-dd`, when verificar na véspera e no próprio dia, then pede; no dia seguinte, não.
- **Validação:** testes passam (CA-01, CA-02, CA-03).
- **Situação:** concluída.

### 3. Registro dos lembretes enviados

- **O que:** `RegistroLembretes`, com o storage no construtor: registrar e consultar por id da tarefa e data de término, em `todolist.lembretesEnviados` (RN-03, RN-13).
- **Arquivos:** `model/RegistroLembretes.js` e o teste.
- **Testes (escritos antes):**
  - given um lembrete registrado, when consultar em outra instância com o mesmo storage, then consta como enviado;
  - given a mesma tarefa com outra data de término, when consultar, then não consta;
  - given conteúdo gravado inválido, when consultar, then o registro começa vazio;
  - given storage que falha ou `null`, when registrar, then devolve `false` e o registro vale em memória.
- **Validação:** testes passam (parte do CA-04).
- **Situação:** concluída.

### 4. Configuração de e-mail

- **O que:** `ConfiguracaoEmail`, com o storage no construtor: validar, salvar, ler e apagar `todolist.configuracaoEmail` (RN-06, RN-07, RN-13).
- **Arquivos:** `model/ConfiguracaoEmail.js` e o teste.
- **Testes (escritos antes):**
  - given e-mail `sandubinha` e chave pública vazia, when validar, then devolve as duas mensagens;
  - given os quatro campos válidos, when validar, then não há erros;
  - given valores com espaços nas pontas, when salvar, then são gravados sem eles;
  - given uma configuração gravada, when apagar, then a leitura devolve `null`;
  - given conteúdo gravado inválido, when ler, then devolve `null`;
  - given storage que falha ou `null`, when salvar, then devolve `false` e a configuração vale em memória.
- **Validação:** testes passam (regras do CA-06).
- **Situação:** concluída.

### 5. Envio pelo EmailJS

- **O que:** `ServicoEmail`, com a função de requisição no construtor: montar os parâmetros do template e fazer o `POST` (RN-08, RN-09, RN-12).
- **Arquivos:** `model/ServicoEmail.js` e o teste.
- **Testes (escritos antes):**
  - given uma tarefa e a configuração, when enviar, then URL, método, cabeçalho e corpo são os da spec, sem `accessToken`;
  - given término com hora e sem hora, when montar os parâmetros, then `tarefa_termino` sai em `dd/mm/aaaa hh:mm` e em `dd/mm/aaaa`;
  - given resposta de erro ou falha de rede, when enviar, then devolve `false`; com sucesso, `true`.
- **Validação:** testes passam.
- **Situação:** concluída.

### 6. Controller dos lembretes

- **O que:** `LembreteController`: abrir, salvar e desativar a configuração; verificar as tarefas e enviar uma por vez, com 1,1 s entre os envios e nova tentativa após 15 minutos (RN-03, RN-04, RN-06, RN-07, RN-09 a RN-11).
- **Arquivos:** `controller/LembreteController.js` e o teste.
- **Testes (escritos antes):**
  - given nenhuma configuração, when verificar, then nada é enviado;
  - given três tarefas na janela, when verificar, then saem três envios em sequência, com a espera entre eles;
  - given um lembrete já enviado, when verificar de novo, then nada é enviado; com nova data na janela, sai outro;
  - given uma falha, when verificar após 1 e após 15 minutos, then só a segunda tenta de novo;
  - given uma falha, when salvar a configuração, then tenta de novo na hora;
  - given falha na primeira tarefa, when verificar, then a segunda é enviada;
  - given uma verificação em andamento, when verificar, then não começa outra;
  - given uma tarefa concluída ou removida durante a fila, when chega a vez dela, then não é enviada;
  - given configuração inválida, when salvar, then mostra os erros e não grava.
- **Validação:** testes passam (CA-04, CA-05, CA-07).
- **Situação:** concluída.

### 7. Tela e ligação

- **O que:** `LembreteView`, formulário e mensagens no `index.html`, estilos e montagem no `main.js`, com a verificação ao abrir e a cada 60 s (RN-04, RN-06, RN-07, RN-10).
- **Arquivos:** `view/LembreteView.js`, `index.html`, `style.css` e `main.js`.
- **Validação manual:**
  - formulário inválido mostra os erros nos campos e não grava (CA-06);
  - formulário válido grava e reaparece preenchido depois de recarregar;
  - "Desativar lembretes" apaga a configuração (CA-09);
  - uma tarefa com término amanhã gera a mensagem de sucesso ou de falha;
  - envio real, com a conta do autor (CA-08).
- **Situação:** implementada, aguardando conferência do autor e o envio real (CA-08).

### 8. Regressão e documentação

- **O que:** atualizar `AGENTS.md`, `src/README.md` e a situação da spec, com o passo a passo da conta e do template no EmailJS.
- **Arquivos:** esses documentos e este plano.
- **Validação:**
  - todos os testes passam;
  - critérios de aceite repassados um a um;
  - quadro, formulário de tarefa, alarmes e status em massa conferidos;
  - nenhum arquivo fora do escopo alterado.
- **Situação:** concluída, exceto o CA-08.

## Pendências

- O CA-08 depende da conta do autor no EmailJS, com o template usando os parâmetros da RN-08.
