const INTERVALO_VERIFICACAO_ALARMES_MS = 60 * 1000;

const relogio = () => new Date();
const listaTarefas = new ListaTarefas(relogio);
const regraAlarme = new RegraAlarme(relogio);

const quadroView = new QuadroView();
const formularioView = new FormularioTarefaView();
const acaoMassaView = new AcaoMassaView();
const alarmeView = new AlarmeView(regraAlarme);

const tarefaController = new TarefaController({
    listaTarefas,
    armazenamento: new ArmazenamentoTarefas(obterStorageSeDisponivel()),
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

tarefaController.iniciar().then(() => alarmeController.verificar());
setInterval(() => alarmeController.verificar(), INTERVALO_VERIFICACAO_ALARMES_MS);
