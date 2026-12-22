class FormularioTarefaView {
    static CAMPOS = {
        name: { input: "input_nome", erro: "erro_nome" },
        description: { input: "input_descricao", erro: "erro_descricao" },
        date: { input: "input_data", erro: "erro_data" },
        priority: { input: "input_prioridade", erro: "erro_prioridade" },
        category: { input: "input_categoria", erro: "erro_categoria" }
    };

    constructor() {
        this.painel = document.querySelector(".criarCard");
        this.formulario = document.getElementById("criarCardForm");
        this.campoStatus = document.getElementById("input_status");
        this.botaoCriar = document.getElementById("buttonCriarCard");

        Object.values(FormularioTarefaView.CAMPOS).forEach(ids => {
            document.getElementById(ids.input).addEventListener("input", () => this.mostrarErroDoCampo(ids, ""));
        });
    }

    registrarEventos({ aoClicarEmCriar, aoEnviar }) {
        this.botaoCriar.addEventListener("click", () => aoClicarEmCriar());
        this.formulario.addEventListener("submit", evento => {
            evento.preventDefault();
            aoEnviar(this.lerCampos());
        });
    }

    abrir() {
        this.painel.style.display = "block";
    }

    fechar() {
        this.painel.style.display = "none";
    }

    estaAberto() {
        return this.painel.style.display === "block";
    }

    limpar(statusInicial) {
        this.formulario.reset();
        this.mostrarErros({});
        this.campoStatus.value = statusInicial;
    }

    preencher(tarefa) {
        this.mostrarErros({});
        Object.entries(FormularioTarefaView.CAMPOS).forEach(([campo, ids]) => {
            document.getElementById(ids.input).value = tarefa[campo];
        });
        this.campoStatus.value = tarefa.status;
    }

    lerCampos() {
        const dadosTarefa = {};

        Object.entries(FormularioTarefaView.CAMPOS).forEach(([campo, ids]) => {
            dadosTarefa[campo] = document.getElementById(ids.input).value;
        });
        dadosTarefa.status = this.campoStatus.value;

        return dadosTarefa;
    }

    mostrarErros(erros) {
        Object.entries(FormularioTarefaView.CAMPOS).forEach(([campo, ids]) => {
            this.mostrarErroDoCampo(ids, erros[campo] || "");
        });
    }

    mostrarErroDoCampo(ids, mensagem) {
        document.getElementById(ids.erro).textContent = mensagem;
        document.getElementById(ids.input).setAttribute("aria-invalid", mensagem ? "true" : "false");
    }

    focarCampo(campo) {
        document.getElementById(FormularioTarefaView.CAMPOS[campo].input).focus();
    }
}
