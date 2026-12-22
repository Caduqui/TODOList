# Entrega: Design Patterns no TODOList

Refatoração do back-end Java com dois problemas como alvo: o acoplamento entre tarefas e alarmes e a repetição nos filtros. O que o usuário vê no terminal não mudou.

## Padrões aplicados

### 1. Observer

- **Onde:** interface `ObservadorTarefas`. O `ConfigTarefas` avisa, o `ServicoAlarmes` observa e o `Main` faz a inscrição.
- **Problema:** o `ConfigTarefas`, que guarda as tarefas, recebia o `ServicoAlarmes` no construtor e decidia quando disparar os alarmes pendentes.
- **Como melhorou:**
  - o `ConfigTarefas` não conhece mais os alarmes: só avisa que o status mudou;
  - a regra "saiu do `BACKLOG`, dispara os pendentes" ficou junto das outras regras de alarme;
  - uma reação nova, como um histórico de mudanças, é uma classe nova inscrita no `Main`, sem alterar o `ConfigTarefas`;
  - os testes do `ConfigTarefas` não precisam mais montar agendador, notificador e relógio.

### 2. Strategy

- **Onde:** interface `FiltroTarefa`, usada por `ConfigTarefas.filtrar`.
- **Problema:** `filtrarPorCategoria`, `filtrarPorPrioridade` e `filtrarPorStatus` repetiam a mesma busca e só mudavam a condição.
- **Como melhorou:**
  - a busca está escrita uma única vez, e o critério chega como parâmetro;
  - um critério novo, como "tarefas vencidas", não altera o `ConfigTarefas`;
  - cada critério é testado sozinho, sem montar uma lista de tarefas.

### 3. Static Factory Method

- **Onde:** `FiltroTarefa.porCategoria`, `porPrioridade` e `porStatus`.
- **Problema:** com o Strategy, cada ponto do código poderia escrever a própria condição, e detalhes como ignorar maiúsculas na categoria se espalhariam.
- **Como melhorou:**
  - a criação dos critérios fica em um só lugar;
  - o nome diz a intenção: `filtrar(FiltroTarefa.porStatus(status))`.

É a versão simples de fábrica, com métodos estáticos, e não o Factory Method com herança.

## Padrões que o projeto já usava

- **Command:** `OpcaoMenu` guarda número, rótulo e ação de cada opção, e o menu executa a escolhida sem saber o que ela faz.
- **Injeção de dependências:** as classes recebem pelo construtor o que usam, e só o `Main` escolhe as implementações.

## Padrões avaliados e não aplicados

- **Singleton:** criaria estado global e atrapalharia os testes. O `Main` já cria uma única instância de cada objeto.
- **Factory para `Tarefa`:** a tarefa só é criada em um ponto do código.
- **Template Method:** não há algoritmos com o mesmo esqueleto que justifiquem herança.

## Verificação

- **Testes:** `./gradlew build` passa com 106 testes no back-end. Eram 96 antes da refatoração.
- **Execução:** a mesma sequência de entradas, com as dez opções do menu, um alarme disparando e entradas inválidas, foi executada na versão da `main` e nesta. As saídas são idênticas.
- **Dependências:** nenhuma nova.
