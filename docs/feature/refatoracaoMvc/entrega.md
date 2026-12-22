# Entrega: refatoração do TODOList em MVC

O back-end Java e o front-end JavaScript foram divididos em Models, Views e Controllers. O que o usuário vê e os dados salvos no navegador não mudaram.

## Divisão

| | Back-end (`org.example`) | Front-end (`front_end/`) |
| --- | --- | --- |
| **Model** | `Tarefa`, `Alarme`, `Categoria`, `RepositorioTarefas`, `RepositorioCategorias`, `FiltroTarefa`, `ServicoAlarmes` e as interfaces de apoio | `ListaTarefas`, `ArmazenamentoTarefas`, `SelecaoTarefas`, `MudancaStatusEmMassa`, `ValidacaoTarefa`, `RegraAlarme` |
| **View** | `MenuTarefas`, `OpcaoMenu`, `EntradaConsole`, `FormatadorTarefa`, `NotificadorConsole` | `QuadroView`, `FormularioTarefaView`, `AcaoMassaView`, `AlarmeView` |
| **Controller** | `TarefaController`, `AlarmeController`, `CategoriaController` | `TarefaController`, `AlarmeController` |

O `Main` e o `main.js` só montam os objetos. As duas partes continuam independentes: o terminal é a View do back-end, e o front-end, que será a View do sistema quando houver integração, ganhou a própria divisão.

## Principais correções

1. **Pacotes por papel.** Todas as classes Java ficavam em `org.example`. Agora o pacote diz o papel de cada uma.
2. **O menu não altera mais os dados.** O `MenuTarefas` criava tarefas e alarmes e acessava a lista diretamente. Agora lê, mostra e chama os controllers.
3. **Categoria virou um objeto.** Era um texto dentro da tarefa. Agora tem model e controller, e uma categoria nova é cadastrada ao criar ou editar uma tarefa.
4. **Texto da tela fora do model.** O texto da tarefa no terminal saiu de `Tarefa.toString` e foi para `FormatadorTarefa`, na View.
5. **`ConfigTarefas` virou `RepositorioTarefas`.** A classe guarda tarefas, não configura nada.
6. **`main.js` dividido.** Tinha 421 linhas com tela, eventos e regras juntos. Ficou com 58, e cada parte foi para a sua camada.
7. **Sem funções globais no HTML.** Os botões dos cards chamavam funções em `window` por `onclick`. Agora a View registra os eventos e avisa o Controller.

## Como o código melhorou em termos de MVC

- **Dependências em um só sentido no back-end:** a View chama o Controller, que chama o Model. O Model não conhece os outros dois, e o Controller não conhece a View.
- **Trocar a interface não mexe nas regras:** os controllers Java recebem valores prontos, sem ler o teclado nem imprimir. Uma API REST poderia usar o mesmo Model.
- **Caminho para os frameworks:** os controllers e repositórios têm papel parecido com o de `@RestController` e `@Repository` no Spring, e as views do front-end podem virar componentes.
- **Mais código testável:** o fluxo do front-end, antes no `main.js` e sem testes, agora é testado com views falsas, sem navegador.