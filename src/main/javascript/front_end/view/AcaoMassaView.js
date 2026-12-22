class AcaoMassaView {
    constructor() {
        this.contador = document.getElementById("contador_selecao");
        this.seletorStatus = document.getElementById("acao_massa_status");
        this.botaoExecutar = document.getElementById("executarAcaoMassa");
        this.mensagem = document.getElementById("mensagem_acao_massa");
    }

    registrarEventos({ aoExecutar }) {
        this.botaoExecutar.addEventListener("click", () => aoExecutar(this.seletorStatus.value));
    }

    mostrarSelecao(textoContador, temSelecao) {
        this.contador.textContent = textoContador;
        this.botaoExecutar.disabled = !temSelecao;
    }

    mostrarMensagem(texto) {
        this.mensagem.textContent = texto;
    }
}
