Autor: Guilherme Lima Conte

Descrição:

Implementação do back-end do projeto TODO List.

**Tecnologias utilizadas:**

Java
Gradle como build tool
IntelliJ IDEA como IDE de desenvolvimento
Bibliotecas: java.util, java.time para manipular datas e java.net.http para chamar a API do Telegram
Serviços integrados: API de bots do Telegram (back-end) e EmailJS (front-end)

**Funcionalidades:**

Adicionar tarefa passando os parâmetros nome, descrição, data de vencimento, prioridade de 1 a 5, categoria
Listar todas as tarefas
Remover tarefa por ID
Atualizar o status de uma tarefa (BACKLOG, TODO, DOING ou DONE)
Toda tarefa nova começa no status BACKLOG
Filtro de tarefas por categoria prioridade e status
Rebalanceamento ao inserir uma nova tarefa, ordenando a lista por prioridade

Front-end:
Foi implementado um quadro kanban onde você pode organizar as tarefas pelo status BACKLOG, TODO, DOING, DONE. Toda tarefa nova começa no BACKLOG. É possível visualizar, criar e excluir uma tarefa. Todas as tarefas são ordenadas com base em seu nível de prioridade que vai de 1 até 5, sendo 5 o com a maior prioridade.
Estabeleci um banco de dados json apenas para ter algumas informações pré-estabelecidas durante o desenvolvimento e produção.

**Como executar:**

1. Clone o repositório:
   git clone git@github.com:Caduqui/TODOList.git

2. Localize o arquivo Main.java em `src/main/java/org/example`

3. Você pode clicar no ícone de play ao lado do método main ou pressionar shift + F10

Caso queira compilar e executar pelo terminal, a partir da raiz do projeto (no Windows, use `.\gradlew.bat`):

./gradlew build
java -cp build/classes/java/main org.example.Main

O `java` precisa ser da mesma versão, ou mais nova, que o JDK usado para compilar. Para sair do menu, escolha a opção 10.

O front-end precisa ser servido por HTTP, porque lê o `tarefas.json` com `fetch`: use o botão de abrir no navegador do IntelliJ sobre o `index.html` ou qualquer servidor estático apontando para `src/main/javascript/front_end/`.

**Alarme**

Cada alarme possui uma prioridade própria que condiz com seu tempo de antecedência para realizar os alertas.

No back-end foi criado a classe alarme que é responsável por armazenar a prioridade do alarme, identificar se ele já foi disparado e calcular sua antecedência. As regras de disparo ficam na classe ServicoAlarmes, e o agendamento utiliza ScheduledExecutorService, permitindo o "efeito" do alarme enquanto o programa roda normalmente.

Tarefas com status BACKLOG ou DONE não disparam alarme. Quando a tarefa sai do BACKLOG, os alarmes que ficaram pendentes voltam a valer.

No front-end cada tarefa possui um ícone para clicar no alarme e exibir uma caixa onde pode adicionar um novo alarme, verificar a lista de alarmes já adicionados e excluir alarmes.

**Persistência no local storage**

As tarefas e os alarmes do front-end ficam gravados no local storage do navegador, na chave todolist.tarefas. Toda alteração (criar, editar ou remover tarefa, mudar status, adicionar ou excluir alarme) é gravada na hora, e ao abrir a página o quadro volta como foi deixado.

O arquivo tarefas.json só é carregado na primeira visita. Para voltar aos dados iniciais, apague a chave todolist.tarefas nas ferramentas do navegador e recarregue a página.

Um alarme que já avisou não avisa de novo depois de recarregar a página. Se o navegador não conseguir gravar, o quadro continua funcionando e mostra um aviso de que as alterações não estão sendo salvas.

**Mudança de status de várias tarefas**

Cada card tem uma caixa de seleção. Marque as tarefas, de qualquer coluna, escolha o status em "Mover para" e clique em "Executar": todas as marcadas mudam de status de uma vez, e uma mensagem informa quantas foram movidas.

**Validação do formulário com Regex**

Ao clicar em "Adicionar Tarefa", tanto na criação quanto na edição, o formulário é validado com expressões regulares e JavaScript. Se algum campo estiver inválido, a tarefa não é salva e uma mensagem aparece logo abaixo do campo, que fica destacado em vermelho:

- Prioridade: precisa ser um número inteiro de 1 a 5, validado com o Regex ^[1-5]$.
- Data de término: obrigatória, validada com Regex no formato do campo (aaaa-mm-ddThh:mm), precisa existir no calendário e não pode ser anterior à data e hora atuais. Ao editar uma tarefa sem mudar a data, ela é aceita mesmo que já tenha vencido.
- Nome, descrição e categoria: não podem ficar vazios nem conter só espaços (Regex \S).

Todos os erros aparecem de uma vez, e o cursor vai para o primeiro campo inválido. A mensagem de um campo some assim que ele é corrigido. As regras ficam na classe ValidacaoTarefa, coberta por testes unitários.

Exemplo: ao criar uma tarefa com prioridade 7, aparece "A prioridade deve ser um número inteiro de 1 a 5."; trocando para 3, a tarefa é criada.

**Lembrete de prazo por e-mail**

O front-end envia um e-mail quando chega o dia anterior ao término de uma tarefa que não está em DONE. Cada tarefa recebe um único e-mail por data de término. O envio é feito pelo EmailJS (https://www.emailjs.com): a senha do e-mail fica na conta do EmailJS, e a página usa só a chave pública no lugar das credenciais.

Para configurar:

1. Crie uma conta no EmailJS e conecte um serviço de e-mail. Anote o Service ID.
2. Crie um template. No campo "To Email", use {{destinatario}}. No assunto e no texto, use {{tarefa_nome}}, {{tarefa_descricao}}, {{tarefa_termino}}, {{tarefa_prioridade}}, {{tarefa_categoria}} e {{tarefa_status}}. Anote o Template ID.
3. Copie a chave pública da conta. Nunca use a chave privada na página.
4. Na página, clique em "Configurar lembretes por e-mail", preencha os quatro campos e salve.

Para testar, crie uma tarefa com término amanhã: o e-mail sai em até um minuto, e uma mensagem na página informa se o envio deu certo. Se falhar, a tarefa é tentada de novo depois de 15 minutos, ou na hora ao salvar a configuração outra vez.

A configuração fica gravada só no navegador, e "Desativar lembretes" a apaga. Limitações: a página precisa estar aberta para enviar, a chave pública é visível no navegador e o plano grátis do EmailJS tem 200 requisições por mês.

**Mensagens no Telegram**

O back-end é integrado à API de bots do Telegram (https://core.telegram.org/bots/api) e envia mensagens automáticas em quatro situações:

- Tarefa criada: ao adicionar uma tarefa.
- Tarefa concluída: quando o status muda para DONE.
- Prazo vencendo: a partir do dia anterior ao término.
- Tarefa atrasada: quando o término passa e a tarefa não está em DONE.

Cada mensagem traz nome, descrição, término, prioridade, categoria e status. Prazo e atraso são verificados ao abrir o programa e a cada 60 segundos, e saem uma única vez por data de término.

Para configurar:

1. No Telegram, abra o @BotFather, envie /newbot e guarde o token do bot.
2. Abra a conversa com o seu bot e envie qualquer mensagem. Sem isso, ele não pode escrever para você.
3. No terminal (bash), a partir da raiz do projeto, defina o token. Ele não aparece na tela nem fica no histórico:

read -rsp "Token: " TELEGRAM_BOT_TOKEN && export TELEGRAM_BOT_TOKEN

4. Descubra o chat ID, que é o número em "chat":{"id":...}:

curl -s "https://api.telegram.org/bot$TELEGRAM_BOT_TOKEN/getUpdates"

5. Defina o chat ID e execute o programa no mesmo terminal:

export TELEGRAM_CHAT_ID=<número>
java -cp build/classes/java/main org.example.Main

No IntelliJ, as duas variáveis podem ser definidas em Run > Edit Configurations > Environment variables. Nunca coloque o token no repositório. Sem as variáveis, o programa funciona normalmente e avisa que o Telegram está desativado.

Para testar, crie uma tarefa com término amanhã: a mensagem de criação sai na hora, e a de prazo, em até um minuto. Com o término no passado, sai a de atraso.

O que foi necessário para dar suporte:

- `MensageiroTelegram` chama o método sendMessage com o `HttpClient` do próprio Java, sem dependência nova, e `ConfiguracaoTelegram` lê as credenciais das variáveis de ambiente.
- `FilaMensagens` envia em segundo plano, para não travar o menu, com 1,1 segundo entre as mensagens, porque o Telegram pede no máximo uma por segundo na mesma conversa.
- `RegraAviso` decide se a tarefa está perto do prazo ou atrasada, e `ServicoAvisos` evita repetições e tenta de novo após 15 minutos quando o envio de um aviso de prazo ou atraso falha.
- `RepositorioTarefas` passou a avisar os observadores também quando uma tarefa é criada, e a lista de tarefas pode ser lida em segundo plano com segurança.

Se um envio falhar, o motivo aparece no terminal, sem mostrar o token. Limitações: nada é enviado com o programa fechado, as tarefas do back-end ficam só em memória, e ao sair o programa espera no máximo 5 segundos pelas mensagens na fila.

**Testes**

Os testes do back-end ficam em `src/test/groovy/org/example` e usam Spock. Os do front-end ficam em `src/test/javascript/front_end` e usam o executor de testes que já vem no Node, sem instalar nada. Os dois seguem o formato given / when / then.

Para rodar, a partir da raiz do projeto:

./gradlew test
node --test "src/test/javascript/**/*.test.js"

**Refatoração (Clean Code)**

O código do back-end, do front-end e dos testes foi revisado com base em sete princípios do Clean Code. O comportamento do programa foi mantido; as únicas mudanças visíveis são mensagens de erro mais claras no CLI e a opção "10- Sair", que agora encerra o programa mesmo com alarmes agendados.

Nomes autoexplicativos:
- Métodos que não diziam o que faziam foram renomeados: `rebalance` virou `ordenarPorPrioridade`, `getTarefasCategoria` virou `filtrarPorCategoria`, `printTarefa` virou `imprimirTarefas`, `calcularHorario` virou `calcularHorarioDisparo`.
- No front-end, variáveis como `edicao`, `tarefaAlarmeSelecionado` e `buttoncriarCard` viraram `idTarefaEmEdicao`, `tarefaDoModalAlarme` e `botaoCriarTarefa`, e parâmetros de uma letra (`t`, `e`) ganharam nomes completos.

Funções pequenas, com uma responsabilidade:
- O `main` do CLI tinha cerca de 50 linhas com menu, leitura, `switch` e tratamento de erro juntos; agora tem um laço de poucas linhas, e cada parte ficou num método próprio (`executarOpcao`, `lerInteiro`, `lerData`, `lerStatus` etc.).
- `dispararAlarme` decidia se o alarme podia tocar e imprimia o aviso; agora a regra está em `podeDisparar` e a impressão em `exibirAviso`.
- No `main.js`, a função que desenhava o quadro também montava o HTML do card, e o envio do formulário lia, validava, criava ou editava, gravava e fechava. Elas foram divididas em funções como `criarCardTarefa`, `lerFormulario`, `criarTarefa`, `editarTarefa` e `abrirModalAlarme`.

Don't Repeat Yourself (DRY):
- A checagem de prioridade de 1 a 5 aparecia três vezes no Java; agora existe um único `Tarefa.validarPrioridade`, com as constantes `PRIORIDADE_MINIMA` e `PRIORIDADE_MAXIMA`.
- A leitura de números do teclado se repetia cinco vezes no `Main` e virou `lerInteiro`; a mensagem "Tarefa não encontrada" ficou numa constante; a lista de status exibida no menu passou a vir do próprio enum.
- A condição que decide se um alarme está na hora de tocar estava escrita de dois jeitos e ficou num só método, `estaNaJanelaDeDisparo`.
- No front-end, a busca de tarefa por id se repetia três vezes e virou `buscarTarefa`, e a tabela de antecedência dos alarmes deixou de ser copiada no `main.js`.

Comentários só quando necessários:
- Saíram os comentários que só repetiam o código, que passou a se explicar pelos nomes. Ficou o que explica um porquê não óbvio (o `Date` do JavaScript transforma 31/04 em 01/05 em vez de falhar) e as atribuições dos ícones exigidas pela licença.

Tratamento de erros:
- O CLI capturava qualquer `Exception` e mostrava mensagens técnicas, como `For input string: "abc"` ou `No enum constant org.example.Tarefa.TarefaStatus.FEITO`. Agora cada tipo de erro tem uma mensagem para quem usa: "Valor inválido: digite um número inteiro.", "Data inválida: use o formato dd/MM/aaaa HH:mm." e "Status inválido: use BACKLOG, TODO, DOING, DONE.".
- A busca de tarefa por id devolve `Optional` em vez de `null`.
- O fim da entrada (Ctrl+D) encerra o CLI; antes, o menu repetia "Erro: No line found" sem parar.

Testagem:
- As regras de alarme do front-end saíram do `main.js`, onde não tinham teste, para a classe `RegraAlarme`, coberta por testes unitários.
- O `ConfigTarefas` passou a receber o relógio (`Clock`) de fora, e os testes de alarme deixaram de depender da hora em que rodam: agora conferem os limites exatos da janela de disparo.
- Testes repetidos foram unidos em testes parametrizados, e entraram testes para o encerramento do agendador de alarmes.

Regra do escoteiro:
- Código morto removido, `==` trocado por `===`, ponto e vírgula padronizado, indentação corrigida, idioma da página ajustado para `pt-BR`, CSS duplicado removido, erros de digitação corrigidos ("próxima") e este README atualizado com o caminho e os comandos corretos.

**Refatoração (SOLID)**

O back-end foi revisado com base nos cinco princípios SOLID. O que o usuário vê no terminal não mudou: a mesma sequência de entradas foi executada antes e depois, com saídas idênticas.

S, responsabilidade única:
- `ConfigTarefas` guardava as tarefas, agendava alarmes, decidia se disparavam e imprimia o aviso. Agora cuida só das tarefas, e as regras de alarme ficam em `ServicoAlarmes`.
- `Main` juntava menu, leitura do teclado e ações. Agora só monta os objetos: `EntradaConsole` lê e converte o que é digitado, e `MenuTarefas` cuida das opções.

O, aberto/fechado:
- Uma opção nova no menu exigia mudar o texto e o `switch`. Agora é um item na lista de `OpcaoMenu`, com número, rótulo e ação, mais o método da ação.
- Cada `TarefaStatus` declara se permite alarme. Um status novo não exige mexer na regra de disparo.

L, substituição de Liskov:
- Não há herança entre classes, então não havia o que corrigir. As novas interfaces respeitam o princípio: `ServicoAlarmes` funciona igual com as implementações reais e com as simuladas nos testes.

I, segregação de interface:
- `Agendador` e `NotificadorAlarme` têm um método cada. O `encerrar` ficou só em `AgendadorExecutor`, porque o serviço de alarmes não precisa dele.
- `Alarme.calcularHorarioDisparo` recebia a tarefa inteira para usar só a data. Agora recebe o vencimento, e `Alarme` não depende mais de `Tarefa`.

D, inversão de dependência:
- `ConfigTarefas` criava o `ScheduledExecutorService` e escrevia direto no `System.out`. Agora `ServicoAlarmes` recebe as interfaces `Agendador` e `NotificadorAlarme` pelo construtor, e só o `Main` escolhe as implementações.

O que não foi aplicado, e por quê:
- Não foi criada uma classe `Categoria`: a categoria é um texto sem regra própria, e não havia objeto acoplado.
- Não foram criadas interfaces para classes com uma só implementação que já são testáveis.
- O front-end não foi alterado: suas classes já recebem o relógio e o storage pelo construtor.

Efeito nos testes: o aviso e o disparo agendado, que não eram verificados, agora são testados sem esperar o relógio, e o menu ganhou testes. O back-end passou de 59 para 96 testes.

**Refatoração (Design Patterns)**

O back-end recebeu padrões de projeto em dois pontos que dificultavam a evolução do programa. O que o usuário vê no terminal não mudou: a mesma sequência de entradas foi executada antes e depois, com saídas idênticas.

- **Observer:** o `ConfigTarefas` avisa quem estiver inscrito quando o status de uma tarefa muda, pela interface `ObservadorTarefas`, e não conhece mais os alarmes. O `ServicoAlarmes` é um dos inscritos.
- **Strategy:** os três métodos de filtro viraram um só, `filtrar`, que recebe o critério como um `FiltroTarefa`.
- **Static Factory Method:** os critérios são criados por `FiltroTarefa.porCategoria`, `porPrioridade` e `porStatus`.

O motivo de cada padrão, e os que foram avaliados e não aplicados, estão em `docs/feature/designPatterns/entrega.md`. O back-end passou de 96 para 106 testes.

**Refatoração (MVC)**

O back-end e o front-end foram divididos em Models, Views e Controllers, preparando a futura migração para frameworks. O que o usuário vê não mudou.

- **Model:** os dados e as regras. No Java, tarefas, alarmes, categorias e os repositórios; no front-end, a lista de tarefas, a gravação, a validação e as regras de alarme.
- **View:** o que aparece e o que é digitado. No Java, o menu do terminal; no front-end, o quadro, o formulário, a barra de status em massa e o modal de alarmes.
- **Controller:** recebe o pedido da View e aciona o Model. `TarefaController` e `AlarmeController` existem nas duas partes, e `CategoriaController` só no back-end.

`ConfigTarefas` passou a se chamar `RepositorioTarefas`; as seções acima usam o nome da época. A categoria, que era um texto, virou a classe `Categoria`, cadastrada automaticamente ao criar ou editar uma tarefa.

As principais correções e o ganho de cada uma estão em `docs/feature/refatoracaoMvc/entrega.md`. O back-end passou de 106 para 135 testes, e o front-end, de 60 para 103.

**Comentários sobre a solução:**

Utilizei todos os atributos privados para maior prática dos métodos getters e setters, por estar utilizando tipos genéricos me aprovetei para usar o for-each e deixando a estrutura de repetição muito mais limpa.
Tive que utilizar localDate e DateTimeFormatter para formatar a data para o nosso tipo dd/mm/aaaa.
Para os filtros por categoria, status e prioridade utilizei da biblioteca stream.Collectors