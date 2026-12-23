class RegistroLembretes {
    constructor(storage, chave = "todolist.lembretesEnviados") {
        this.storage = storage;
        this.chave = chave;
        this.enviados = this.carregar();
    }

    foiEnviado(tarefa) {
        return this.enviados.includes(this.identificar(tarefa));
    }

    registrar(tarefa) {
        this.enviados.push(this.identificar(tarefa));

        try {
            this.storage.setItem(this.chave, JSON.stringify(this.enviados));
            return true;
        } catch (erro) {
            return false;
        }
    }

    identificar(tarefa) {
        return tarefa.id + "|" + tarefa.date;
    }

    carregar() {
        try {
            const enviados = JSON.parse(this.storage.getItem(this.chave));
            return Array.isArray(enviados) ? enviados : [];
        } catch (erro) {
            console.error("Erro ao ler lembretes do local storage: ", erro);
            return [];
        }
    }
}

if (typeof module !== "undefined") {
    module.exports = { RegistroLembretes };
}
