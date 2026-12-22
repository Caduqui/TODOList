const INTERVALO_VERIFICACAO_ALARMES_MS = 60 * 1000;

const listaTarefas = new ListaTarefas(() => new Date());
const armazenamento = new ArmazenamentoTarefas(obterStorageSeDisponivel());
const selecao = new SelecaoTarefas();
const mudancaStatus = new MudancaStatusEmMassa();
const validacao = new ValidacaoTarefa(() => new Date());
const regraAlarme = new RegraAlarme(() => new Date());

const quadroView = new QuadroView();
const formularioView = new FormularioTarefaView();
const acaoMassaView = new AcaoMassaView();
const alarmeView = new AlarmeView(regraAlarme);

let idTarefaEmEdicao = null;
let tarefaDoModalAlarme = null;

function obterStorageSeDisponivel() {
    try {
        return localStorage;
    } catch (erro) {
        return null;
    }
}

function iniciar() {
    const tarefasSalvas = armazenamento.carregar();

    if (tarefasSalvas === null) {
        carregarTarefasIniciais();
        return;
    }

    listaTarefas.carregar(tarefasSalvas);
    atualizarQuadro();
    verificarAlarmes();
}

function carregarTarefasIniciais() {
    fetch("tarefas.json")
        .then(resposta => resposta.json())
        .then(tarefas => {
            listaTarefas.carregarIniciais(tarefas);
            salvarEAtualizarQuadro();
            verificarAlarmes();
        })
        .catch(erro => console.error("Erro ao carregar json: ", erro));
}

function salvarTarefas() {
    const salvou = armazenamento.salvar(listaTarefas.todas());

    quadroView.mostrarAvisoStorage(!salvou);
}

function salvarEAtualizarQuadro() {
    salvarTarefas();
    atualizarQuadro();
}

function atualizarQuadro() {
    quadroView.mostrarTarefas(listaTarefas.todas(), selecao.ids());
    atualizarBarraSelecao();
}

function atualizarBarraSelecao() {
    acaoMassaView.mostrarSelecao(selecao.textoContador(), selecao.quantidade() > 0);
}

function removerTarefa(id) {
    listaTarefas.remover(id);
    selecao.remover(id);
    salvarEAtualizarQuadro();
}

function alternarSelecao(id, marcada) {
    selecao.alternar(id, marcada);
    acaoMassaView.mostrarMensagem("");
    atualizarBarraSelecao();
}

function executarMudancaStatusEmMassa(statusDestino) {
    if (selecao.quantidade() === 0) {
        return;
    }

    const alteradas = mudancaStatus.aplicar(listaTarefas.todas(), selecao.ids(), statusDestino);

    selecao.limpar();
    salvarEAtualizarQuadro();
    acaoMassaView.mostrarMensagem(mudancaStatus.resumo(alteradas, statusDestino));
}

function alternarFormularioNovaTarefa() {
    idTarefaEmEdicao = null;
    formularioView.limpar(ListaTarefas.STATUS_INICIAL);

    if (formularioView.estaAberto()) {
        formularioView.fechar();
    } else {
        formularioView.abrir();
    }
}

function prepararEdicao(id) {
    const tarefa = listaTarefas.buscar(id);
    if (!tarefa) {
        return;
    }

    idTarefaEmEdicao = id;
    formularioView.preencher(tarefa);
    formularioView.abrir();
}

function dataGravadaDaTarefaEmEdicao() {
    const tarefa = listaTarefas.buscar(idTarefaEmEdicao);
    return tarefa ? tarefa.date : undefined;
}

function enviarFormularioTarefa(dadosTarefa) {
    const erros = validacao.validar(dadosTarefa, dataGravadaDaTarefaEmEdicao());
    const camposComErro = Object.keys(erros);

    formularioView.mostrarErros(erros);

    if (camposComErro.length > 0) {
        formularioView.focarCampo(camposComErro[0]);
        return;
    }

    if (idTarefaEmEdicao !== null) {
        listaTarefas.editar(idTarefaEmEdicao, dadosTarefa);
    } else {
        listaTarefas.criar(dadosTarefa);
    }

    idTarefaEmEdicao = null;
    salvarEAtualizarQuadro();
    formularioView.limpar(ListaTarefas.STATUS_INICIAL);
    formularioView.fechar();
}

function abrirModalAlarme(id) {
    const tarefa = listaTarefas.buscar(id);
    if (!tarefa) {
        return;
    }

    tarefaDoModalAlarme = tarefa;
    alarmeView.abrir(tarefa);
}

function fecharModalAlarme() {
    alarmeView.fechar();
    tarefaDoModalAlarme = null;
}

function adicionarAlarme(prioridade) {
    if (!tarefaDoModalAlarme) {
        return;
    }

    listaTarefas.adicionarAlarme(tarefaDoModalAlarme.id, prioridade);
    salvarTarefas();
    alarmeView.mostrarAlarmes(tarefaDoModalAlarme.alarmes);
    verificarAlarmes();
}

function removerAlarme(idAlarme) {
    if (!tarefaDoModalAlarme) {
        return;
    }

    listaTarefas.removerAlarme(tarefaDoModalAlarme.id, idAlarme);
    salvarTarefas();
    alarmeView.mostrarAlarmes(tarefaDoModalAlarme.alarmes);
}

function verificarAlarmes() {
    regraAlarme.alarmesParaDisparar(listaTarefas.todas())
        .forEach(({ tarefa, alarme }) => dispararAlarme(tarefa, alarme));
}

function dispararAlarme(tarefa, alarme) {
    alarme.disparado = true;
    salvarTarefas();
    alarmeView.avisarDisparo(tarefa, alarme);
}

quadroView.registrarEventos({
    aoSelecionar: alternarSelecao,
    aoEditar: prepararEdicao,
    aoRemover: removerTarefa,
    aoAbrirAlarmes: abrirModalAlarme
});
formularioView.registrarEventos({ aoClicarEmCriar: alternarFormularioNovaTarefa, aoEnviar: enviarFormularioTarefa });
acaoMassaView.registrarEventos({ aoExecutar: executarMudancaStatusEmMassa });
alarmeView.registrarEventos({ aoAdicionar: adicionarAlarme, aoExcluir: removerAlarme, aoCancelar: fecharModalAlarme });

iniciar();
setInterval(verificarAlarmes, INTERVALO_VERIFICACAO_ALARMES_MS);
