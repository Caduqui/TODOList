class AlarmeController {
    constructor({ listaTarefas, regraAlarme, alarmeView, salvarTarefas }) {
        this.listaTarefas = listaTarefas;
        this.regraAlarme = regraAlarme;
        this.alarmeView = alarmeView;
        this.salvarTarefas = salvarTarefas;
        this.tarefaDoModal = null;
    }

    abrir(idTarefa) {
        const tarefa = this.listaTarefas.buscar(idTarefa);
        if (!tarefa) {
            return;
        }

        this.tarefaDoModal = tarefa;
        this.alarmeView.abrir(tarefa);
    }

    fechar() {
        this.alarmeView.fechar();
        this.tarefaDoModal = null;
    }

    adicionar(prioridade) {
        if (!this.tarefaDoModal) {
            return;
        }

        this.listaTarefas.adicionarAlarme(this.tarefaDoModal.id, prioridade);
        this.salvarEMostrarAlarmes();
        this.verificar();
    }

    remover(idAlarme) {
        if (!this.tarefaDoModal) {
            return;
        }

        this.listaTarefas.removerAlarme(this.tarefaDoModal.id, idAlarme);
        this.salvarEMostrarAlarmes();
    }

    verificar() {
        this.regraAlarme.alarmesParaDisparar(this.listaTarefas.todas())
            .forEach(({ tarefa, alarme }) => this.disparar(tarefa, alarme));
    }

    disparar(tarefa, alarme) {
        alarme.disparado = true;
        this.salvarTarefas();
        this.alarmeView.avisarDisparo(tarefa, alarme);
    }

    salvarEMostrarAlarmes() {
        this.salvarTarefas();
        this.alarmeView.mostrarAlarmes(this.tarefaDoModal.alarmes);
    }
}

if (typeof module !== "undefined") {
    module.exports = { AlarmeController };
}
