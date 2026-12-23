class LembreteView {
    static CAMPOS = {
        destinatario: { input: "email_destinatario", erro: "erro_email_destinatario" },
        serviceId: { input: "email_service_id", erro: "erro_email_service_id" },
        templateId: { input: "email_template_id", erro: "erro_email_template_id" },
        chavePublica: { input: "email_chave_publica", erro: "erro_email_chave_publica" }
    };

    constructor() {
        this.modal = document.getElementById("configuracao_email_container");
        this.formulario = document.getElementById("configuracaoEmailForm");
        this.botaoConfigurar = document.getElementById("buttonConfigurarEmail");
        this.botaoDesativar = document.getElementById("desativarLembretes");
        this.botaoCancelar = document.getElementById("cancelarConfiguracaoEmail");
        this.mensagens = document.getElementById("mensagens_lembrete");
        this.mensagemPorTarefa = new Map();

        Object.values(LembreteView.CAMPOS).forEach(ids => {
            document.getElementById(ids.input).addEventListener("input", () => this.mostrarErroDoCampo(ids, ""));
        });
    }

    registrarEventos({ aoAlternarConfiguracao, aoSalvar, aoDesativar }) {
        this.botaoConfigurar.addEventListener("click", () => aoAlternarConfiguracao());
        this.botaoCancelar.addEventListener("click", () => aoAlternarConfiguracao());
        this.botaoDesativar.addEventListener("click", () => aoDesativar());
        this.formulario.addEventListener("submit", evento => {
            evento.preventDefault();
            aoSalvar(this.lerCampos());
        });
    }

    abrir(configuracao) {
        this.mostrarErros({});
        Object.entries(LembreteView.CAMPOS).forEach(([campo, ids]) => {
            document.getElementById(ids.input).value = configuracao ? configuracao[campo] : "";
        });
        this.botaoDesativar.hidden = configuracao === null;
        this.modal.style.display = "flex";
    }

    fechar() {
        this.modal.style.display = "none";
    }

    estaAberto() {
        return this.modal.style.display === "flex";
    }

    lerCampos() {
        const dados = {};

        Object.entries(LembreteView.CAMPOS).forEach(([campo, ids]) => {
            dados[campo] = document.getElementById(ids.input).value;
        });

        return dados;
    }

    mostrarErros(erros) {
        Object.entries(LembreteView.CAMPOS).forEach(([campo, ids]) => {
            this.mostrarErroDoCampo(ids, erros[campo] || "");
        });
    }

    mostrarErroDoCampo(ids, mensagem) {
        document.getElementById(ids.erro).textContent = mensagem;
        document.getElementById(ids.input).setAttribute("aria-invalid", mensagem ? "true" : "false");
    }

    focarCampo(campo) {
        document.getElementById(LembreteView.CAMPOS[campo].input).focus();
    }

    avisarEnvio(tarefa, destinatario) {
        this.mostrarMensagem(tarefa.id, `Lembrete de "${tarefa.name}" enviado para ${destinatario}.`);
    }

    avisarFalha(tarefa) {
        this.mostrarMensagem(tarefa.id,
            `Não foi possível enviar o lembrete de "${tarefa.name}". Confira a configuração de e-mail.`);
    }

    mostrarMensagem(idTarefa, texto) {
        if (!this.mensagemPorTarefa.has(idTarefa)) {
            this.mensagemPorTarefa.set(idTarefa, this.mensagens.appendChild(document.createElement("p")));
        }

        this.mensagemPorTarefa.get(idTarefa).textContent = texto;
    }
}
