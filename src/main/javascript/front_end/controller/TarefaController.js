class TarefaController {
    constructor({
        listaTarefas, armazenamento, selecao, mudancaStatus, validacao,
        quadroView, formularioView, acaoMassaView, buscarTarefasIniciais
    }) {
        this.listaTarefas = listaTarefas;
        this.armazenamento = armazenamento;
        this.selecao = selecao;
        this.mudancaStatus = mudancaStatus;
        this.validacao = validacao;
        this.quadroView = quadroView;
        this.formularioView = formularioView;
        this.acaoMassaView = acaoMassaView;
        this.buscarTarefasIniciais = buscarTarefasIniciais;
        this.idEmEdicao = null;
    }

    async iniciar() {
        const tarefasSalvas = this.armazenamento.carregar();

        if (tarefasSalvas !== null) {
            this.listaTarefas.carregar(tarefasSalvas);
            this.atualizarQuadro();
            return;
        }

        try {
            this.listaTarefas.carregarIniciais(await this.buscarTarefasIniciais());
            this.salvarEAtualizarQuadro();
        } catch (erro) {
            console.error("Erro ao carregar json: ", erro);
        }
    }

    salvar() {
        const salvou = this.armazenamento.salvar(this.listaTarefas.todas());

        this.quadroView.mostrarAvisoStorage(!salvou);
    }

    alternarFormulario() {
        this.idEmEdicao = null;
        this.formularioView.limpar(this.listaTarefas.statusInicial());

        if (this.formularioView.estaAberto()) {
            this.formularioView.fechar();
        } else {
            this.formularioView.abrir();
        }
    }

    prepararEdicao(id) {
        const tarefa = this.listaTarefas.buscar(id);
        if (!tarefa) {
            return;
        }

        this.idEmEdicao = id;
        this.formularioView.preencher(tarefa);
        this.formularioView.abrir();
    }

    enviarFormulario(dadosTarefa) {
        const erros = this.validacao.validar(dadosTarefa, this.dataGravadaDaTarefaEmEdicao());
        const camposComErro = Object.keys(erros);

        this.formularioView.mostrarErros(erros);

        if (camposComErro.length > 0) {
            this.formularioView.focarCampo(camposComErro[0]);
            return;
        }

        if (this.idEmEdicao !== null) {
            this.listaTarefas.editar(this.idEmEdicao, dadosTarefa);
        } else {
            this.listaTarefas.criar(dadosTarefa);
        }

        this.idEmEdicao = null;
        this.salvarEAtualizarQuadro();
        this.formularioView.limpar(this.listaTarefas.statusInicial());
        this.formularioView.fechar();
    }

    remover(id) {
        this.listaTarefas.remover(id);
        this.selecao.remover(id);
        this.salvarEAtualizarQuadro();
    }

    alternarSelecao(id, marcada) {
        this.selecao.alternar(id, marcada);
        this.acaoMassaView.mostrarMensagem("");
        this.atualizarSelecao();
    }

    mudarStatusDasSelecionadas(statusDestino) {
        if (this.selecao.quantidade() === 0) {
            return;
        }

        const alteradas = this.mudancaStatus.aplicar(this.listaTarefas.todas(), this.selecao.ids(), statusDestino);

        this.selecao.limpar();
        this.salvarEAtualizarQuadro();
        this.acaoMassaView.mostrarMensagem(this.mudancaStatus.resumo(alteradas, statusDestino));
    }

    dataGravadaDaTarefaEmEdicao() {
        const tarefa = this.listaTarefas.buscar(this.idEmEdicao);
        return tarefa ? tarefa.date : undefined;
    }

    salvarEAtualizarQuadro() {
        this.salvar();
        this.atualizarQuadro();
    }

    atualizarQuadro() {
        this.quadroView.mostrarTarefas(this.listaTarefas.todas(), this.selecao.ids());
        this.atualizarSelecao();
    }

    atualizarSelecao() {
        this.acaoMassaView.mostrarSelecao(this.selecao.textoContador(), this.selecao.quantidade() > 0);
    }
}

if (typeof module !== "undefined") {
    module.exports = { TarefaController };
}
