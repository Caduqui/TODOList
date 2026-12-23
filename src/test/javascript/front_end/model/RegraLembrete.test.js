const { describe, it } = require("node:test");
const assert = require("node:assert/strict");

const { RegraLembrete } = require("../../../../main/javascript/front_end/model/RegraLembrete.js");

function criarTarefa(id, date, status = "TODO") {
    return { id, name: "Tarefa " + id, date, status };
}

function idsQuePedemLembrete(tarefas, agora) {
    return new RegraLembrete(() => agora).tarefasParaLembrar(tarefas).map(tarefa => tarefa.id);
}

describe("RegraLembrete", () => {
    describe("tarefasParaLembrar", () => {
        it("given tarefas com término na terça, na quinta e no sábado, when verificar na véspera de cada uma, then só a do dia seguinte pede lembrete", () => {
            // given
            const tarefas = [
                criarTarefa(1, "2030-01-08T18:00"),
                criarTarefa(2, "2030-01-10T18:00"),
                criarTarefa(3, "2030-01-12T18:00")
            ];

            // when
            const segunda = idsQuePedemLembrete(tarefas, new Date(2030, 0, 7, 9, 0));
            const quarta = idsQuePedemLembrete(tarefas, new Date(2030, 0, 9, 9, 0));
            const sexta = idsQuePedemLembrete(tarefas, new Date(2030, 0, 11, 9, 0));

            // then
            assert.deepEqual([segunda, quarta, sexta], [[1], [2], [3]]);
        });

        [
            { momento: "no minuto anterior à véspera", agora: new Date(2030, 0, 6, 23, 59), esperado: [] },
            { momento: "às 00:00 da véspera", agora: new Date(2030, 0, 7, 0, 0), esperado: [1] },
            { momento: "um minuto antes do término", agora: new Date(2030, 0, 8, 17, 59), esperado: [1] },
            { momento: "no horário do término", agora: new Date(2030, 0, 8, 18, 0), esperado: [] }
        ].forEach(({ momento, agora, esperado }) => {
            it(`given término na terça às 18:00, when verificar ${momento}, then ${esperado.length ? "pede" : "não pede"} lembrete`, () => {
                // given
                const tarefas = [criarTarefa(1, "2030-01-08T18:00")];

                // when
                const ids = idsQuePedemLembrete(tarefas, agora);

                // then
                assert.deepEqual(ids, esperado);
            });
        });

        it("given uma tarefa de cada status na janela, when verificar, then só DONE fica de fora", () => {
            // given
            const tarefas = ["BACKLOG", "TODO", "DOING", "DONE"]
                .map((status, indice) => criarTarefa(indice + 1, "2030-01-08T18:00", status));

            // when
            const ids = idsQuePedemLembrete(tarefas, new Date(2030, 0, 7, 9, 0));

            // then
            assert.deepEqual(ids, [1, 2, 3]);
        });

        it("given término no dia 1º, when verificar no último dia do mês anterior, then pede lembrete", () => {
            // given
            const tarefas = [criarTarefa(1, "2030-03-01T10:00")];

            // when
            const ids = idsQuePedemLembrete(tarefas, new Date(2030, 1, 28, 0, 0));

            // then
            assert.deepEqual(ids, [1]);
        });

        [
            { momento: "no minuto anterior à véspera", agora: new Date(2030, 0, 6, 23, 59), esperado: [] },
            { momento: "às 00:00 da véspera", agora: new Date(2030, 0, 7, 0, 0), esperado: [1] },
            { momento: "no fim do próprio dia", agora: new Date(2030, 0, 8, 23, 59), esperado: [1] },
            { momento: "às 00:00 do dia seguinte", agora: new Date(2030, 0, 9, 0, 0), esperado: [] }
        ].forEach(({ momento, agora, esperado }) => {
            it(`given término só com a data, when verificar ${momento}, then ${esperado.length ? "pede" : "não pede"} lembrete`, () => {
                // given
                const tarefas = [criarTarefa(1, "2030-01-08")];

                // when
                const ids = idsQuePedemLembrete(tarefas, agora);

                // then
                assert.deepEqual(ids, esperado);
            });
        });
    });
});
