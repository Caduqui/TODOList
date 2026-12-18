class RegraAlarme {
    static HORAS_ANTECEDENCIA_POR_PRIORIDADE = { 1: 2, 2: 4, 3: 6, 4: 12, 5: 24 };
    static STATUS_SEM_ALARME = ["BACKLOG", "DONE"];
    static MILISSEGUNDOS_POR_HORA = 60 * 60 * 1000;

    constructor(relogio) {
        this.relogio = relogio;
    }

    horasAntecedencia(prioridade) {
        const horas = RegraAlarme.HORAS_ANTECEDENCIA_POR_PRIORIDADE[Number(prioridade)];

        if (horas === undefined) {
            throw new Error("Prioridade inválida");
        }

        return horas;
    }

    horarioDisparo(tarefa, alarme) {
        const vencimento = new Date(tarefa.date);
        return new Date(vencimento.getTime() - this.horasAntecedencia(alarme.prioridade) * RegraAlarme.MILISSEGUNDOS_POR_HORA);
    }

    alarmesParaDisparar(tarefas) {
        const agora = this.relogio();

        return tarefas
            .filter(tarefa => !RegraAlarme.STATUS_SEM_ALARME.includes(tarefa.status))
            .flatMap(tarefa => (tarefa.alarmes || [])
                .filter(alarme => !alarme.disparado && this.estaNaJanelaDeDisparo(tarefa, alarme, agora))
                .map(alarme => ({ tarefa, alarme })));
    }

    estaNaJanelaDeDisparo(tarefa, alarme, agora) {
        return agora >= this.horarioDisparo(tarefa, alarme) && agora < new Date(tarefa.date);
    }
}

if (typeof module !== "undefined") {
    module.exports = { RegraAlarme };
}
