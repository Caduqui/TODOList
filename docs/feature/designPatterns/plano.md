# Plano de implementação: Design Patterns no back-end

Implementa `docs/feature/designPatterns/spec.md`. Os códigos `RN-xx` e `CA-xx` são as regras e os critérios de aceite da spec.

## Decisões de implementação

| Tema | Decisão |
| --- | --- |
| Testes | Specs Spock, escritas antes do código. Ponto de partida: 96 testes passando |
| Observer | `ObservadorTarefas.statusAlterado(Tarefa tarefa, TarefaStatus statusAnterior)`; inscrição por `ConfigTarefas.adicionarObservador` |
| Strategy | `FiltroTarefa.aceita(Tarefa tarefa)`, interface funcional com as fábricas estáticas; uso por `ConfigTarefas.filtrar(FiltroTarefa filtro)` |
| Commits | O autor faz os commits, um por tarefa. O agente entrega a mensagem sugerida e para |

## Tarefas

### 1. Spec e plano

- **Arquivos:** `docs/feature/designPatterns/spec.md` e `plano.md`.
- **Situação:** concluída.

### 2. Observer na mudança de status

- **O que:** criar `ObservadorTarefas`; o `ConfigTarefas` passa a avisar os inscritos; o `ServicoAlarmes` implementa a interface; o `Main` faz a inscrição (RN-02, RN-03).
- **Arquivos:** criar `ObservadorTarefas`; alterar `ConfigTarefas`, `ServicoAlarmes`, `Main`, `ConfigTarefasSpec`, `ServicoAlarmesSpec` e `MenuTarefasSpec`.
- **Testes (escritos antes):**
  - mudar o status avisa todos os observadores, com a tarefa e o status anterior;
  - mesmo status ou id inexistente não avisa ninguém;
  - sair do `BACKLOG` dispara os pendentes só dentro da janela;
  - mudança que não parte do `BACKLOG` não dispara os pendentes.
- **Validação:** `./gradlew build` (CA-02, CA-03, CA-04).
- **Situação:** concluída.

### 3. Strategy e Static Factory Method nos filtros

- **O que:** criar `FiltroTarefa` com as três fábricas e trocar os três métodos de filtro por `filtrar` (RN-04, RN-05).
- **Arquivos:** criar `FiltroTarefa` e `FiltroTarefaSpec`; alterar `ConfigTarefas`, `MenuTarefas` e `ConfigTarefasSpec`.
- **Testes (escritos antes):**
  - cada fábrica aceita e recusa a tarefa certa, com a categoria ignorando maiúsculas e minúsculas;
  - `filtrar` devolve só as tarefas aceitas, na ordem da lista.
- **Validação:** `./gradlew build` (CA-05).
- **Situação:** concluída.

### 4. Regressão, documentação e entrega

- **O que:** comparar a saída do CLI com a da `main` (RN-01), atualizar a documentação e escrever o texto da entrega, com os padrões aplicados e o motivo de cada um.
- **Arquivos:** `AGENTS.md`, `src/README.md`, `spec.md`, `plano.md` e `docs/feature/designPatterns/entrega.md`.
- **Validação:** todos os testes passam e todos os critérios de aceite são repassados (CA-01, CA-06).
- **Situação:** concluída.
