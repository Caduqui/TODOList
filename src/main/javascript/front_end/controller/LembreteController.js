class LembreteController {
    // o EmailJS aceita 1 requisição por segundo
    static ESPERA_ENTRE_ENVIOS_MS = 1100;
    static ESPERA_APOS_FALHA_MS = 15 * 60 * 1000;

    constructor({
        listaTarefas, regraLembrete, registro, configuracao, servicoEmail,
        lembreteView, relogio, esperar, avisarFalhaAoGravar
    }) {
        this.listaTarefas = listaTarefas;
        this.regraLembrete = regraLembrete;
        this.registro = registro;
        this.configuracao = configuracao;
        this.servicoEmail = servicoEmail;
        this.lembreteView = lembreteView;
        this.relogio = relogio;
        this.esperar = esperar;
        this.avisarFalhaAoGravar = avisarFalhaAoGravar;
        this.falhas = new Map();
        this.verificando = false;
    }

    alternarConfiguracao() {
        if (this.lembreteView.estaAberto()) {
            this.lembreteView.fechar();
        } else {
            this.lembreteView.abrir(this.configuracao.ler());
        }
    }

    async salvarConfiguracao(dados) {
        const erros = this.configuracao.validar(dados);
        const camposComErro = Object.keys(erros);

        this.lembreteView.mostrarErros(erros);

        if (camposComErro.length > 0) {
            this.lembreteView.focarCampo(camposComErro[0]);
            return;
        }

        this.avisarSeNaoGravou(this.configuracao.salvar(dados));
        this.falhas.clear();
        this.lembreteView.fechar();
        await this.verificar();
    }

    desativar() {
        this.avisarSeNaoGravou(this.configuracao.apagar());
        this.lembreteView.fechar();
    }

    async verificar() {
        if (this.verificando) {
            return;
        }

        this.verificando = true;

        try {
            // busca a próxima a cada volta porque tarefas e configuração podem mudar durante um envio
            let tarefa = this.proximaTarefa();

            while (tarefa) {
                await this.enviar(tarefa);
                await this.esperar(LembreteController.ESPERA_ENTRE_ENVIOS_MS);
                tarefa = this.proximaTarefa();
            }
        } finally {
            this.verificando = false;
        }
    }

    proximaTarefa() {
        if (this.configuracao.ler() === null) {
            return undefined;
        }

        return this.regraLembrete.tarefasParaLembrar(this.listaTarefas.todas())
            .find(tarefa => !this.registro.foiEnviado(tarefa) && !this.falhouHaPouco(tarefa));
    }

    async enviar(tarefa) {
        const configuracaoUsada = this.configuracao.ler();
        const enviou = await this.servicoEmail.enviarLembrete(tarefa, configuracaoUsada);

        if (enviou) {
            this.avisarSeNaoGravou(this.registro.registrar(tarefa));
            this.lembreteView.avisarEnvio(tarefa, configuracaoUsada.destinatario);
            return;
        }

        // a falha da configuração antiga não pode segurar a tentativa com a nova
        if (this.configuracao.ler() !== configuracaoUsada) {
            return;
        }

        this.falhas.set(tarefa.id, this.relogio().getTime());
        this.lembreteView.avisarFalha(tarefa);
    }

    falhouHaPouco(tarefa) {
        return this.falhas.has(tarefa.id)
            && this.relogio().getTime() - this.falhas.get(tarefa.id) < LembreteController.ESPERA_APOS_FALHA_MS;
    }

    avisarSeNaoGravou(gravou) {
        if (!gravou) {
            this.avisarFalhaAoGravar();
        }
    }
}

if (typeof module !== "undefined") {
    module.exports = { LembreteController };
}
