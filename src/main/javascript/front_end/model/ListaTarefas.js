class ListaTarefas {
    static STATUS_INICIAL = "BACKLOG";

    constructor(relogio) {
        this.relogio = relogio;
        this.tarefas = [];
    }

    statusInicial() {
        return ListaTarefas.STATUS_INICIAL;
    }

    todas() {
        return [...this.tarefas];
    }

    buscar(id) {
        return this.tarefas.find(tarefa => tarefa.id === id);
    }

    carregar(tarefas) {
        this.tarefas = [...tarefas];
        this.ordenarPorPrioridade();
    }

    carregarIniciais(tarefas) {
        this.carregar(tarefas.map((tarefa, indice) => this.normalizarTarefaInicial(tarefa, indice)));
    }

    criar(dadosTarefa) {
        this.tarefas.push({
            id: this.novoId(),
            ...dadosTarefa,
            alarmes: []
        });
        this.ordenarPorPrioridade();
    }

    editar(id, dadosTarefa) {
        this.tarefas = this.tarefas.map(tarefa => tarefa.id === id ? { ...tarefa, ...dadosTarefa } : tarefa);
        this.ordenarPorPrioridade();
    }

    remover(id) {
        this.tarefas = this.tarefas.filter(tarefa => tarefa.id !== id);
    }

    adicionarAlarme(idTarefa, prioridade) {
        const tarefa = this.buscar(idTarefa);

        tarefa.alarmes = tarefa.alarmes || [];
        tarefa.alarmes.push({
            id: this.novoId(),
            prioridade: prioridade,
            disparado: false
        });
    }

    removerAlarme(idTarefa, idAlarme) {
        const tarefa = this.buscar(idTarefa);

        tarefa.alarmes = tarefa.alarmes.filter(alarme => alarme.id !== idAlarme);
    }

    normalizarTarefaInicial(tarefa, indice) {
        return {
            id: tarefa.id || this.novoId() + indice,
            name: tarefa.name,
            description: tarefa.description,
            date: tarefa.date,
            priority: tarefa.priority,
            category: tarefa.category,
            status: tarefa.status || this.statusInicial(),
            alarmes: tarefa.alarmes || []
        };
    }

    novoId() {
        return this.relogio().getTime();
    }

    ordenarPorPrioridade() {
        this.tarefas.sort((tarefaA, tarefaB) => Number(tarefaB.priority) - Number(tarefaA.priority));
    }
}

if (typeof module !== "undefined") {
    module.exports = { ListaTarefas };
}
