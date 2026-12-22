# Spec: Design Patterns no back-end

Branch: `feature/designPatterns` · Escopo: back-end Java (CLI) e seus testes · Situação: **aprovada, em implementação**

## 1. Contexto e objetivo

Depois da refatoração SOLID, restam dois pontos em que uma funcionalidade nova obriga a alterar o `ConfigTarefas`:

- **Alarmes:** ele recebe o `ServicoAlarmes` e decide, em `atualizarStatus`, quando os alarmes pendentes disparam. Outra reação à mudança de status, como um histórico, aumentaria essa classe.
- **Filtros:** `filtrarPorCategoria`, `filtrarPorPrioridade` e `filtrarPorStatus` repetem a mesma busca e só diferem na condição. Cada filtro novo exige outro método.

O objetivo é resolver os dois com padrões de projeto, sem mudar o que o usuário vê.

## 2. Regras

**RN-01 — Comportamento mantido.** Textos, opções do menu, ordem das tarefas, regras de domínio e mensagens de erro do CLI continuam iguais.

**RN-02 — Observer na mudança de status.** O `ConfigTarefas` avisa os observadores inscritos, por meio da interface `ObservadorTarefas`, e não conhece o `ServicoAlarmes`. O aviso leva a tarefa, já com o status novo, e o status anterior.

**RN-03 — A regra de alarme fica no serviço de alarmes.** O `ServicoAlarmes` é um observador e decide sozinho que a saída do `BACKLOG` dispara os pendentes. O `Main` faz a inscrição.

**RN-04 — Strategy nos filtros.** Cada critério é um `FiltroTarefa`. O `ConfigTarefas` tem um único método de filtro, que recebe o critério.

**RN-05 — Static Factory Method nos filtros.** Os critérios existentes são criados por `FiltroTarefa.porCategoria`, `porPrioridade` e `porStatus`. A categoria continua ignorando maiúsculas e minúsculas.

### Casos de borda

| Caso | Comportamento esperado |
| --- | --- |
| Status atualizado para o mesmo valor | Nenhum observador é avisado |
| Id inexistente em `atualizarStatus` | Devolve `false` e nenhum observador é avisado |
| Nenhum observador inscrito | O status muda normalmente |
| Mais de um observador | Todos são avisados, na ordem de inscrição |

## 3. Critérios de aceite

- **CA-01:** a mesma sequência de entradas no CLI produz a mesma saída na `main` e nesta branch.
- **CA-02:** `ConfigTarefas` não menciona `ServicoAlarmes` nem `Alarme`.
- **CA-03:** os casos de borda dos observadores têm teste automatizado.
- **CA-04:** a janela de disparo na saída do `BACKLOG` continua coberta por teste, agora em `ServicoAlarmesSpec`.
- **CA-05:** cada critério de filtro tem teste próprio, sem depender do `ConfigTarefas`.
- **CA-06:** `./gradlew build` passa, sem dependência nova.

## 4. Padrões que não serão aplicados

- **Command:** já existe em `OpcaoMenu`, que guarda a ação de cada opção do menu.
- **Singleton:** criaria estado global e atrapalharia os testes; o `Main` já cria uma instância de cada objeto.
- **Factory para `Tarefa`:** a tarefa só é criada em um ponto do código de produção.
- **Template Method:** não há algoritmos com o mesmo esqueleto que justifiquem herança.

## 5. Fora do escopo

- Front-end.
- Funcionalidades novas, como histórico, filtros novos ou combinação de filtros.
- Cancelar o alarme de tarefa removida e reagendar o de tarefa com vencimento editado: seria mudança de comportamento.

## 6. Decisões

- Os dois padrões, o escopo e a criação da branch a partir da `main` foram aprovados pelo autor.
- `ObservadorTarefas` começa com uma só implementação. A interface se justifica por inverter a dependência entre tarefas e alarmes.
