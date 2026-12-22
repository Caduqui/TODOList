const { describe, it } = require("node:test");
const assert = require("node:assert/strict");
const { ListaTarefas } = require("../../../../main/javascript/front_end/model/ListaTarefas.js");

const AGORA = new Date(2026, 9, 12, 17, 0);

function criarTarefa(id, priority = 3) {
    return {
        id,
        name: "Tarefa " + id,
        description: "Descrição " + id,
        date: "2026-10-12T17:00",
        priority,
        category: "Trabalho",
        status: "TODO",
        alarmes: []
    };
}

function criarListaCom(...tarefas) {
    const lista = new ListaTarefas(() => AGORA);

    lista.carregar(tarefas);

    return lista;
}

function dadosDoFormulario(priority = "3") {
    return {
        name: "Estudar",
        description: "Ler MVC",
        date: "2026-10-20T10:00",
        priority,
        category: "Estudos",
        status: "DOING"
    };
}

function idsDe(lista) {
    return lista.todas().map(tarefa => tarefa.id);
}

describe("ListaTarefas", () => {
    describe("carregar", () => {
        it("given tarefas fora de ordem, when carregar, then ficam da maior para a menor prioridade", () => {
            // given
            const tarefas = [criarTarefa(1, 1), criarTarefa(2, "5"), criarTarefa(3, 3)];

            // when
            const lista = criarListaCom(...tarefas);

            // then
            assert.deepEqual(idsDe(lista), [2, 3, 1]);
        });

        it("given tarefas de mesma prioridade, when carregar, then mantém a ordem entre elas", () => {
            // given
            const tarefas = [criarTarefa(1), criarTarefa(2), criarTarefa(3)];

            // when
            const lista = criarListaCom(...tarefas);

            // then
            assert.deepEqual(idsDe(lista), [1, 2, 3]);
        });
    });

    describe("carregarIniciais", () => {
        it("given uma tarefa sem id, status e alarmes, when carregarIniciais, then recebe os valores padrão", () => {
            // given
            const lista = new ListaTarefas(() => AGORA);
            const { id, status, alarmes, ...tarefa } = criarTarefa(1);

            // when
            lista.carregarIniciais([tarefa]);

            // then
            assert.deepEqual(lista.todas(), [{ ...tarefa, id: AGORA.getTime(), status: "BACKLOG", alarmes: [] }]);
        });

        it("given duas tarefas sem id, when carregarIniciais, then recebem ids diferentes", () => {
            // given
            const lista = new ListaTarefas(() => AGORA);

            // when
            lista.carregarIniciais([criarTarefa(undefined), criarTarefa(undefined)]);

            // then
            assert.deepEqual(idsDe(lista), [AGORA.getTime(), AGORA.getTime() + 1]);
        });

        it("given uma tarefa completa, when carregarIniciais, then os valores são mantidos", () => {
            // given
            const lista = new ListaTarefas(() => AGORA);
            const tarefa = { ...criarTarefa(7), alarmes: [{ id: 1, prioridade: 2, disparado: true }] };

            // when
            lista.carregarIniciais([tarefa]);

            // then
            assert.deepEqual(lista.todas(), [tarefa]);
        });
    });

    describe("buscar", () => {
        it("given uma tarefa na lista, when buscar pelo id, then devolve a tarefa", () => {
            // given
            const tarefa = criarTarefa(1);
            const lista = criarListaCom(tarefa);

            // when
            const encontrada = lista.buscar(1);

            // then
            assert.equal(encontrada, tarefa);
        });

        it("given um id que não existe, when buscar, then devolve undefined", () => {
            // given
            const lista = criarListaCom(criarTarefa(1));

            // when
            const encontrada = lista.buscar(99);

            // then
            assert.equal(encontrada, undefined);
        });
    });

    describe("criar", () => {
        it("given os dados do formulário, when criar, then guarda a tarefa com id do momento e sem alarmes", () => {
            // given
            const lista = criarListaCom();
            const dados = dadosDoFormulario();

            // when
            lista.criar(dados);

            // then
            assert.deepEqual(lista.todas(), [{ id: AGORA.getTime(), ...dados, alarmes: [] }]);
        });

        it("given uma tarefa de prioridade 3, when criar outra de prioridade 5, then a nova vem primeiro", () => {
            // given
            const lista = criarListaCom(criarTarefa(1, 3));

            // when
            lista.criar(dadosDoFormulario("5"));

            // then
            assert.deepEqual(idsDe(lista), [AGORA.getTime(), 1]);
        });
    });

    describe("editar", () => {
        it("given uma tarefa com alarme, when editar, then troca os dados e mantém id e alarmes", () => {
            // given
            const alarmes = [{ id: 1, prioridade: 2, disparado: true }];
            const lista = criarListaCom({ ...criarTarefa(1), alarmes });
            const dados = dadosDoFormulario();

            // when
            lista.editar(1, dados);

            // then
            assert.deepEqual(lista.todas(), [{ id: 1, ...dados, alarmes }]);
        });

        it("given duas tarefas, when editar aumenta a prioridade da última, then ela passa a vir primeiro", () => {
            // given
            const lista = criarListaCom(criarTarefa(1, 4), criarTarefa(2, 1));

            // when
            lista.editar(2, dadosDoFormulario("5"));

            // then
            assert.deepEqual(idsDe(lista), [2, 1]);
        });
    });

    describe("remover", () => {
        it("given duas tarefas, when remover uma, then fica só a outra", () => {
            // given
            const lista = criarListaCom(criarTarefa(1), criarTarefa(2));

            // when
            lista.remover(1);

            // then
            assert.deepEqual(idsDe(lista), [2]);
        });
    });

    describe("adicionarAlarme", () => {
        it("given uma tarefa sem alarmes, when adicionarAlarme, then guarda um alarme não disparado", () => {
            // given
            const lista = criarListaCom(criarTarefa(1));

            // when
            lista.adicionarAlarme(1, 4);

            // then
            assert.deepEqual(lista.buscar(1).alarmes, [{ id: AGORA.getTime(), prioridade: 4, disparado: false }]);
        });

        it("given uma tarefa gravada sem o campo alarmes, when adicionarAlarme, then o alarme é guardado", () => {
            // given
            const { alarmes, ...tarefa } = criarTarefa(1);
            const lista = criarListaCom(tarefa);

            // when
            lista.adicionarAlarme(1, 4);

            // then
            assert.equal(lista.buscar(1).alarmes.length, 1);
        });
    });

    describe("removerAlarme", () => {
        it("given uma tarefa com dois alarmes, when removerAlarme de um, then fica só o outro", () => {
            // given
            const primeiro = { id: 10, prioridade: 1, disparado: false };
            const segundo = { id: 20, prioridade: 2, disparado: false };
            const lista = criarListaCom({ ...criarTarefa(1), alarmes: [primeiro, segundo] });

            // when
            lista.removerAlarme(1, 10);

            // then
            assert.deepEqual(lista.buscar(1).alarmes, [segundo]);
        });
    });
});
