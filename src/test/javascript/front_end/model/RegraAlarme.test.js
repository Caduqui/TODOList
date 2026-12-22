const { describe, it } = require("node:test");
const assert = require("node:assert/strict");
const { RegraAlarme } = require("../../../../main/javascript/front_end/model/RegraAlarme.js");

const VENCIMENTO = "2030-01-10T18:00";
const HORARIO_ALARME_PRIORIDADE_1 = new Date(2030, 0, 10, 16, 0);

function criarRegra(agora = new Date(2030, 0, 10, 17, 0)) {
    return new RegraAlarme(() => agora);
}

function criarTarefa(status, alarmes) {
    return {
        id: 1,
        name: "Pagar conta",
        description: "Boleto",
        date: VENCIMENTO,
        priority: 3,
        category: "Casa",
        status: status,
        alarmes: alarmes
    };
}

function criarAlarme(prioridade = 1, disparado = false) {
    return { id: 10, prioridade: prioridade, disparado: disparado };
}

describe("RegraAlarme", () => {
    describe("horasAntecedencia", () => {
        it("given as prioridades de 1 a 5, when consultar, then devolve 2, 4, 6, 12 e 24 horas", () => {
            // given
            const regra = criarRegra();
            const prioridades = [1, 2, 3, 4, 5];

            // when
            const horas = prioridades.map(prioridade => regra.horasAntecedencia(prioridade));

            // then
            assert.deepEqual(horas, [2, 4, 6, 12, 24]);
        });

        it("given a prioridade como texto, when consultar, then trata como número", () => {
            // given
            const regra = criarRegra();

            // when
            const horas = regra.horasAntecedencia("4");

            // then
            assert.equal(horas, 12);
        });

        it("given prioridades fora de 1 a 5, when consultar, then lança erro de prioridade inválida", () => {
            // given
            const regra = criarRegra();
            const prioridades = [0, 6, undefined];

            // when / then
            prioridades.forEach(prioridade => {
                assert.throws(() => regra.horasAntecedencia(prioridade), { message: "Prioridade inválida" });
            });
        });
    });

    describe("horarioDisparo", () => {
        it("given uma tarefa que vence às 18h e um alarme de prioridade 4, when calcular, then devolve 12 horas antes", () => {
            // given
            const regra = criarRegra();
            const tarefa = criarTarefa("TODO", []);

            // when
            const horario = regra.horarioDisparo(tarefa, criarAlarme(4));

            // then
            assert.deepEqual(horario, new Date(2030, 0, 10, 6, 0));
        });
    });

    describe("alarmesParaDisparar", () => {
        it("given tarefas em TODO e DOING com alarme dentro da janela, when consultar, then devolve os pares tarefa e alarme", () => {
            // given
            const regra = criarRegra();
            const alarmeTodo = criarAlarme();
            const alarmeDoing = criarAlarme();
            const tarefaTodo = criarTarefa("TODO", [alarmeTodo]);
            const tarefaDoing = criarTarefa("DOING", [alarmeDoing]);

            // when
            const paraDisparar = regra.alarmesParaDisparar([tarefaTodo, tarefaDoing]);

            // then
            assert.deepEqual(paraDisparar, [
                { tarefa: tarefaTodo, alarme: alarmeTodo },
                { tarefa: tarefaDoing, alarme: alarmeDoing }
            ]);
        });

        it("given tarefas em BACKLOG e DONE com alarme dentro da janela, when consultar, then não devolve nenhum", () => {
            // given
            const regra = criarRegra();
            const tarefas = [criarTarefa("BACKLOG", [criarAlarme()]), criarTarefa("DONE", [criarAlarme()])];

            // when
            const paraDisparar = regra.alarmesParaDisparar(tarefas);

            // then
            assert.deepEqual(paraDisparar, []);
        });

        it("given um alarme já disparado, when consultar, then não devolve de novo", () => {
            // given
            const regra = criarRegra();
            const tarefa = criarTarefa("TODO", [criarAlarme(1, true)]);

            // when
            const paraDisparar = regra.alarmesParaDisparar([tarefa]);

            // then
            assert.deepEqual(paraDisparar, []);
        });

        it("given agora antes, no horário, um minuto antes do vencimento e no vencimento, when consultar, then só dispara do horário até antes do vencimento", () => {
            // given
            const momentos = [
                new Date(2030, 0, 10, 15, 59),
                HORARIO_ALARME_PRIORIDADE_1,
                new Date(2030, 0, 10, 17, 59),
                new Date(2030, 0, 10, 18, 0)
            ];

            // when
            const quantidades = momentos.map(agora => {
                const tarefa = criarTarefa("TODO", [criarAlarme(1)]);
                return criarRegra(agora).alarmesParaDisparar([tarefa]).length;
            });

            // then
            assert.deepEqual(quantidades, [0, 1, 1, 0]);
        });

        it("given uma tarefa sem a lista de alarmes, when consultar, then não devolve nenhum e não lança erro", () => {
            // given
            const regra = criarRegra();
            const tarefa = criarTarefa("TODO", undefined);

            // when
            const paraDisparar = regra.alarmesParaDisparar([tarefa]);

            // then
            assert.deepEqual(paraDisparar, []);
        });

        it("given às 15h uma tarefa com alarme de 24 horas e outro de 2 horas, when consultar, then devolve só o de 24 horas", () => {
            // given
            const regra = criarRegra(new Date(2030, 0, 10, 15, 0));
            const alarmeDe24Horas = { id: 11, prioridade: 5, disparado: false };
            const alarmeDe2Horas = { id: 12, prioridade: 1, disparado: false };
            const tarefa = criarTarefa("TODO", [alarmeDe24Horas, alarmeDe2Horas]);

            // when
            const paraDisparar = regra.alarmesParaDisparar([tarefa]);

            // then
            assert.deepEqual(paraDisparar, [{ tarefa: tarefa, alarme: alarmeDe24Horas }]);
        });
    });
});
