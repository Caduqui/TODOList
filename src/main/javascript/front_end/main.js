const INTERVALO_VERIFICACAO_ALARMES_MS = 60 * 1000;
const INTERVALO_VERIFICACAO_LEMBRETES_MS = 60 * 1000;

const relogio = () => new Date();
const storage = obterStorageSeDisponivel();
const listaTarefas = new ListaTarefas(relogio);
const regraAlarme = new RegraAlarme(relogio);

const quadroView = new QuadroView();
const formularioView = new FormularioTarefaView();
const acaoMassaView = new AcaoMassaView();
const alarmeView = new AlarmeView(regraAlarme);
const lembreteView = new LembreteView();

const tarefaController = new TarefaController({
    listaTarefas,
    armazenamento: new ArmazenamentoTarefas(storage),
    selecao: new SelecaoTarefas(),
    mudancaStatus: new MudancaStatusEmMassa(),
    validacao: new ValidacaoTarefa(relogio),
    quadroView,
    formularioView,
    acaoMassaView,
    buscarTarefasIniciais: () => fetch("tarefas.json").then(resposta => resposta.json())
});
const alarmeController = new AlarmeController({
    listaTarefas,
    regraAlarme,
    alarmeView,
    salvarTarefas: () => tarefaController.salvar()
});
const lembreteController = new LembreteController({
    listaTarefas,
    regraLembrete: new RegraLembrete(relogio),
    registro: new RegistroLembretes(storage),
    configuracao: new ConfiguracaoEmail(storage),
    servicoEmail: new ServicoEmail((url, opcoes) => fetch(url, opcoes)),
    lembreteView,
    relogio,
    esperar: milissegundos => new Promise(resolver => setTimeout(resolver, milissegundos)),
    avisarFalhaAoGravar: () => quadroView.mostrarAvisoStorage(true)
});

function obterStorageSeDisponivel() {
    try {
        return localStorage;
    } catch (erro) {
        return null;
    }
}

quadroView.registrarEventos({
    aoSelecionar: (id, marcada) => tarefaController.alternarSelecao(id, marcada),
    aoEditar: id => tarefaController.prepararEdicao(id),
    aoRemover: id => tarefaController.remover(id),
    aoAbrirAlarmes: id => alarmeController.abrir(id)
});
formularioView.registrarEventos({
    aoClicarEmCriar: () => tarefaController.alternarFormulario(),
    aoEnviar: dadosTarefa => tarefaController.enviarFormulario(dadosTarefa)
});
acaoMassaView.registrarEventos({
    aoExecutar: statusDestino => tarefaController.mudarStatusDasSelecionadas(statusDestino)
});
alarmeView.registrarEventos({
    aoAdicionar: prioridade => alarmeController.adicionar(prioridade),
    aoExcluir: idAlarme => alarmeController.remover(idAlarme),
    aoCancelar: () => alarmeController.fechar()
});

lembreteView.registrarEventos({
    aoAlternarConfiguracao: () => lembreteController.alternarConfiguracao(),
    aoSalvar: dados => lembreteController.salvarConfiguracao(dados),
    aoDesativar: () => lembreteController.desativar()
});

tarefaController.iniciar().then(() => {
    alarmeController.verificar();
    lembreteController.verificar();
});
setInterval(() => alarmeController.verificar(), INTERVALO_VERIFICACAO_ALARMES_MS);
setInterval(() => lembreteController.verificar(), INTERVALO_VERIFICACAO_LEMBRETES_MS);
