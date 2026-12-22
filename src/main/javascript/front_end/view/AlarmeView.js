class AlarmeView {
    constructor(regraAlarme) {
        this.regraAlarme = regraAlarme;
        this.modal = document.getElementById("alarme_container");
        this.formulario = document.getElementById("alarmeForm");
        this.nomeTarefa = document.getElementById("alarme_nome_tarefa");
        this.lista = document.getElementById("lista_alarmes");
        this.seletorPrioridade = document.getElementById("alarme_prioridade");
        this.botaoCancelar = document.getElementById("cancelarAlarme");
        this.eventos = {};
    }

    registrarEventos({ aoAdicionar, aoExcluir, aoCancelar }) {
        this.eventos = { aoExcluir };
        this.botaoCancelar.addEventListener("click", () => aoCancelar());
        this.formulario.addEventListener("submit", evento => {
            evento.preventDefault();
            aoAdicionar(Number(this.seletorPrioridade.value));
        });
    }

    abrir(tarefa) {
        this.nomeTarefa.textContent = "Tarefa: " + tarefa.name;
        this.mostrarAlarmes(tarefa.alarmes);
        this.modal.style.display = "flex";
    }

    fechar() {
        this.modal.style.display = "none";
    }

    mostrarAlarmes(alarmes) {
        if (!alarmes || alarmes.length === 0) {
            this.lista.innerHTML = "<p>Nenhum alarme cadastrado.</p>";
            return;
        }

        this.lista.innerHTML = "";
        alarmes.forEach(alarme => this.lista.appendChild(this.criarItem(alarme)));
    }

    criarItem(alarme) {
        const item = document.createElement("div");
        item.classList.add("alarme_item");

        item.innerHTML = `
            <span>
                Prioridade ${alarme.prioridade}
                - ${this.regraAlarme.horasAntecedencia(alarme.prioridade)}h antes
            </span>

            <button type="button">Excluir</button>
        `;
        item.querySelector("button").addEventListener("click", () => this.eventos.aoExcluir(alarme.id));

        return item;
    }

    avisarDisparo(tarefa, alarme) {
        const aviso = document.createElement("div");
        aviso.classList.add("aviso_alarme");

        aviso.innerHTML = `
            <h3> ALARME!</h3>

            <p>A tarefa <strong>${tarefa.name}</strong> está próxima do vencimento.</p>
            <p>Prioridade do alarme: ${alarme.prioridade}</p>
            <p>Antecedência: ${this.regraAlarme.horasAntecedencia(alarme.prioridade)} horas</p>
            <p>Vencimento: ${new Date(tarefa.date).toLocaleString("pt-BR")}</p>
            <button type="button">Fechar</button>
        `;
        aviso.querySelector("button").addEventListener("click", () => aviso.remove());

        document.body.appendChild(aviso);
    }
}
