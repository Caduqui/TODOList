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

    validarData(valor, dataGravada) {
        if (!valor) {
            return "Informe a data de término.";
        }

        const partes = /^(\d{4})-(0[1-9]|1[0-2])-(0[1-9]|[12]\d|3[01])T([01]\d|2[0-3]):([0-5]\d)$/.exec(valor);

        if (!partes) {
            return "Data de término inválida.";
        }

        const [ano, mes, dia, hora, minuto] = partes.slice(1).map(Number);
        const vencimento = new Date(ano, mes - 1, dia, hora, minuto);

        // o Date transforma 31/04 em 01/05 em vez de falhar
        if (vencimento.getMonth() !== mes - 1 || vencimento.getDate() !== dia) {
            return "Data de término inválida.";
        }

        if (valor === dataGravada) {
            return null;
        }

        const agora = new Date(this.relogio());
        agora.setSeconds(0, 0);

        if (vencimento < agora) {
            return "A data de término não pode ser anterior à data e hora atuais.";
        }

        return null;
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
