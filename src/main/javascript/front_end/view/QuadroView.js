class QuadroView {
    constructor() {
        this.avisoStorage = document.getElementById("aviso_storage");
        this.eventos = {};
    }

    registrarEventos({ aoSelecionar, aoEditar, aoRemover, aoAbrirAlarmes }) {
        this.eventos = { aoSelecionar, aoEditar, aoRemover, aoAbrirAlarmes };
    }

    mostrarTarefas(tarefas, idsSelecionados) {
        document.querySelectorAll(".card_itens").forEach(card => card.remove());

        tarefas.forEach(tarefa => {
            const coluna = document.getElementById(tarefa.status);

            if (coluna) {
                coluna.appendChild(this.criarCard(tarefa, idsSelecionados.includes(tarefa.id)));
            }
        });
    }

    mostrarAvisoStorage(visivel) {
        this.avisoStorage.style.display = visivel ? "block" : "none";
    }

    criarCard(tarefa, selecionada) {
        const card = document.createElement("ul");
        card.classList.add("card_itens");

        card.innerHTML = `
            <li class="card_selecao">
                <input type="checkbox" aria-label="Selecionar tarefa" ${selecionada ? "checked" : ""}/>
            </li>
            <li><strong>Nome</strong>: ${tarefa.name} </li>
            <li><strong>Descrição:</strong> ${tarefa.description} </li>
            <li><strong>Prioridade:</strong> ${tarefa.priority} </li>
            <li><strong>Categoria:</strong> ${tarefa.category} </li>
            <li class="card_acoes">
                <button type="button" data-evento="aoEditar">
                    <img src="assets/editar.png" alt="Editar"/>
                </button>
                <button type="button" data-evento="aoRemover">
                    <img src="assets/lixeira.png" alt="Remover"/>
                </button>
                <button type="button" data-evento="aoAbrirAlarmes">
                    <img src="assets/alarme.png" alt="alarme"/>
                </button>
            </li>
            <li class="tarefa_data">${tarefa.date} </li>
        `;

        // Eventos no card, e não em cada botão: o texto da tarefa entra sem escape e pode esconder os botões.
        card.addEventListener("click", evento => this.tratarClique(evento, tarefa.id));
        card.addEventListener("change", evento => this.eventos.aoSelecionar(tarefa.id, evento.target.checked));

        return card;
    }

    tratarClique(evento, idTarefa) {
        const botao = evento.target.closest("[data-evento]");

        if (botao) {
            this.eventos[botao.dataset.evento](idTarefa);
        }
    }
}
