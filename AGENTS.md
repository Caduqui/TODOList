# AGENTS.md

Guia para agentes de código que trabalham neste repositório. Leia antes de alterar qualquer arquivo.

## Visão geral

TODOList é um gerenciador de tarefas com duas partes **independentes** (não há integração entre elas), cada uma dividida em Model, View e Controller:

- **Back-end (Java, CLI):** menu interativo no terminal. Os dados ficam só em memória e se perdem ao encerrar. A opção `10- Sair` (ou o fim da entrada) para o agendador de alarmes e encerra o processo.
- **Front-end (HTML/CSS/JS puro):** quadro kanban com colunas `BACKLOG`, `TODO`, `DOING` e `DONE`. As tarefas e seus alarmes ficam gravados no local storage do navegador; o `tarefas.json` só é lido na primeira visita.

### Funcionalidades existentes

| Funcionalidade | CLI (Java) | Front-end |
| --- | --- | --- |
| Adicionar tarefa (nome, descrição, vencimento, prioridade 1–5, categoria) | sim | sim |
| Listar tarefas | sim | sim (kanban) |
| Remover tarefa por ID | sim | sim |
| Editar tarefa (nome, descrição, vencimento, prioridade, categoria) | sim | sim |
| Atualizar status (`BACKLOG`, `TODO`, `DOING`, `DONE`) | sim | sim (via edição) |
| Filtrar por categoria, prioridade e status | sim | não |
| Ordenação por prioridade (5 = mais alta, vem primeiro) | sim | sim |
| Alarmes por tarefa (adicionar e disparar) | sim | sim |
| Listar e excluir alarmes | não | sim |
| Persistência das tarefas e dos alarmes (local storage) | não | sim |
| Mudar o status de várias tarefas de uma vez | não | sim |
| Validação do formulário de tarefa com Regex e mensagens de erro | não | sim |
| Lembrete de prazo por e-mail (EmailJS) | não | sim |
| Mensagens no Telegram (criada, concluída, prazo e atraso) | sim | não |

### Regras de domínio

- Prioridade da tarefa: inteiro de 1 a 5; a lista é sempre reordenada de forma decrescente. A faixa está em `Tarefa.java` (constantes `PRIORIDADE_MINIMA` e `PRIORIDADE_MAXIMA`, usadas por `validarPrioridade`), no Regex `^[1-5]$` de `ValidacaoTarefa.js` e no `min`/`max` de `#input_prioridade` em `index.html`; uma mudança precisa ser feita nos três lugares.
- Status, nesta ordem: `BACKLOG`, `TODO`, `DOING`, `DONE`.
- Status inicial de toda tarefa: `BACKLOG`. No front-end o formulário abre em `BACKLOG` e deixa escolher outro; no CLI não há escolha na criação.
- Categoria: no CLI, a categoria digitada ao criar ou editar uma tarefa é cadastrada se ainda não existir, sem diferenciar maiúsculas. A tarefa mantém o texto digitado, e a categoria continua cadastrada mesmo sem tarefas. No front-end a categoria é só um texto.
- Alarme: tem prioridade própria de 1 a 5, que define a antecedência em relação ao vencimento:

  | Prioridade | 1 | 2 | 3 | 4 | 5 |
  | --- | --- | --- | --- | --- | --- |
  | Horas antes | 2 | 4 | 6 | 12 | 24 |

  Essa tabela está duplicada em `Alarme.java` (`getHorasAntecedencia`), `RegraAlarme.js` (`HORAS_ANTECEDENCIA_POR_PRIORIDADE`) e nas `<option>` de `#alarme_prioridade` em `index.html`. Qualquer mudança precisa ser feita nos três lugares.
- Um alarme dispara uma única vez, só antes do vencimento, e nunca para tarefas em `BACKLOG` ou `DONE`. Um alarme em silêncio não é marcado como disparado.
- Quando a tarefa sai de `BACKLOG`, os alarmes pendentes voltam a valer: o CLI reconfere na hora (`RepositorioTarefas.atualizarStatus` avisa os `ObservadorTarefas` inscritos, e o `ServicoAlarmes`, inscrito no `Main`, dispara os pendentes); o front-end, na verificação periódica de `AlarmeController.verificar` (a cada 60 s), que usa `RegraAlarme.alarmesParaDisparar`.
- A janela de disparo é `horário do alarme ≤ agora < vencimento`: no CLI em `ServicoAlarmes.estaNaJanelaDeDisparo`, no front-end em `RegraAlarme.estaNaJanelaDeDisparo`.
- Os valores de status estão repetidos em vários lugares e precisam mudar juntos: enum `TarefaStatus` em `Tarefa.java`, em que cada status declara se permite alarme (a `EntradaConsole` monta a lista de status exibida a partir do enum); `id` das colunas e `<option>` de `#input_status` e `#acao_massa_status` em `index.html`; `STATUS_INICIAL` em `ListaTarefas.js`; e `STATUS_SEM_ALARME` em `RegraAlarme.js`.

### Regras do front-end: persistência e status em massa

- **Onde grava:** a lista inteira de tarefas, com seus alarmes, vai como array JSON para a chave `todolist.tarefas` do local storage.
- **Quando grava:** a cada alteração, sem botão de salvar: criar, editar ou remover tarefa, mudar status em massa, adicionar ou excluir alarme e disparo de alarme.
- **Carga ao abrir:** chave com um array válido, mesmo vazio, é usada como está e o seed não é lido. Chave ausente ou com conteúdo inválido carrega o `tarefas.json` e grava. Quadro vazio é um estado válido: o seed não volta sozinho.
- **Alarmes:** o campo `disparado` é persistido, então no front-end um alarme avisa uma única vez, mesmo depois de recarregar.
- **Falha ao gravar:** a página segue funcionando em memória e mostra o aviso `#aviso_storage`.
- **Status em massa:** o usuário marca os cards pelo checkbox, escolhe o destino em "Mover para" e clica em "Executar". Só muda o status de quem difere do destino, e nenhum outro campo é alterado. A seleção vale enquanto a página está aberta, não é gravada e é limpa depois de executar.

A especificação completa está em `docs/feature/persistenciaLocalStorage/spec.md` e o plano de implementação em `docs/feature/persistenciaLocalStorage/plano.md`.

### Regras do front-end: validação do formulário de tarefa

- **Quando valida:** ao enviar o formulário de criar ou editar tarefa. Com qualquer erro, nada é gravado e o formulário fica aberto com o que foi digitado. Tarefas já gravadas e o seed não são validados na carga.
- **Prioridade:** Regex `^[1-5]$`.
- **Data de término:** obrigatória, Regex do formato `aaaa-mm-ddThh:mm` do `datetime-local`, data existente no calendário e não anterior à data e hora atuais, comparando até o minuto (o minuto atual é aceito). Na edição, se a data não mudou em relação à gravada, a comparação com agora não é feita: uma tarefa vencida pode ser editada sem adiar o vencimento.
- **Nome, descrição e categoria:** ao menos um caractere que não seja espaço (Regex `\S`). O valor é gravado como foi digitado, sem `trim`.
- **Status:** não é validado; o seletor só oferece os quatro valores.
- **Mensagens:** abaixo de cada campo (`#erro_nome`, `#erro_descricao`, `#erro_data`, `#erro_prioridade`, `#erro_categoria`), todas de uma vez, com `aria-invalid` no campo e foco no primeiro inválido. O formulário tem `novalidate`: os balões nativos do navegador não aparecem. O erro de um campo some ao digitar nele, e abrir o formulário (criar ou editar) começa sem erros.
- **Onde fica:** as regras e os textos das mensagens estão em `ValidacaoTarefa.js`; o `TarefaController.js` valida o envio e a `FormularioTarefaView.js` mostra os erros (`CAMPOS`, `mostrarErros`).

Spec e plano em `docs/feature/validacaoRegex/`.

### Regras do front-end: lembrete por e-mail

- **Quando envia:** um e-mail por tarefa e data de término, das 00:00 do dia anterior até antes do término, se o status não for `DONE`. `BACKLOG` também recebe, ao contrário dos alarmes. Data sem hora vale até o fim do dia. A regra está em `RegraLembrete.js`.
- **Quando verifica:** ao abrir a página, a cada 60 s e ao salvar a configuração. Com a página fechada, nada é enviado.
- **Envio:** `ServicoEmail.js` faz `POST` ao EmailJS por `fetch`, sem SDK. Os envios saem um por vez, com 1,1 s de espera, porque o EmailJS aceita 1 requisição por segundo. Após uma falha, a tarefa espera 15 minutos; recarregar ou salvar a configuração libera na hora.
- **Configuração:** destinatário, Service ID, Template ID e chave pública, digitados na página e gravados em `todolist.configuracaoEmail`. Sem configuração, nada é enviado.
- **Enviados:** ficam em `todolist.lembretesEnviados`, identificados por id da tarefa e data de término.
- **Credenciais:** nunca peça, grave ou envie a senha do e-mail nem a chave privada do EmailJS, e não coloque identificadores reais no repositório.
- **Template:** os nomes dos parâmetros (`destinatario`, `tarefa_nome` etc.) são usados no template da conta do EmailJS; renomeá-los em `ServicoEmail.js` quebra os templates já criados.

Spec e plano em `docs/feature/envioEmail/`.

### Regras do back-end: mensagens no Telegram

- **Quando envia:** tarefa criada, tarefa que passa para `DONE`, prazo próximo (das 00:00 do dia anterior até antes do término) e atraso (a partir do término). Prazo e atraso valem para tudo que não esteja em `DONE`, incluindo `BACKLOG`, ao contrário dos alarmes. A regra está em `RegraAviso.java`.
- **Quando verifica:** prazo e atraso, ao iniciar o CLI e a cada 60 s. Cada um sai uma vez por tarefa e data de término; o registro fica em memória, em `ServicoAvisos`.
- **Envio:** `MensageiroTelegram` faz `POST` ao `sendMessage` com o `HttpClient` do Java, em texto puro e sem dependência. A `FilaMensagens` envia em segundo plano, com 1,1 s entre as mensagens, porque o Telegram pede no máximo uma por segundo na mesma conversa.
- **Falha:** o motivo aparece no terminal. Prazo e atraso são tentados de novo após 15 minutos; criação e conclusão, não.
- **Configuração:** variáveis de ambiente `TELEGRAM_BOT_TOKEN` e `TELEGRAM_CHAT_ID`. Sem elas, nada é enviado e o CLI mostra que o Telegram está desativado.
- **Encerramento:** ao sair, o CLI espera até 5 s pelas mensagens na fila; o que sobrar é descartado.
- **Credenciais:** nunca peça, imprima ou grave o token, nem o coloque em mensagem de erro, teste ou documento. Os testes usam um servidor HTTP local.

Spec e plano em `docs/feature/integracaoTelegram/`.

## Stack e estrutura

- **Java 25** (JDK configurado no IntelliJ), sem dependências de runtime. O `build.gradle` não fixa a versão do Java: no terminal, o Gradle usa o JDK do `JAVA_HOME` (verificado com o 17).
- **Gradle 9.6.0** via wrapper, apenas com o plugin `groovy` (não há plugin `application`). O código de produção continua em Java; o Groovy é usado só nos testes.
- **Testes de back-end:** Spock 2.5 (`spock-bom 2.5-groovy-5.0`) sobre a JUnit Platform (`junit-bom 6.0.0`), configurados em `build.gradle`.
- **Front-end:** HTML, CSS e JavaScript puros. Sem npm, sem bundler, sem framework, sem módulos ES.
- **Testes de front-end:** executor de testes que já vem no Node (`node --test`), sem dependências. Verificado com o Node 24.
- IDE: IntelliJ IDEA.

```
TODOList/
├── build.gradle, settings.gradle     # build Gradle (Groovy DSL)
├── gradlew, gradlew.bat, gradle/     # wrapper
├── docs/
│   └── feature/                      # uma pasta por feature, com spec.md e plano.md
│       ├── persistenciaLocalStorage/ # coluna BACKLOG (Parte A) e local storage + status em massa (Parte B)
│       ├── validacaoRegex/           # validação do formulário de tarefa com Regex
│       ├── envioEmail/               # lembrete de prazo por e-mail com o EmailJS
│       ├── integracaoTelegram/       # mensagens automáticas do back-end no Telegram
│       ├── refatoracaoSolid/         # refatoração do back-end com base em SOLID
│       ├── designPatterns/           # Observer e Strategy no back-end, com o texto da entrega
│       └── refatoracaoMvc/           # divisão em Model, View e Controller, com o texto da entrega
└── src/
    ├── README.md                     # README do projeto (fica em src/, não na raiz)
    ├── main/
    │   ├── java/org/example/
    │   │   ├── Main.java                 # monta os objetos e inicia o menu
    │   │   ├── model/
    │   │   │   ├── Tarefa.java               # modelo + enum TarefaStatus
    │   │   │   ├── Alarme.java               # modelo do alarme e cálculo de antecedência
    │   │   │   ├── Categoria.java            # record: nome, comparado sem diferenciar maiúsculas
    │   │   │   ├── RepositorioTarefas.java   # lista de tarefas, filtro e ordenação
    │   │   │   ├── RepositorioCategorias.java    # categorias cadastradas, sem repetição
    │   │   │   ├── FiltroTarefa.java         # interface: critério de filtro, com as fábricas dos existentes
    │   │   │   ├── ObservadorTarefas.java    # interface: reagir à criação e à mudança de status de uma tarefa
    │   │   │   ├── ServicoAlarmes.java       # quando agendar e disparar alarmes (relógio injetável)
    │   │   │   ├── Agendador.java            # interface: executar uma ação depois de uma espera
    │   │   │   ├── AgendadorExecutor.java    # Agendador com ScheduledExecutorService
    │   │   │   ├── NotificadorAlarme.java    # interface: avisar que um alarme tocou
    │   │   │   ├── TipoAviso.java            # enum: os quatro avisos do Telegram e seus títulos
    │   │   │   ├── RegraAviso.java           # se a tarefa pede aviso de prazo ou de atraso agora
    │   │   │   ├── MensagemTarefa.java       # texto da mensagem enviada
    │   │   │   ├── ServicoAvisos.java        # quando enviar cada aviso, sem repetição e com nova tentativa
    │   │   │   ├── FilaMensagens.java        # envios em segundo plano, um por vez
    │   │   │   ├── Mensageiro.java           # interface: enviar um texto
    │   │   │   ├── MensageiroTelegram.java   # Mensageiro que chama a API do Telegram
    │   │   │   ├── ConfiguracaoTelegram.java # record: token e chat ID, lidos do ambiente
    │   │   │   ├── FalhaEnvioException.java  # envio que não deu certo, com o motivo
    │   │   │   └── NotificadorFalha.java     # interface: avisar que um envio falhou
    │   │   ├── view/
    │   │   │   ├── MenuTarefas.java          # opções do menu e mensagens ao usuário
    │   │   │   ├── OpcaoMenu.java            # record: número, rótulo e ação de uma opção
    │   │   │   ├── EntradaConsole.java       # leitura e conversão do que é digitado
    │   │   │   ├── FormatadorTarefa.java     # texto da tarefa no terminal
    │   │   │   ├── NotificadorConsole.java   # NotificadorAlarme que escreve no terminal
    │   │   │   └── NotificadorFalhaConsole.java  # NotificadorFalha que escreve no terminal
    │   │   └── controller/
    │   │       ├── TarefaController.java     # operações sobre tarefas
    │   │       ├── AlarmeController.java     # adicionar alarme a uma tarefa
    │   │       └── CategoriaController.java  # cadastrar e listar categorias
    │   └── javascript/front_end/
    │       ├── index.html                # kanban, barra de ação em massa, formulário de tarefa e modal de alarme
    │       ├── main.js                   # monta os objetos e liga os eventos das views aos controllers
    │       ├── model/
    │       │   ├── ListaTarefas.js           # tarefas e alarmes em memória: criar, editar, remover, ordenar
    │       │   ├── ArmazenamentoTarefas.js   # leitura e gravação da lista no local storage
    │       │   ├── SelecaoTarefas.js         # ids das tarefas marcadas e texto do contador
    │       │   ├── MudancaStatusEmMassa.js   # troca de status das marcadas e mensagem de resumo
    │       │   ├── ValidacaoTarefa.js        # regras de validação do formulário de tarefa e mensagens de erro
    │       │   ├── RegraAlarme.js            # antecedência, horário de disparo e quais alarmes disparar agora
    │       │   ├── RegraLembrete.js          # quais tarefas pedem lembrete por e-mail agora
    │       │   ├── RegistroLembretes.js      # lembretes já enviados, no local storage
    │       │   ├── ConfiguracaoEmail.js      # validação e gravação dos dados do EmailJS
    │       │   └── ServicoEmail.js           # requisição de envio ao EmailJS
    │       ├── view/
    │       │   ├── QuadroView.js             # cards do kanban e aviso de falha ao gravar
    │       │   ├── FormularioTarefaView.js   # formulário de tarefa e erros por campo
    │       │   ├── AcaoMassaView.js          # contador, botão e mensagem do status em massa
    │       │   ├── AlarmeView.js             # modal de alarmes e aviso de disparo
    │       │   └── LembreteView.js           # modal de configuração de e-mail e mensagens de envio
    │       ├── controller/
    │       │   ├── TarefaController.js       # carga, formulário, remoção, seleção, status em massa e gravação
    │       │   ├── AlarmeController.js       # modal de alarmes e verificação dos disparos
    │       │   └── LembreteController.js     # configuração de e-mail, fila de envio e nova tentativa
    │       ├── style.css
    │       ├── tarefas.json              # dados iniciais (seed), lidos só na primeira visita
    │       └── assets/                   # ícones PNG (editar, lixeira, alarme)
    └── test/
        ├── groovy/org/example/           # specs Spock, nas mesmas pastas: model/, view/ e controller/
        └── javascript/front_end/         # testes unitários, nas mesmas pastas: model/ e controller/
```

## Como executar e testar

Comandos a partir da raiz do repositório. No PowerShell use `.\gradlew.bat`; no bash, `./gradlew`.

```bash
# compilar (também roda os testes)
./gradlew build

# executar o CLI (não existe a task `gradlew run`)
java -cp build/classes/java/main org.example.Main

# rodar apenas os testes do back-end (Spock)
./gradlew test

# rodar os testes do front-end
node --test "src/test/javascript/**/*.test.js"
```

- O `java` usado para executar precisa ser da mesma versão (ou mais nova) que o JDK que compilou. Neste ambiente o `java` do `PATH` é o 1.8 e falha com `UnsupportedClassVersionError`; `$JAVA_HOME/bin/java -cp build/classes/java/main org.example.Main` funciona (verificado).
- Pelo IntelliJ: abrir `Main.java` e executar o método `main` (Shift+F10).
- **Testes do back-end:** `./gradlew test` roda as specs Spock de `src/test/groovy/org/example/` (193 testes, contando cada linha de `where:`; verificado com sucesso). Os relatórios ficam em `build/reports/tests/test/index.html`. O `Main`, que só monta os objetos, não tem teste automatizado; o menu é coberto por `MenuTarefasSpec`.
- **Testes de front-end:** testes unitários cobrem as classes de `model/` e `controller/`, 173 testes ao todo (verificado), sem nenhuma chamada real ao EmailJS. O padrão precisa ir entre aspas; passar só a pasta (`node --test src/test/javascript/`) não funciona no Node 24. As views e o `main.js` não têm teste automatizado: a verificação deles é manual no navegador.
- **Front-end:** precisa ser servido por HTTP, porque o `main.js` usa `fetch("tarefas.json")` e isso falha ao abrir o `index.html` direto do disco (`file://`). Use o servidor embutido do IntelliJ (botão de abrir no navegador sobre o `index.html`) ou qualquer servidor estático apontando para `src/main/javascript/front_end/`.
- **Dados no navegador:** para conferir o que está gravado, abra DevTools → Application → Local Storage. Para voltar ao seed, apague a chave `todolist.tarefas` e recarregue; alterar o `tarefas.json` não reflete em um navegador que já tem a chave.

### Pontos de atenção conhecidos

- Formatos de data diferentes: o CLI lê `dd/MM/yyyy HH:mm`; o formulário do front usa `datetime-local` (`yyyy-MM-ddTHH:mm`); o seed em `tarefas.json` traz só a data (`yyyy-MM-dd`). Por isso, ao editar uma tarefa do seed, o campo de data abre vazio e a validação exige uma data nova.
- IDs: no Java vêm de um contador estático em `Tarefa`; no front, de `Date.now()`.
- O texto das tarefas é inserido no HTML sem escape (`innerHTML`). Com a persistência, um conteúdo malformado digitado em uma tarefa volta a cada abertura da página.
- Um alarme já disparado não é rearmado quando a data da tarefa é editada, nem no front-end nem no CLI (`RepositorioTarefas.editarTarefa`).
- No CLI, remover uma tarefa não cancela os alarmes já agendados dela, e editar o vencimento não os reagenda: eles ainda podem disparar no horário antigo.
- Abas abertas ao mesmo tempo não se sincronizam: vale a última gravação no local storage.
- A chave pública do EmailJS é visível no navegador: quem a copiar pode disparar o template da conta e gastar a cota (200 requisições por mês no plano grátis).
- Com duas abas abertas, o mesmo lembrete por e-mail pode sair duas vezes.
- No CLI, a verificação de prazos lê a tarefa em outra thread: durante uma edição, uma mensagem do Telegram pode misturar valores antigos e novos.
- A validação do formulário existe só no front-end: o CLI aceita vencimento no passado e texto só com espaços.

Esses pontos são registro de contexto, não tarefas. Não os corrija fora do escopo pedido.

## Convenções

### Geral

- Código, mensagens ao usuário e commits em **português**.
- Indentação de 4 espaços em Java, JS, HTML e CSS.
- Comentários só para o porquê que o código não mostra (uma exceção, um contorno, um valor que parece errado mas é intencional) e para atribuições exigidas por licença. Nomes claros no lugar de comentários que descrevem o que o código faz.
- Commits curtos e descritivos, um por tarefa. Os mais recentes usam prefixo: `feat:` para funcionalidade (`feat: adiciona classe SelecaoTarefas`), `refactor:` para refatoração sem mudança de comportamento, `fix:` para correção e `docs:` para documentação; os mais antigos não têm prefixo (`Implementação do alarme`). Branches de feature como `feature/<nome>`; a branch principal é `main`.

### Java

- Pacotes `model`, `view` e `controller` em `org.example`; uma classe pública por arquivo.
- A view chama os controllers, e os controllers chamam o model. O `model` não importa `view` nem `controller`, e o `controller` não importa `view`. A view lê objetos do model para exibi-los, mas só os altera por um controller.
- Controllers recebem valores já convertidos: não leem o teclado nem imprimem.
- Toda classe começa com o bloco Javadoc `@author Guilherme Lima Conte`.
- Classes em PascalCase e métodos em camelCase, ambos em português (`RepositorioTarefas`, `adicionarTarefa`, `buscarTarefaPorId`).
- Os atributos de `Tarefa` são em inglês (`name`, `description`, `date`, `priority`, `category`, `status`) e os de `Alarme` em português (`prioridade`, `disparado`). Mantenha o padrão de cada classe; não renomeie.
- Atributos sempre `private`, expostos por getters/setters. Listas são devolvidas como cópia (`new ArrayList<>(...)`).
- Validação no construtor com `IllegalArgumentException` e mensagem em português. Faixas de valores em constantes (`PRIORIDADE_MINIMA`, `PRIORIDADE_MAXIMA`), não em números soltos.
- Busca que pode não encontrar devolve `Optional`, não `null` (`buscarTarefaPorId`).
- O que depende da hora recebe um `java.time.Clock` (`ServicoAlarmes`); o `Main` passa o relógio do sistema. Nada de `LocalDateTime.now()` sem relógio.
- Filtro novo: uma fábrica estática em `FiltroTarefa` (`porCategoria`, `porStatus`), usada com `RepositorioTarefas.filtrar`; não crie outro método de filtro em `RepositorioTarefas`.
- Reação nova à criação ou à mudança de status de tarefa: uma classe que implementa `ObservadorTarefas`, inscrita no `Main` com `adicionarObservador`; o `RepositorioTarefas` não conhece quem observa.
- Separação de responsabilidades: `Main` só monta os objetos; `MenuTarefas` cuida das opções e mensagens (um método `private` por opção; os erros de entrada são tratados em `executarOpcaoEscolhida`); `EntradaConsole` lê e converte; os controllers recebem os pedidos do menu; `RepositorioTarefas` e `RepositorioCategorias` guardam os dados; `ServicoAlarmes` tem as regras de alarme; `ServicoAvisos` decide os envios ao Telegram; `Tarefa` e `Alarme` são modelos.
- Dependências entram pelo construtor. O que toca o mundo externo (tempo de espera, aviso) fica atrás de uma interface pequena; não crie interface para classe com uma só implementação que já é testável.
- Opção nova do menu: um `OpcaoMenu` na lista de `MenuTarefas` e o método da ação.

### Front-end

- Sem `import`/`export`: os arquivos são carregados por `<script>` no fim do `body`, na ordem `model/`, `view/`, `controller/` e `main.js`.
- Uma classe por arquivo, em `model/`, `view/` ou `controller/`, com o arquivo nomeado como a classe, em PascalCase e em português (`ArmazenamentoTarefas.js`). Métodos em camelCase e em português.
- Cada arquivo de `model/` e `controller/` termina com `if (typeof module !== "undefined") { module.exports = { NomeDaClasse }; }`. O trecho só tem efeito no Node e permite o `require` nos testes.
- Só as classes de `view/` acessam o DOM. O que vem de fora, como o storage, entra pelo construtor, para o teste poder passar um falso.
- A view desenha, lê os campos e avisa os eventos pelas funções recebidas em `registrarEventos`. O controller altera o model, grava e pede à view que se atualize. O `main.js` só monta os objetos e liga os eventos.
- `const`/`let`, funções em camelCase e em português (`mostrarTarefas`, `prepararEdicao`).
- As tarefas ficam em `ListaTarefas`; depois de alterá-las, o `TarefaController` chama `salvarEAtualizarQuadro()` (ou `salvar()`, quando o quadro não muda). Uma alteração que não passa por `salvar()` se perde na recarga.
- Os elementos fixos da página são buscados no construtor da view que os usa.
- Constantes de uma classe ficam como campos `static` dela, não no topo do arquivo: sem módulos ES, um `const` de topo vira global na página.
- Nada de `onclick` no HTML nem de funções em `window`. Nos cards, os cliques são tratados no card inteiro, pelo atributo `data-evento` do botão, porque o texto da tarefa entra sem escape e pode esconder os botões.
- Renderização com `createElement` + template strings em `innerHTML`.
- Objetos de tarefa usam as mesmas chaves do modelo Java: `id`, `name`, `description`, `date`, `priority`, `category`, `status`, `alarmes`. Alarmes: `id`, `prioridade`, `disparado`.
- IDs e classes HTML/CSS em português, em sua maioria `snake_case` (`input_nome`, `cards_container`, `alarme_container`), com alguns em camelCase já existentes (`criarCardForm`, `buttonCriarCard`). Siga o padrão do elemento vizinho.
- Os `id` das colunas do kanban (`BACKLOG`, `TODO`, `DOING`, `DONE`) são iguais aos valores de `status`; `QuadroView.mostrarTarefas` depende disso.

### Testes de back-end

- Uma spec Spock `NomeDaClasseSpec.groovy` por classe, em `src/test/groovy/org/example/`, estendendo `spock.lang.Specification`, com o mesmo bloco Javadoc `@author` das classes Java.
- Nome de cada feature method em português, entre aspas, descrevendo o comportamento (`def "editar a prioridade reordena a lista"()`).
- Corpo dividido pelos blocos `given:`, `when:` e `then:`, cada um com uma descrição em português; casos parametrizados com `where:` e `#variavel` no nome.
- `Mock()` e `Stub()` só de interfaces (`Agendador`, `NotificadorAlarme`, `NotificadorFalha`, `Mensageiro`, `ObservadorTarefas`): simular classes exigiria uma dependência nova.
- Teste antes do código, como no front-end.

### Testes de front-end

- Um arquivo `NomeDaClasse.test.js` por classe, em `src/test/javascript/front_end/`, usando `node:test` e `node:assert/strict`.
- Um `describe` para a classe e outro para cada método.
- Nome de cada teste no formato `given ..., when ..., then ...`, e corpo dividido pelos comentários `// given`, `// when` e `// then`.
- Teste antes do código: escrever o teste, vê-lo falhar, implementar, vê-lo passar.

## Restrições

Não faça nada disto sem pedir antes:

- Alterar ou remover funcionalidades existentes fora do escopo da feature solicitada, incluindo corrigir os pontos de atenção listados acima.
- Refatorar, reformatar, renomear ou traduzir código que não faz parte da tarefa.
- Mudar regras de domínio (faixa de prioridade, ordenação, valores de status, status inicial, regras de disparo ou tabela de antecedência dos alarmes) além do que está previsto na spec da feature (`docs/feature/<nome>/spec.md`).
- Renomear atributos de `Tarefa`/`Alarme` ou chaves dos objetos JSON/JS.
- Renomear as chaves `todolist.tarefas`, `todolist.configuracaoEmail` e `todolist.lembretesEnviados` ou mudar o formato do que é gravado nelas: isso inutiliza os dados já salvos nos navegadores.
- Adicionar dependências, plugins Gradle, frameworks ou ferramentas de build (npm, bundlers, Spring etc.).
- Integrar o front-end ao back-end ou criar camada de persistência além do que a feature pedir.
- Mudar a estrutura de pastas ou o nome do pacote.
- Editar `tarefas.json`, os arquivos em `assets/`, o Gradle wrapper, o `.gitignore` ou qualquer coisa em `.idea/`.
- Fazer commit, push, criar/trocar de branch ou reescrever histórico.

Sempre:

- Mantenha a mudança mínima e restrita aos arquivos da feature.
- Rode `./gradlew build` depois de alterar código Java e informe o resultado.
- Rode `node --test "src/test/javascript/**/*.test.js"` depois de alterar o front-end e informe o resultado.
- Ao mexer no front-end, diga o que foi verificado manualmente e o que não foi.
- Se encontrar um bug ou inconsistência fora do escopo, relate em vez de corrigir.
- Em caso de dúvida sobre o escopo, pergunte.
