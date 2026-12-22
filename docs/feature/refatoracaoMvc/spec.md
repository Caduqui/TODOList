# Spec: refatoração do TODOList em MVC

Branch: `feature/refatoracaoMvc` · Escopo: back-end Java (CLI), front-end e seus testes · Situação: **aguardando aprovação**

## 1. Contexto e objetivo

As classes Java ficam todas no pacote `org.example`, sem indicar o papel de cada uma. O `MenuTarefas` lê a entrada, imprime e também manipula tarefas e alarmes. No front-end, o `main.js` junta a tela, os eventos e as alterações na lista de tarefas.

O objetivo é dividir as duas partes em Model, View e Controller, preparando a futura migração para frameworks, sem mudar o que o usuário vê.

## 2. Regras

**RN-01: Comportamento mantido.** Textos, opções, ordem das tarefas, regras de domínio e mensagens de erro continuam iguais no CLI e no front-end.

**RN-02: Pacotes no back-end.** As classes ficam em `org.example.model`, `org.example.view` e `org.example.controller`. O `Main` continua em `org.example` e só monta os objetos.

**RN-03: Direção das dependências no back-end.** A view chama os controllers, e os controllers chamam o model. O model não importa view nem controller, e o controller não importa a view. A view pode ler objetos do model para exibi-los, mas só os altera por um controller.

**RN-04: Controllers do back-end.** `TarefaController`, `AlarmeController` e `CategoriaController` recebem valores já convertidos pela view. Eles não leem o teclado nem imprimem.

**RN-05: Categoria vira model.** `Tarefa.category` passa de `String` para `Categoria`. Ao criar ou editar uma tarefa, a categoria digitada é cadastrada se ainda não existir.

**RN-06: Apresentação fora do model.** O texto que descreve a tarefa no terminal sai de `Tarefa.toString` e vai para a view.

**RN-07: Pastas no front-end.** Os scripts ficam em `model/`, `view/` e `controller/`. O `main.js` só monta os objetos e inicia a página.

**RN-08: Papéis no front-end.** O model não acessa o DOM. A view desenha, lê os campos e avisa os eventos por funções recebidas do controller. O controller não acessa o DOM: altera o model, grava e pede à view que se atualize.

**RN-09: Dados preservados.** A chave `todolist.tarefas` e o formato gravado não mudam. No front-end, a categoria continua sendo um texto.

### Casos de borda

| Caso | Comportamento esperado |
| --- | --- |
| Categoria repetida com outra caixa (`Estudos`, `estudos`) | Há um só cadastro, e cada tarefa continua exibindo o texto que foi digitado para ela |
| Erro de entrada antes de a tarefa ser criada | Nem a tarefa nem a categoria são cadastradas |
| Última tarefa de uma categoria removida ou editada | A categoria continua cadastrada |
| Categoria vazia no CLI | Continua aceita, como hoje |

## 3. Critérios de aceite

- **CA-01:** a mesma sequência de entradas no CLI, com as dez opções e os erros de entrada, produz a mesma saída na `main` e nesta branch.
- **CA-02:** nenhum arquivo do pacote `model` importa `view` ou `controller`, e nenhum do pacote `controller` importa `view`.
- **CA-03:** os três controllers do back-end e os casos de borda das categorias têm teste automatizado.
- **CA-04:** no front-end, `document` só aparece em `view/` e no `main.js`.
- **CA-05:** o model novo e os controllers do front-end têm teste automatizado, com views falsas nos controllers.
- **CA-06:** no navegador, funcionam: criar, editar e remover tarefa, validação, status em massa, adicionar e excluir alarme, disparo de alarme e recarga da página.
- **CA-07:** `./gradlew build` e os testes do Node passam, sem dependência nova.

## 4. Impacto no que já existe

| Item | Impacto |
| --- | --- |
| `ConfigTarefas` | Passa a se chamar `RepositorioTarefas`: o papel dele é guardar tarefas, não configurar |
| Specs do back-end | Mudam de pacote junto com as classes |
| Testes do front-end | Mudam de pasta junto com as classes |
| Botões dos cards | Deixam o `onclick` com funções em `window` e passam a usar eventos registrados pela view |
| Dados salvos no navegador | Sem impacto |

## 5. Fora do escopo

- Opções de menu para categorias e cadastro de categorias no front-end.
- Integrar o front-end ao back-end, adicionar banco de dados ou framework.
- Corrigir os pontos de atenção do `AGENTS.md`, como o texto inserido no HTML sem escape.

## 6. Decisões

Confirmadas pelo autor:

- a branch sai da `main`, já com os Design Patterns;
- categorias com model e controller próprios, cadastradas automaticamente, sem mudar o menu;
- o front-end também é dividido em MVC.

Premissas a confirmar:

- `ConfigTarefas` é renomeado para `RepositorioTarefas`;
- a categoria sem tarefas continua cadastrada;
- `ServicoAlarmes`, `Agendador` e `AgendadorExecutor` ficam em `model`, sem um quarto pacote de serviços.
