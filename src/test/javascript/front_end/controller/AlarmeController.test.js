const { describe, it, mock } = require("node:test");
const assert = require("node:assert/strict");

const MODEL = "../../../../main/javascript/front_end/model/";
const { ListaTarefas } = require(MODEL + "ListaTarefas.js");
const { RegraAlarme } = require(MODEL + "RegraAlarme.js");
const { AlarmeController } = require("../../../../main/javascript/front_end/controller/AlarmeController.js");

const AGORA = new Date(2026, 9, 12, 17, 0);
const VENCE_EM_3_HORAS = "2026-10-12T20:00";

function criarTarefa(status = "TODO", alarmes = []) {
    return {
        id: 1,
        name: "Pagar conta",
        description: "Conta de luz",
        date: VENCE_EM_3_HORAS,
        priority: "3",
        category: "Casa",
        status,
        alarmes
    };
}

function criarCenario(tarefa = criarTarefa()) {
    const cenario = {
        listaTarefas: new ListaTarefas(() => AGORA),
        alarmeView: {
            abrir: mock.fn(),
            fechar: mock.fn(),
            mostrarAlarmes: mock.fn(),
            avisarDisparo: mock.fn()
        },
        salvarTarefas: mock.fn()
    };

    cenario.listaTarefas.carregar([tarefa]);
    cenario.controller = new AlarmeController({ ...cenario, regraAlarme: new RegraAlarme(() => AGORA) });

    return cenario;
}

describe("AlarmeController", () => {
    describe("abrir", () => {
        it("given uma tarefa, when abrir, then mostra o modal dela", () => {
            // given
            const tarefa = criarTarefa();
            const { controller, alarmeView } = criarCenario(tarefa);

            // when
            controller.abrir(1);

            // then
            assert.deepEqual(alarmeView.abrir.mock.calls[0].arguments, [tarefa]);
        });

        it("given um id que não existe, when abrir, then o modal não abre", () => {
            // given
            const { controller, alarmeView } = criarCenario();

            // when
            controller.abrir(99);

            // then
            assert.equal(alarmeView.abrir.mock.callCount(), 0);
        });
    });

    describe("adicionar", () => {
        it("given o modal aberto e horário futuro, when adicionar, then guarda, salva e mostra sem disparar", () => {
            // given
            const { controller, listaTarefas, alarmeView, salvarTarefas } = criarCenario();
            const alarme = { id: AGORA.getTime(), prioridade: 1, disparado: false };
            controller.abrir(1);

            // when
            controller.adicionar(1);

            // then
            assert.deepEqual(listaTarefas.buscar(1).alarmes, [alarme]);
            assert.deepEqual(alarmeView.mostrarAlarmes.mock.calls[0].arguments, [[alarme]]);
            assert.equal(salvarTarefas.mock.callCount(), 1);
            assert.equal(alarmeView.avisarDisparo.mock.callCount(), 0);
        });

        it("given um alarme já na janela de disparo, when adicionar, then avisa na hora", () => {
            // given
            const { controller, alarmeView } = criarCenario();
            controller.abrir(1);

            // when
            controller.adicionar(2);

            // then
            assert.equal(alarmeView.avisarDisparo.mock.callCount(), 1);
        });

        it("given o modal fechado, when adicionar, then nada é guardado", () => {
            // given
            const { controller, listaTarefas, salvarTarefas } = criarCenario();
            controller.abrir(1);
            controller.fechar();

            // when
            controller.adicionar(2);

            // then
            assert.deepEqual(listaTarefas.buscar(1).alarmes, []);
            assert.equal(salvarTarefas.mock.callCount(), 0);
        });
    });

    describe("remover", () => {
        it("given um alarme na tarefa do modal, when remover, then sai da lista e salva", () => {
            // given
            const tarefa = criarTarefa("TODO", [{ id: 10, prioridade: 1, disparado: false }]);
            const { controller, listaTarefas, alarmeView, salvarTarefas } = criarCenario(tarefa);
            controller.abrir(1);

            // when
            controller.remover(10);

            // then
            assert.deepEqual(listaTarefas.buscar(1).alarmes, []);
            assert.deepEqual(alarmeView.mostrarAlarmes.mock.calls[0].arguments, [[]]);
            assert.equal(salvarTarefas.mock.callCount(), 1);
        });

        it("given o modal fechado, when remover, then nada muda", () => {
            // given
            const tarefa = criarTarefa("TODO", [{ id: 10, prioridade: 1, disparado: false }]);
            const { controller, listaTarefas, salvarTarefas } = criarCenario(tarefa);

            // when
            controller.remover(10);

            // then
            assert.equal(listaTarefas.buscar(1).alarmes.length, 1);
            assert.equal(salvarTarefas.mock.callCount(), 0);
        });
    });

    describe("fechar", () => {
        it("given o modal aberto, when fechar, then a view fecha", () => {
            // given
            const { controller, alarmeView } = criarCenario();
            controller.abrir(1);

            // when
            controller.fechar();

            // then
            assert.equal(alarmeView.fechar.mock.callCount(), 1);
        });
    });

    describe("verificar", () => {
        it("given um alarme na janela, when verificar duas vezes, then salva como disparado e avisa uma vez", () => {
            // given
            const alarme = { id: 10, prioridade: 2, disparado: false };
            const tarefa = criarTarefa("TODO", [alarme]);
            const { controller, alarmeView, salvarTarefas } = criarCenario(tarefa);

            // when
            controller.verificar();
            controller.verificar();

            // then
            assert.equal(alarme.disparado, true);
            assert.equal(salvarTarefas.mock.callCount(), 1);
            assert.deepEqual(alarmeView.avisarDisparo.mock.calls.map(chamada => chamada.arguments), [[tarefa, alarme]]);
        });

        it("given uma tarefa em BACKLOG, when verificar, then não avisa", () => {
            // given
            const tarefa = criarTarefa("BACKLOG", [{ id: 10, prioridade: 2, disparado: false }]);
            const { controller, alarmeView } = criarCenario(tarefa);

            // when
            controller.verificar();

            // then
            assert.equal(alarmeView.avisarDisparo.mock.callCount(), 0);
        });
    });
});
