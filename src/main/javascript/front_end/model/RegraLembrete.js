class RegraLembrete {
    static STATUS_SEM_LEMBRETE = "DONE";

    constructor(relogio) {
        this.relogio = relogio;
    }

    tarefasParaLembrar(tarefas) {
        const agora = this.relogio();

        return tarefas.filter(tarefa =>
            tarefa.status !== RegraLembrete.STATUS_SEM_LEMBRETE && this.estaNaJanelaDeLembrete(tarefa, agora));
    }

    estaNaJanelaDeLembrete(tarefa, agora) {
        return agora >= this.inicioDaVespera(tarefa) && agora < this.termino(tarefa);
    }

    inicioDaVespera(tarefa) {
        const inicio = this.diaDoTermino(tarefa);
        inicio.setDate(inicio.getDate() - 1);
        return inicio;
    }

    termino(tarefa) {
        if (tarefa.date.includes("T")) {
            return new Date(tarefa.date);
        }

        const fimDoDia = this.diaDoTermino(tarefa);
        fimDoDia.setDate(fimDoDia.getDate() + 1);
        return fimDoDia;
    }

    diaDoTermino(tarefa) {
        // sem a hora, o Date leria "aaaa-mm-dd" em UTC e o dia mudaria conforme o fuso
        return new Date(tarefa.date.split("T")[0] + "T00:00");
    }
}

if (typeof module !== "undefined") {
    module.exports = { RegraLembrete };
}
