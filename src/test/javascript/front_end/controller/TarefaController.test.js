const { describe, it, mock } = require("node:test");
const assert = require("node:assert/strict");

const MODEL = "../../../../main/javascript/front_end/model/";
const { ListaTarefas } = require(MODEL + "ListaTarefas.js");
const { ArmazenamentoTarefas } = require(MODEL + "ArmazenamentoTarefas.js");
const { SelecaoTarefas } = require(MODEL + "SelecaoTarefas.js");
const { MudancaStatusEmMassa } = require(MODEL + "MudancaStatusEmMassa.js");
const { ValidacaoTarefa } = require(MODEL + "ValidacaoTarefa.js");
const { TarefaController } = require("../../../../main/javascript/front_end/controller/TarefaController.js");

const AGORA = new Date(2026, 9, 12, 17, 0);
const CHAVE = "todolist.tarefas";

function criarTarefa(id, status = "TODO") {
    return {
        id,
        name: "Tarefa " + id,
        description: "Descrição " + id,
        date: "2026-10-20T10:00",
        priority: "3",
        category: "Trabalho",
        status,
        alarmes: []
    };
}

function dadosDoFormulario(alteracoes = {}) {
    const { id, alarmes, ...dados } = criarTarefa(0);

    return { ...dados, name: "Estudar", ...alteracoes };
}

function criarStorage(conteudo) {
    const dados = conteudo === undefined ? {} : { [CHAVE]: conteudo };

    return {
        getItem: chave => chave in dados ? dados[chave] : null,
        setItem: (chave, valor) => {
            dados[chave] = valor;
        }
    };
}

function criarFormularioView() {
    let aberto = false;

    return {
        abrir: mock.fn(() => {
            aberto = true;
        }),
        fechar: mock.fn(() => {
            aberto = false;
        }),
        estaAberto: () => aberto,
        limpar: mock.fn(),
        preencher: mock.fn(),
        mostrarErros: mock.fn(),
        focarCampo: mock.fn()
    };
}

async function criarCenario({ tarefas = [], storage = criarStorage(JSON.stringify(tarefas)), iniciais } = {}) {
    const cenario = {
        storage,
        listaTarefas: new ListaTarefas(() => AGORA),
        selecao: new SelecaoTarefas(),
        quadroView: { mostrarTarefas: mock.fn(), mostrarAvisoStorage: mock.fn() },
        formularioView: criarFormularioView(),
        acaoMassaView: { mostrarSelecao: mock.fn(), mostrarMensagem: mock.fn() },
        buscarTarefasIniciais: mock.fn(iniciais || (async () => []))
    };

    cenario.controller = new TarefaController({
        ...cenario,
        armazenamento: new ArmazenamentoTarefas(storage),
        mudancaStatus: new MudancaStatusEmMassa(),
        validacao: new ValidacaoTarefa(() => AGORA)
    });
    await cenario.controller.iniciar();

    return cenario;
}

function gravadas(storage) {
    return JSON.parse(storage.getItem(CHAVE));
}

function ultimosArgumentos(funcao) {
    return funcao.mock.calls.at(-1).arguments;
}

describe("TarefaController", () => {
    describe("iniciar", () => {
        it("given tarefas gravadas, when iniciar, then mostra as tarefas sem buscar as iniciais", async () => {
            // given
            const tarefas = [criarTarefa(1)];

            // when
            const { quadroView, buscarTarefasIniciais } = await criarCenario({ tarefas });

            // then
            assert.deepEqual(ultimosArgumentos(quadroView.mostrarTarefas), [tarefas, []]);
            assert.equal(buscarTarefasIniciais.mock.callCount(), 0);
        });

        it("given nada gravado, when iniciar, then mostra e grava as tarefas iniciais", async () => {
            // given
            const tarefas = [criarTarefa(1)];
            const storage = criarStorage();

            // when
            const { quadroView } = await criarCenario({ storage, iniciais: async () => tarefas });

            // then
            assert.deepEqual(ultimosArgumentos(quadroView.mostrarTarefas), [tarefas, []]);
            assert.deepEqual(gravadas(storage), tarefas);
        });

        it("given falha ao buscar as iniciais, when iniciar, then registra o erro e não grava", async t => {
            // given
            const registro = t.mock.method(console, "error", () => {});
            const storage = criarStorage();
            const falha = async () => {
                throw new Error("sem rede");
            };

            // when
            await criarCenario({ storage, iniciais: falha });

            // then
            assert.equal(registro.mock.callCount(), 1);
            assert.equal(storage.getItem(CHAVE), null);
        });
    });

    describe("salvar", () => {
        it("given um storage que falha, when salvar, then mostra o aviso", async () => {
            // given
            const storage = criarStorage("[]");
            const { controller, quadroView } = await criarCenario({ storage });
            storage.setItem = () => {
                throw new Error("cheio");
            };

            // when
            controller.salvar();

            // then
            assert.deepEqual(ultimosArgumentos(quadroView.mostrarAvisoStorage), [true]);
        });

        it("given um storage que grava, when salvar, then esconde o aviso", async () => {
            // given
            const { controller, quadroView } = await criarCenario();

            // when
            controller.salvar();

            // then
            assert.deepEqual(ultimosArgumentos(quadroView.mostrarAvisoStorage), [false]);
        });
    });

    describe("alternarFormulario", () => {
        it("given o formulário fechado, when alternarFormulario, then limpa em BACKLOG e abre", async () => {
            // given
            const { controller, formularioView } = await criarCenario();

            // when
            controller.alternarFormulario();

            // then
            assert.deepEqual(ultimosArgumentos(formularioView.limpar), ["BACKLOG"]);
            assert.equal(formularioView.estaAberto(), true);
        });

        it("given o formulário aberto, when alternarFormulario, then fecha", async () => {
            // given
            const { controller, formularioView } = await criarCenario();
            controller.alternarFormulario();

            // when
            controller.alternarFormulario();

            // then
            assert.equal(formularioView.estaAberto(), false);
        });

        it("given uma edição em andamento, when alternarFormulario e enviar, then cria em vez de editar", async () => {
            // given
            const { controller, listaTarefas } = await criarCenario({ tarefas: [criarTarefa(1)] });
            controller.prepararEdicao(1);

            // when
            controller.alternarFormulario();
            controller.enviarFormulario(dadosDoFormulario());

            // then
            assert.equal(listaTarefas.todas().length, 2);
            assert.equal(listaTarefas.buscar(1).name, "Tarefa 1");
        });
    });

    describe("prepararEdicao", () => {
        it("given uma tarefa, when prepararEdicao, then preenche e abre o formulário", async () => {
            // given
            const tarefa = criarTarefa(1);
            const { controller, formularioView } = await criarCenario({ tarefas: [tarefa] });

            // when
            controller.prepararEdicao(1);

            // then
            assert.deepEqual(ultimosArgumentos(formularioView.preencher), [tarefa]);
            assert.equal(formularioView.estaAberto(), true);
        });

        it("given um id que não existe, when prepararEdicao, then o formulário continua fechado", async () => {
            // given
            const { controller, formularioView } = await criarCenario();

            // when
            controller.prepararEdicao(99);

            // then
            assert.equal(formularioView.estaAberto(), false);
        });
    });

    describe("enviarFormulario", () => {
        it("given dados válidos, when enviarFormulario, then cria, grava, redesenha e fecha", async () => {
            // given
            const { controller, storage, quadroView, formularioView } = await criarCenario();
            const dados = dadosDoFormulario();
            const criada = { id: AGORA.getTime(), ...dados, alarmes: [] };
            controller.alternarFormulario();

            // when
            controller.enviarFormulario(dados);

            // then
            assert.deepEqual(gravadas(storage), [criada]);
            assert.deepEqual(ultimosArgumentos(quadroView.mostrarTarefas), [[criada], []]);
            assert.equal(formularioView.estaAberto(), false);
        });

        it("given dados inválidos, when enviarFormulario, then mostra os erros, foca o primeiro e não grava", async () => {
            // given
            const { controller, storage, formularioView } = await criarCenario();
            controller.alternarFormulario();

            // when
            controller.enviarFormulario(dadosDoFormulario({ description: " ", priority: "7" }));

            // then
            assert.deepEqual(Object.keys(ultimosArgumentos(formularioView.mostrarErros)[0]), ["description", "priority"]);
            assert.deepEqual(ultimosArgumentos(formularioView.focarCampo), ["description"]);
            assert.equal(formularioView.estaAberto(), true);
            assert.deepEqual(gravadas(storage), []);
        });

        it("given uma edição, when enviarFormulario, then altera a tarefa e grava", async () => {
            // given
            const { controller, storage } = await criarCenario({ tarefas: [criarTarefa(1)] });
            const dados = dadosDoFormulario({ status: "DOING" });
            controller.prepararEdicao(1);

            // when
            controller.enviarFormulario(dados);

            // then
            assert.deepEqual(gravadas(storage), [{ id: 1, ...dados, alarmes: [] }]);
        });

        it("given uma tarefa vencida em edição, when enviarFormulario sem mudar a data, then é aceita", async () => {
            // given
            const vencida = { ...criarTarefa(1), date: "2026-01-01T10:00" };
            const { controller, listaTarefas } = await criarCenario({ tarefas: [vencida] });
            controller.prepararEdicao(1);

            // when
            controller.enviarFormulario(dadosDoFormulario({ date: vencida.date }));

            // then
            assert.equal(listaTarefas.buscar(1).name, "Estudar");
        });
    });

    describe("remover", () => {
        it("given uma tarefa selecionada, when remover, then sai da lista, da seleção e do que está gravado", async () => {
            // given
            const { controller, storage, selecao, quadroView } = await criarCenario({ tarefas: [criarTarefa(1)] });
            controller.alternarSelecao(1, true);

            // when
            controller.remover(1);

            // then
            assert.deepEqual(gravadas(storage), []);
            assert.equal(selecao.quantidade(), 0);
            assert.deepEqual(ultimosArgumentos(quadroView.mostrarTarefas), [[], []]);
        });
    });

    describe("alternarSelecao", () => {
        it("given uma mensagem anterior, when alternarSelecao, then atualiza o contador e limpa a mensagem", async () => {
            // given
            const { controller, acaoMassaView } = await criarCenario({ tarefas: [criarTarefa(1)] });

            // when
            controller.alternarSelecao(1, true);

            // then
            assert.deepEqual(ultimosArgumentos(acaoMassaView.mostrarSelecao), ["1 selecionada", true]);
            assert.deepEqual(ultimosArgumentos(acaoMassaView.mostrarMensagem), [""]);
        });
    });

    describe("mudarStatusDasSelecionadas", () => {
        it("given duas selecionadas, when mudarStatusDasSelecionadas, then grava, limpa a seleção e mostra o resumo", async () => {
            // given
            const { controller, storage, selecao, acaoMassaView } = await criarCenario({
                tarefas: [criarTarefa(1), criarTarefa(2), criarTarefa(3)]
            });
            controller.alternarSelecao(1, true);
            controller.alternarSelecao(2, true);

            // when
            controller.mudarStatusDasSelecionadas("DONE");

            // then
            assert.deepEqual(gravadas(storage).map(tarefa => tarefa.status), ["DONE", "DONE", "TODO"]);
            assert.equal(selecao.quantidade(), 0);
            assert.deepEqual(ultimosArgumentos(acaoMassaView.mostrarSelecao), ["0 selecionadas", false]);
            assert.deepEqual(ultimosArgumentos(acaoMassaView.mostrarMensagem), ["2 tarefas movidas para DONE"]);
        });

        it("given nenhuma selecionada, when mudarStatusDasSelecionadas, then nada acontece", async () => {
            // given
            const { controller, acaoMassaView } = await criarCenario({ tarefas: [criarTarefa(1)] });

            // when
            controller.mudarStatusDasSelecionadas("DONE");

            // then
            assert.equal(acaoMassaView.mostrarMensagem.mock.callCount(), 0);
        });
    });
});
