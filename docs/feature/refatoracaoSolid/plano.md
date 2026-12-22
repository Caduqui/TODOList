# Plano de implementação: refatoração SOLID do back-end

Implementa `docs/feature/refatoracaoSolid/spec.md`. Situação: **concluído**.

## Tarefas

| # | O que | Arquivos | Regras |
| --- | --- | --- | --- |
| 1 | `TarefaStatus` diz se permite alarme; `Alarme` calcula o horário a partir do vencimento | `Tarefa`, `Alarme` | RN-03, RN-05 |
| 2 | Interface do aviso e versão para console | `NotificadorAlarme`, `NotificadorConsole` | RN-04 |
| 3 | Interface do agendamento e versão com executor | `Agendador`, `AgendadorExecutor` | RN-04, RN-05 |
| 4 | Regras de alarme fora de `ConfigTarefas` | `ServicoAlarmes`, `ConfigTarefas` | RN-02 |
| 5 | Leitura e conversão fora do `Main` | `EntradaConsole` | RN-02 |
| 6 | Menu com lista de opções; `Main` só monta os objetos | `MenuTarefas`, `OpcaoMenu`, `Main` | RN-02, RN-03 |
| 7 | Regressão e documentação | `AGENTS.md`, `src/README.md` | RN-01 |

## Validação

- `./gradlew build`: 96 testes passando (eram 59).
- Sessão roteirizada no CLI antes e depois, cobrindo as dez opções e os erros de entrada: saídas idênticas.
