class MudancaStatusEmMassa {
    aplicar(tarefas, ids, statusDestino) {
        const tarefasAlteradas = tarefas.filter(tarefa => ids.includes(tarefa.id) && tarefa.status !== statusDestino);

        tarefasAlteradas.forEach(tarefa => {
            tarefa.status = statusDestino;
        });

        return tarefasAlteradas.length;
    }

    resumo(quantidade, statusDestino) {
        if (quantidade === 0) {
            return "Nenhuma tarefa alterada: as selecionadas já estavam em " + statusDestino;
        }

        if (quantidade === 1) {
            return "1 tarefa movida para " + statusDestino;
        }

        return quantidade + " tarefas movidas para " + statusDestino;
    }
}

if (typeof module !== "undefined") {
    module.exports = { MudancaStatusEmMassa };
}
