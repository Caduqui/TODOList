class ValidacaoTarefa {
    constructor(relogio) {
        this.relogio = relogio;
    }

    validarPrioridade(valor) {
        if (/^[1-5]$/.test(valor)) {
            return null;
        }

        return "A prioridade deve ser um número inteiro de 1 a 5.";
    }

    validarTexto(valor, mensagem) {
        if (/\S/.test(valor)) {
            return null;
        }

        return mensagem;
    }
}

if (typeof module !== "undefined") {
    module.exports = { ValidacaoTarefa };
}
