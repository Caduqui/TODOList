# Plano de implementação: refatoração em MVC

Implementa `docs/feature/refatoracaoMvc/spec.md`. Os códigos `RN-xx` e `CA-xx` são as regras e os critérios de aceite da spec.

## Decisões de implementação

| Tema | Decisão |
| --- | --- |
| Testes | Spock e `node:test`, escritos antes do código. Ponto de partida: 106 testes no back-end e 60 no front-end |
| Movimentação | `git mv`, para preservar o histórico dos arquivos |
| Commits | O autor faz os commits, um por tarefa. O agente entrega a mensagem sugerida e para |

## Estrutura ao final

```
src/main/java/org/example/
├── Main.java
├── model/       Tarefa, Alarme, Categoria, RepositorioTarefas, RepositorioCategorias,
│                FiltroTarefa, ObservadorTarefas, ServicoAlarmes, Agendador,
│                AgendadorExecutor, NotificadorAlarme
├── view/        MenuTarefas, OpcaoMenu, EntradaConsole, FormatadorTarefa, NotificadorConsole
└── controller/  TarefaController, AlarmeController, CategoriaController

src/main/javascript/front_end/
├── index.html, style.css, tarefas.json, assets/
├── main.js
├── model/       ListaTarefas, ArmazenamentoTarefas, SelecaoTarefas,
│                MudancaStatusEmMassa, ValidacaoTarefa, RegraAlarme
├── view/        QuadroView, FormularioTarefaView, AcaoMassaView, AlarmeView
└── controller/  TarefaController, AlarmeController
```

Os testes seguem as mesmas pastas em `src/test/`.

## Tarefas

### 1. Spec e plano

- **Arquivos:** `docs/feature/refatoracaoMvc/spec.md` e `plano.md`.
- **Situação:** aguardando aprovação.

### 2. Back-end: pacotes `model` e `view`

- **O que:** mover as classes e as specs para os pacotes e renomear `ConfigTarefas` para `RepositorioTarefas` (RN-02).
- **Arquivos:** todas as classes Java e specs, só em pacote, imports e no nome renomeado.
- **Validação:** `./gradlew build`, com os mesmos 106 testes.
- **Situação:** pendente.

### 3. Back-end: controllers de tarefa e alarme

- **O que:** criar `TarefaController` e `AlarmeController`; o `MenuTarefas` passa a usar só os controllers; o texto da tarefa vai para `FormatadorTarefa` (RN-03, RN-04, RN-06).
- **Arquivos:** criar as três classes e suas specs; alterar `MenuTarefas`, `Tarefa`, `Main`, `MenuTarefasSpec` e `TarefaSpec`.
- **Testes:** criar, listar, filtrar, editar, remover e mudar status pelo controller, incluindo id inexistente; adicionar alarme; texto da tarefa igual ao atual.
- **Validação:** `./gradlew build` (CA-02).
- **Situação:** pendente.

### 4. Back-end: categorias

- **O que:** criar `Categoria`, `RepositorioCategorias` e `CategoriaController`; `Tarefa.category` passa a ser `Categoria` (RN-05).
- **Arquivos:** criar as três classes e suas specs; alterar `Tarefa`, `FiltroTarefa`, `RepositorioTarefas`, `TarefaController`, `MenuTarefas`, `FormatadorTarefa`, `Main` e as specs afetadas.
- **Testes:** os casos de borda da spec.
- **Validação:** `./gradlew build` e comparação da saída do CLI com a da `main` (CA-01, CA-03).
- **Situação:** pendente.

### 5. Front-end: pasta `model` e `ListaTarefas`

- **O que:** mover as cinco classes e seus testes; levar para `ListaTarefas` o que o `main.js` faz com a lista: criar, editar, remover, buscar, ordenar, normalizar o seed e adicionar ou excluir alarme (RN-07, RN-08, RN-09).
- **Arquivos:** as cinco classes e seus testes, `ListaTarefas.js` e seu teste, `index.html` e `main.js`.
- **Validação:** testes do Node e conferência no navegador.
- **Situação:** pendente.

### 6. Front-end: views

- **O que:** levar o acesso ao DOM do `main.js` para as quatro views, que recebem as funções de evento (RN-08).
- **Arquivos:** as quatro views, `index.html` e `main.js`.
- **Validação:** conferência no navegador; as views não têm teste automatizado, porque o projeto não tem DOM nos testes (CA-04).
- **Situação:** pendente.

### 7. Front-end: controllers

- **O que:** criar `TarefaController` e `AlarmeController`; o `main.js` só monta os objetos (RN-07, RN-08).
- **Arquivos:** os dois controllers e seus testes, `index.html` e `main.js`.
- **Testes:** com views e storage falsos: formulário inválido não grava; criar, editar e remover gravam e redesenham; status em massa limpa a seleção; alarme disparado é gravado e avisado uma vez.
- **Validação:** testes do Node e conferência no navegador (CA-05, CA-06).
- **Situação:** pendente.

### 8. Regressão, documentação e entrega

- **O que:** repassar os critérios de aceite, executar o programa e os testes, atualizar a documentação e escrever o texto da entrega, com as principais correções e o que melhorou em termos de MVC.
- **Arquivos:** `AGENTS.md`, `src/README.md`, `spec.md`, `plano.md` e `docs/feature/refatoracaoMvc/entrega.md`.
- **Validação:** CA-01 a CA-07.
- **Situação:** pendente.
