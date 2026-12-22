# Spec: refatoração SOLID do back-end

Branch: `feature/refatoracaoSolid` · Escopo: back-end Java (CLI) e seus testes · Situação: **implementada**

## 1. Contexto e objetivo

O `ConfigTarefas` guardava as tarefas, agendava alarmes, decidia se disparavam e imprimia o aviso. O `Main` juntava menu, leitura do teclado e ações, com objetos estáticos que impediam testá-lo. O objetivo é separar essas responsabilidades conforme os princípios SOLID, sem mudar o que o usuário vê.

## 2. Regras

**RN-01 — Comportamento mantido.** Textos, ordem das opções, regras de domínio e mensagens de erro do CLI continuam iguais.
**RN-02 — Responsabilidade única.** Tarefas, alarmes, leitura do teclado, menu e aviso ficam em classes separadas.
**RN-03 — Aberto/fechado.** Uma opção nova do menu é um item na lista de opções. Um status novo declara se permite alarme.
**RN-04 — Inversão de dependência.** A regra de alarmes depende das interfaces `Agendador` e `NotificadorAlarme`; só o `Main` escolhe as implementações.
**RN-05 — Interfaces mínimas.** Cada interface tem só o que o `ServicoAlarmes` usa. `encerrar` fica no `AgendadorExecutor`, porque só o `Main` precisa dele.

## 3. Critérios de aceite

- **CA-01:** a mesma sequência de entradas produz a mesma saída antes e depois. Verificado comparando as duas versões.
- **CA-02:** o aviso e o disparo agendado são testados sem esperar o relógio. Verificado em `ServicoAlarmesSpec`.
- **CA-03:** todas as opções do menu têm teste automatizado. Verificado em `MenuTarefasSpec`.
- **CA-04:** nenhuma dependência nova.

## 4. Princípios não aplicados

- **Liskov:** não há herança entre classes. O princípio vale para as implementações das duas interfaces: o `ServicoAlarmes` funciona com as reais e com as dos testes.
- **Classe `Categoria`:** a categoria é um `String` sem regra própria; não há objeto acoplado para injetar.
- **Interface para `ConfigTarefas`, `ServicoAlarmes` e `EntradaConsole`:** cada uma tem uma só implementação e já é testável como está.

## 5. Fora do escopo

- Front-end: as classes já recebem relógio e storage pelo construtor. O `main.js` ainda acumula responsabilidades, mas não tem teste automatizado.
- Cancelar o alarme de tarefa removida e reagendar o de tarefa com vencimento editado: seria mudança de comportamento.
- Trocar o contador estático de ids de `Tarefa`.
