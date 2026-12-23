const { describe, it, mock } = require("node:test");
const assert = require("node:assert/strict");

const MODEL = "../../../../main/javascript/front_end/model/";
const { ListaTarefas } = require(MODEL + "ListaTarefas.js");
const { RegraLembrete } = require(MODEL + "RegraLembrete.js");
const { RegistroLembretes } = require(MODEL + "RegistroLembretes.js");
const { ConfiguracaoEmail } = require(MODEL + "ConfiguracaoEmail.js");
const { LembreteController } = require("../../../../main/javascript/front_end/controller/LembreteController.js");

const VESPERA = new Date(2030, 0, 7, 9, 0);
const MINUTO_MS = 60 * 1000;
const DADOS_VALIDOS = {
    destinatario: "sandubinha@example.com",
    serviceId: "service_teste",
    templateId: "template_teste",
    chavePublica: "chave_teste"
};

function criarStorageFalso() {
    const dados = {};

    return {
        getItem: chave => chave in dados ? dados[chave] : null,
        setItem: (chave, valor) => {
            dados[chave] = String(valor);
        },
        removeItem: chave => {
            delete dados[chave];
        }
    };
}

function criarTarefa(id, dados = {}) {
    return { id, name: "Tarefa " + id, date: "2030-01-08T18:00", priority: "3", status: "TODO", alarmes: [], ...dados };
}

function criarCenario({
    tarefas = [criarTarefa(1)], configurado = true, storage = criarStorageFalso(), enviar = async () => true
} = {}) {
    let agora = VESPERA;
    const relogio = () => agora;
    const passos = [];
    const cenario = {
        listaTarefas: new ListaTarefas(relogio),
        regraLembrete: new RegraLembrete(relogio),
        registro: new RegistroLembretes(storage),
        configuracao: new ConfiguracaoEmail(storage),
        servicoEmail: {
            enviarLembrete: mock.fn((tarefa, configuracao) => {
                passos.push("envio " + tarefa.id);
                return enviar(tarefa, configuracao);
            })
        },
        lembreteView: {
            abrir: mock.fn(),
            fechar: mock.fn(),
            estaAberto: mock.fn(() => false),
            mostrarErros: mock.fn(),
            focarCampo: mock.fn(),
            avisarEnvio: mock.fn(),
            avisarFalha: mock.fn()
        },
        relogio,
        esperar: mock.fn(async milissegundos => {
            passos.push("espera " + milissegundos);
        }),
        avisarFalhaAoGravar: mock.fn()
    };

    cenario.listaTarefas.carregar(tarefas);
    if (configurado) {
        cenario.configuracao.salvar(DADOS_VALIDOS);
    }

    cenario.controller = new LembreteController(cenario);
    cenario.passos = passos;
    cenario.avancarMinutos = minutos => {
        agora = new Date(agora.getTime() + minutos * MINUTO_MS);
    };
    cenario.idsEnviados = () => cenario.servicoEmail.enviarLembrete.mock.calls.map(chamada => chamada.arguments[0].id);

    return cenario;
}

function criarEnvioControlado() {
    const respostas = [];

    return {
        enviar: () => new Promise(resolver => respostas.push(resolver)),
        responder: valor => respostas.shift()(valor)
    };
}

describe("LembreteController", () => {
    describe("verificar", () => {
        it("given nenhuma configuração, when verificar, then nada é enviado", async () => {
            // given
            const { controller, idsEnviados } = criarCenario({ configurado: false });

            // when
            await controller.verificar();

            // then
            assert.deepEqual(idsEnviados(), []);
        });

        it("given uma tarefa na janela, when verificar, then envia com a configuração gravada e avisa na página", async () => {
            // given
            const tarefa = criarTarefa(1);
            const { controller, servicoEmail, lembreteView } = criarCenario({ tarefas: [tarefa] });

            // when
            await controller.verificar();

            // then
            assert.deepEqual(servicoEmail.enviarLembrete.mock.calls[0].arguments, [tarefa, DADOS_VALIDOS]);
            assert.deepEqual(lembreteView.avisarEnvio.mock.calls[0].arguments, [tarefa, DADOS_VALIDOS.destinatario]);
            assert.equal(lembreteView.avisarFalha.mock.callCount(), 0);
        });

        it("given três tarefas na janela, when verificar, then envia uma por vez com espera depois de cada envio", async () => {
            // given
            const { controller, passos } = criarCenario({ tarefas: [criarTarefa(1), criarTarefa(2), criarTarefa(3)] });

            // when
            await controller.verificar();

            // then
            assert.deepEqual(passos, ["envio 1", "espera 1100", "envio 2", "espera 1100", "envio 3", "espera 1100"]);
        });

        it("given um lembrete já enviado, when verificar de novo e depois de recarregar, then não repete", async () => {
            // given
            const storage = criarStorageFalso();
            const antes = criarCenario({ storage });
            await antes.controller.verificar();
            const depois = criarCenario({ storage });

            // when
            await antes.controller.verificar();
            await depois.controller.verificar();

            // then
            assert.deepEqual([antes.idsEnviados(), depois.idsEnviados()], [[1], []]);
        });

        it("given um lembrete já enviado, when o término muda para outra data na janela, then envia outro", async () => {
            // given
            const { controller, listaTarefas, idsEnviados } = criarCenario();
            await controller.verificar();

            // when
            listaTarefas.editar(1, { date: "2030-01-08T20:00" });
            await controller.verificar();

            // then
            assert.deepEqual(idsEnviados(), [1, 1]);
        });

        it("given uma falha, when verificar após 1 e após 15 minutos, then só tenta de novo aos 15", async () => {
            // given
            const { controller, lembreteView, idsEnviados, avancarMinutos } = criarCenario({ enviar: async () => false });
            await controller.verificar();

            // when
            avancarMinutos(1);
            await controller.verificar();
            const aposUmMinuto = idsEnviados().length;
            avancarMinutos(14);
            await controller.verificar();

            // then
            assert.deepEqual([aposUmMinuto, idsEnviados().length], [1, 2]);
            assert.equal(lembreteView.avisarFalha.mock.calls[0].arguments[0].id, 1);
            assert.equal(lembreteView.avisarEnvio.mock.callCount(), 0);
        });

        it("given falha na primeira tarefa, when verificar, then a segunda é enviada", async () => {
            // given
            const { controller, lembreteView, idsEnviados } = criarCenario({
                tarefas: [criarTarefa(1), criarTarefa(2)],
                enviar: async tarefa => tarefa.id !== 1
            });

            // when
            await controller.verificar();

            // then
            assert.deepEqual(idsEnviados(), [1, 2]);
            assert.equal(lembreteView.avisarEnvio.mock.calls[0].arguments[0].id, 2);
        });

        it("given uma verificação em andamento, when verificar, then não começa outra", async () => {
            // given
            const { enviar, responder } = criarEnvioControlado();
            const { controller, idsEnviados } = criarCenario({ enviar });
            const primeira = controller.verificar();

            // when
            await controller.verificar();
            responder(true);
            await primeira;

            // then
            assert.deepEqual(idsEnviados(), [1]);
        });

        [
            { mudanca: "concluída", mudar: lista => lista.editar(2, { status: "DONE" }) },
            { mudanca: "removida", mudar: lista => lista.remover(2) }
        ].forEach(({ mudanca, mudar }) => {
            it(`given uma tarefa ${mudanca} durante a fila, when chega a vez dela, then não é enviada`, async () => {
                // given
                const { enviar, responder } = criarEnvioControlado();
                const { controller, listaTarefas, idsEnviados } = criarCenario({
                    tarefas: [criarTarefa(1), criarTarefa(2)],
                    enviar
                });
                const verificacao = controller.verificar();

                // when
                mudar(listaTarefas);
                responder(true);
                await verificacao;

                // then
                assert.deepEqual(idsEnviados(), [1]);
            });
        });

        it("given o storage indisponível, when um lembrete sai, then avisa a falha ao gravar e não repete", async () => {
            // given
            const { controller, idsEnviados, avisarFalhaAoGravar } = criarCenario({ storage: null });

            // when
            await controller.verificar();
            await controller.verificar();

            // then
            assert.deepEqual(idsEnviados(), [1]);
            assert.equal(avisarFalhaAoGravar.mock.callCount(), 1);
        });
    });

    describe("alternarConfiguracao", () => {
        it("given o formulário fechado, when alternar, then abre com o que está gravado", () => {
            // given
            const { controller, lembreteView } = criarCenario();

            // when
            controller.alternarConfiguracao();

            // then
            assert.deepEqual(lembreteView.abrir.mock.calls[0].arguments, [DADOS_VALIDOS]);
        });

        it("given o formulário aberto, when alternar, then fecha", () => {
            // given
            const { controller, lembreteView } = criarCenario();
            lembreteView.estaAberto.mock.mockImplementation(() => true);

            // when
            controller.alternarConfiguracao();

            // then
            assert.equal(lembreteView.fechar.mock.callCount(), 1);
            assert.equal(lembreteView.abrir.mock.callCount(), 0);
        });
    });

    describe("salvarConfiguracao", () => {
        it("given dados inválidos, when salvar, then mostra os erros, foca o primeiro e não grava nem envia", async () => {
            // given
            const { controller, configuracao, lembreteView, idsEnviados } = criarCenario({ configurado: false });

            // when
            await controller.salvarConfiguracao({ ...DADOS_VALIDOS, destinatario: "sandubinha", chavePublica: "" });

            // then
            assert.deepEqual(lembreteView.mostrarErros.mock.calls[0].arguments[0], {
                destinatario: "Informe um e-mail válido.",
                chavePublica: "Informe a chave pública."
            });
            assert.deepEqual(lembreteView.focarCampo.mock.calls[0].arguments, ["destinatario"]);
            assert.equal(lembreteView.fechar.mock.callCount(), 0);
            assert.equal(configuracao.ler(), null);
            assert.deepEqual(idsEnviados(), []);
        });

        it("given dados válidos, when salvar, then grava, fecha o formulário e verifica na hora", async () => {
            // given
            const { controller, configuracao, lembreteView, idsEnviados } = criarCenario({ configurado: false });

            // when
            await controller.salvarConfiguracao(DADOS_VALIDOS);

            // then
            assert.deepEqual(configuracao.ler(), DADOS_VALIDOS);
            assert.equal(lembreteView.fechar.mock.callCount(), 1);
            assert.deepEqual(idsEnviados(), [1]);
        });

        it("given um lembrete que falhou, when salvar a configuração, then tenta de novo na hora", async () => {
            // given
            const { controller, idsEnviados } = criarCenario({ enviar: async () => false });
            await controller.verificar();

            // when
            await controller.salvarConfiguracao(DADOS_VALIDOS);

            // then
            assert.deepEqual(idsEnviados(), [1, 1]);
        });

        it("given um envio em andamento com a configuração antiga, when salvar outra e o envio falhar, then tenta com a nova", async () => {
            // given
            const { enviar, responder } = criarEnvioControlado();
            const { controller, servicoEmail, lembreteView } = criarCenario({ enviar });
            const verificacao = controller.verificar();

            // when
            await controller.salvarConfiguracao({ ...DADOS_VALIDOS, serviceId: "service_novo" });
            responder(false);
            await new Promise(setImmediate);
            responder(true);
            await verificacao;

            // then
            const servicos = servicoEmail.enviarLembrete.mock.calls.map(chamada => chamada.arguments[1].serviceId);
            assert.deepEqual(servicos, ["service_teste", "service_novo"]);
            assert.equal(lembreteView.avisarFalha.mock.callCount(), 0);
        });

        it("given o storage indisponível, when salvar, then avisa a falha ao gravar", async () => {
            // given
            const { controller, avisarFalhaAoGravar } = criarCenario({ tarefas: [], configurado: false, storage: null });

            // when
            await controller.salvarConfiguracao(DADOS_VALIDOS);

            // then
            assert.equal(avisarFalhaAoGravar.mock.callCount(), 1);
        });
    });

    describe("desativar", () => {
        it("given uma configuração gravada, when desativar, then apaga, fecha o formulário e nada mais é enviado", async () => {
            // given
            const { controller, configuracao, lembreteView, idsEnviados } = criarCenario();

            // when
            controller.desativar();
            await controller.verificar();

            // then
            assert.equal(configuracao.ler(), null);
            assert.equal(lembreteView.fechar.mock.callCount(), 1);
            assert.deepEqual(idsEnviados(), []);
        });

        it("given uma fila em andamento, when desativar, then as próximas tarefas não são enviadas", async () => {
            // given
            const { enviar, responder } = criarEnvioControlado();
            const { controller, idsEnviados } = criarCenario({ tarefas: [criarTarefa(1), criarTarefa(2)], enviar });
            const verificacao = controller.verificar();

            // when
            controller.desativar();
            responder(true);
            await verificacao;

            // then
            assert.deepEqual(idsEnviados(), [1]);
        });
    });
});
