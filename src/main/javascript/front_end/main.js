const formularioTarefa = document.getElementById("criarCardForm");
const painelFormulario = document.querySelector(".criarCard");
const botaoCriarTarefa = document.getElementById("buttonCriarCard");
const campoStatus = document.getElementById("input_status");
const formularioAlarme = document.getElementById("alarmeForm");
const modalAlarme = document.getElementById("alarme_container");
const nomeTarefaDoAlarme = document.getElementById("alarme_nome_tarefa");
const listaAlarmes = document.getElementById("lista_alarmes");
const seletorPrioridadeAlarme = document.getElementById("alarme_prioridade");
const botaoCancelarAlarme = document.getElementById("cancelarAlarme");
const avisoStorage = document.getElementById("aviso_storage");
const contadorSelecao = document.getElementById("contador_selecao");
const botaoExecutarAcaoMassa = document.getElementById("executarAcaoMassa");
const seletorStatusAcaoMassa = document.getElementById("acao_massa_status");
const mensagemAcaoMassa = document.getElementById("mensagem_acao_massa");

const INTERVALO_VERIFICACAO_ALARMES_MS = 60 * 1000;

const listaTarefas = new ListaTarefas(() => new Date());
const armazenamento = new ArmazenamentoTarefas(obterStorageSeDisponivel());
const selecao = new SelecaoTarefas();
const mudancaStatus = new MudancaStatusEmMassa();
const validacao = new ValidacaoTarefa(() => new Date());
const regraAlarme = new RegraAlarme(() => new Date());

const camposFormulario = {
    name: { input: "input_nome", erro: "erro_nome" },
    description: { input: "input_descricao", erro: "erro_descricao" },
    date: { input: "input_data", erro: "erro_data" },
    priority: { input: "input_prioridade", erro: "erro_prioridade" },
    category: { input: "input_categoria", erro: "erro_categoria" }
};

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
    renderizarTarefas();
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

    avisoStorage.style.display = salvou ? "none" : "block";
}

function salvarEAtualizarQuadro() {
    salvarTarefas();
    renderizarTarefas();
}

function renderizarTarefas() {
    document.querySelectorAll(".card_itens").forEach(card => card.remove());

    listaTarefas.todas().forEach(tarefa => {
        const coluna = document.getElementById(tarefa.status);

        if (coluna) {
            coluna.appendChild(criarCardTarefa(tarefa));
        }
    });

    atualizarBarraSelecao();
}

function criarCardTarefa(tarefa) {
    const card = document.createElement("ul");
    card.classList.add("card_itens");

    card.innerHTML = `
        <li class="card_selecao">
            <input type="checkbox" aria-label="Selecionar tarefa" onchange="alternarSelecao(${tarefa.id}, this.checked)" ${selecao.estaSelecionada(tarefa.id) ? "checked" : ""}/>
        </li>
        <li><strong>Nome</strong>: ${tarefa.name} </li>
        <li><strong>Descrição:</strong> ${tarefa.description} </li>
        <li><strong>Prioridade:</strong> ${tarefa.priority} </li>
        <li><strong>Categoria:</strong> ${tarefa.category} </li>
        <li class="card_acoes">
            <button type="button" onclick="prepararEdicao(${tarefa.id})">
                <img src="assets/editar.png" alt="Editar"/>
            </button>
            <button type="button" onclick="removerTarefa(${tarefa.id})">
                <img src="assets/lixeira.png" alt="Remover"/>
            </button>
            <button type="button" onclick="prepararAlarme(${tarefa.id})">
                <img src="assets/alarme.png" alt="alarme"/>
            </button>
        </li>
        <li class="tarefa_data">${tarefa.date} </li>
    `;

    return card;
}

function atualizarBarraSelecao() {
    contadorSelecao.textContent = selecao.textoContador();
    botaoExecutarAcaoMassa.disabled = selecao.quantidade() === 0;
}

window.removerTarefa = function (id) {
    listaTarefas.remover(id);
    selecao.remover(id);
    salvarEAtualizarQuadro();
};

window.alternarSelecao = function (id, marcada) {
    selecao.alternar(id, marcada);
    mensagemAcaoMassa.textContent = "";
    atualizarBarraSelecao();
};

function executarMudancaStatusEmMassa() {
    if (selecao.quantidade() === 0) {
        return;
    }

    const statusDestino = seletorStatusAcaoMassa.value;
    const alteradas = mudancaStatus.aplicar(listaTarefas.todas(), selecao.ids(), statusDestino);

    selecao.limpar();
    salvarEAtualizarQuadro();
    mensagemAcaoMassa.textContent = mudancaStatus.resumo(alteradas, statusDestino);
}

function abrirFormulario() {
    painelFormulario.style.display = "block";
}

function fecharFormulario() {
    painelFormulario.style.display = "none";
}

function formularioEstaAberto() {
    return painelFormulario.style.display === "block";
}

function prepararFormularioNovaTarefa() {
    idTarefaEmEdicao = null;
    formularioTarefa.reset();
    limparErros();
    campoStatus.value = ListaTarefas.STATUS_INICIAL;
}

function alternarFormularioNovaTarefa() {
    prepararFormularioNovaTarefa();

    if (formularioEstaAberto()) {
        fecharFormulario();
    } else {
        abrirFormulario();
    }
}

window.prepararEdicao = function (id) {
    const tarefa = listaTarefas.buscar(id);
    if (!tarefa) {
        return;
    }

    idTarefaEmEdicao = id;
    limparErros();
    preencherFormulario(tarefa);
    abrirFormulario();
};

function preencherFormulario(tarefa) {
    Object.entries(camposFormulario).forEach(([campo, ids]) => {
        document.getElementById(ids.input).value = tarefa[campo];
    });
    campoStatus.value = tarefa.status;
}

function lerFormulario() {
    const dadosTarefa = {};

    Object.entries(camposFormulario).forEach(([campo, ids]) => {
        dadosTarefa[campo] = document.getElementById(ids.input).value;
    });
    dadosTarefa.status = campoStatus.value;

    return dadosTarefa;
}

function dataGravadaDaTarefaEmEdicao() {
    const tarefa = listaTarefas.buscar(idTarefaEmEdicao);
    return tarefa ? tarefa.date : undefined;
}

function enviarFormularioTarefa(evento) {
    evento.preventDefault();

    const dadosTarefa = lerFormulario();
    const erros = validacao.validar(dadosTarefa, dataGravadaDaTarefaEmEdicao());

    mostrarErros(erros);

    if (Object.keys(erros).length > 0) {
        focarPrimeiroCampoComErro(erros);
        return;
    }

    if (idTarefaEmEdicao !== null) {
        listaTarefas.editar(idTarefaEmEdicao, dadosTarefa);
    } else {
        listaTarefas.criar(dadosTarefa);
    }

    idTarefaEmEdicao = null;
    salvarEAtualizarQuadro();
    formularioTarefa.reset();
    fecharFormulario();
}

function mostrarErros(erros) {
    Object.entries(camposFormulario).forEach(([campo, ids]) => {
        mostrarErroDoCampo(ids, erros[campo] || "");
    });
}

function mostrarErroDoCampo(ids, mensagem) {
    document.getElementById(ids.erro).textContent = mensagem;
    document.getElementById(ids.input).setAttribute("aria-invalid", mensagem ? "true" : "false");
}

function limparErros() {
    mostrarErros({});
}

function focarPrimeiroCampoComErro(erros) {
    const primeiroCampo = Object.keys(erros)[0];
    document.getElementById(camposFormulario[primeiroCampo].input).focus();
}

window.prepararAlarme = function (id) {
    const tarefa = listaTarefas.buscar(id);
    if (!tarefa) {
        return;
    }

    abrirModalAlarme(tarefa);
};

function abrirModalAlarme(tarefa) {
    tarefaDoModalAlarme = tarefa;
    nomeTarefaDoAlarme.textContent = "Tarefa: " + tarefa.name;
    renderizarAlarmes(tarefa);
    modalAlarme.style.display = "flex";
}

function fecharModalAlarme() {
    modalAlarme.style.display = "none";
    tarefaDoModalAlarme = null;
}

function enviarFormularioAlarme(evento) {
    evento.preventDefault();

    if (!tarefaDoModalAlarme) {
        return;
    }

    listaTarefas.adicionarAlarme(tarefaDoModalAlarme.id, Number(seletorPrioridadeAlarme.value));
    salvarTarefas();
    renderizarAlarmes(tarefaDoModalAlarme);
    verificarAlarmes();
}

window.removerAlarme = function (idAlarme) {
    if (!tarefaDoModalAlarme) {
        return;
    }

    listaTarefas.removerAlarme(tarefaDoModalAlarme.id, idAlarme);
    salvarTarefas();
    renderizarAlarmes(tarefaDoModalAlarme);
};

function renderizarAlarmes(tarefa) {
    if (!tarefa.alarmes || tarefa.alarmes.length === 0) {
        listaAlarmes.innerHTML = "<p>Nenhum alarme cadastrado.</p>";
        return;
    }

    listaAlarmes.innerHTML = "";
    tarefa.alarmes.forEach(alarme => listaAlarmes.appendChild(criarItemAlarme(alarme)));
}

function criarItemAlarme(alarme) {
    const item = document.createElement("div");
    item.classList.add("alarme_item");

    item.innerHTML = `
        <span>
            Prioridade ${alarme.prioridade}
            - ${regraAlarme.horasAntecedencia(alarme.prioridade)}h antes
        </span>

        <button
            type="button"
            onclick="removerAlarme(${alarme.id})"
        >
            Excluir
        </button>
    `;

    return item;
}

function verificarAlarmes() {
    regraAlarme.alarmesParaDisparar(listaTarefas.todas())
        .forEach(({ tarefa, alarme }) => dispararAlarme(tarefa, alarme));
}

function dispararAlarme(tarefa, alarme) {
    alarme.disparado = true;
    salvarTarefas();
    mostrarAvisoAlarme(tarefa, alarme);
}

function mostrarAvisoAlarme(tarefa, alarme) {
    const aviso = document.createElement("div");
    aviso.classList.add("aviso_alarme");

    aviso.innerHTML = `
        <h3> ALARME!</h3>

        <p>A tarefa <strong>${tarefa.name}</strong> está próxima do vencimento.</p>
        <p>Prioridade do alarme: ${alarme.prioridade}</p>
        <p>Antecedência: ${regraAlarme.horasAntecedencia(alarme.prioridade)} horas</p>
        <p>Vencimento: ${new Date(tarefa.date).toLocaleString("pt-BR")}</p>
        <button type="button">Fechar</button>
    `;
    aviso.querySelector("button").addEventListener("click", () => aviso.remove());

    document.body.appendChild(aviso);
}

Object.values(camposFormulario).forEach(ids => {
    document.getElementById(ids.input).addEventListener("input", () => mostrarErroDoCampo(ids, ""));
});

botaoCriarTarefa.addEventListener("click", alternarFormularioNovaTarefa);
formularioTarefa.addEventListener("submit", enviarFormularioTarefa);
botaoExecutarAcaoMassa.addEventListener("click", executarMudancaStatusEmMassa);
formularioAlarme.addEventListener("submit", enviarFormularioAlarme);
botaoCancelarAlarme.addEventListener("click", fecharModalAlarme);

iniciar();
setInterval(verificarAlarmes, INTERVALO_VERIFICACAO_ALARMES_MS);
