const { describe, it } = require("node:test");
const assert = require("node:assert/strict");
const { ValidacaoTarefa } = require("../../../../main/javascript/front_end/model/ValidacaoTarefa.js");

const MENSAGEM_PRIORIDADE = "A prioridade deve ser um número inteiro de 1 a 5.";
const MENSAGEM_NOME = "Informe o nome da tarefa.";
const MENSAGEM_DATA_VAZIA = "Informe a data de término.";
const MENSAGEM_DATA_INVALIDA = "Data de término inválida.";
const MENSAGEM_DATA_PASSADA = "A data de término não pode ser anterior à data e hora atuais.";

function dadosValidos() {
    return {
        name: "Estudar Regex",
        description: "Ler sobre expressões regulares",
        date: "2030-01-11T18:00",
        priority: "3",
        category: "Estudos",
        status: "BACKLOG"
    };
}

function criarValidacao(agora = new Date(2030, 0, 10, 10, 0)) {
    return new ValidacaoTarefa(() => agora);
}

describe("ValidacaoTarefa", () => {
    describe("validarPrioridade", () => {
        it("given prioridades de 1 a 5, when validar, then devolve null", () => {
            // given
            const validacao = criarValidacao();
            const prioridades = ["1", "2", "3", "4", "5"];

            // when
            const resultados = prioridades.map(prioridade => validacao.validarPrioridade(prioridade));

            // then
            assert.deepEqual(resultados, [null, null, null, null, null]);
        });

        it("given prioridades vazia, fora de 1 a 5, decimal, com zero ou sinal à esquerda e texto, when validar, then devolve a mensagem da prioridade", () => {
            // given
            const validacao = criarValidacao();
            const prioridades = ["", "0", "6", "10", "-1", "2.5", "05", "+3", "abc"];

            // when
            const resultados = prioridades.map(prioridade => validacao.validarPrioridade(prioridade));

            // then
            resultados.forEach(resultado => assert.equal(resultado, MENSAGEM_PRIORIDADE));
        });
    });

    describe("validarTexto", () => {
        it("given um texto com letras, when validar, then devolve null", () => {
            // given
            const validacao = criarValidacao();

            // when
            const resultado = validacao.validarTexto("Estudar", MENSAGEM_NOME);

            // then
            assert.equal(resultado, null);
        });

        it("given um texto com espaços nas pontas, when validar, then devolve null", () => {
            // given
            const validacao = criarValidacao();

            // when
            const resultado = validacao.validarTexto("  Estudar ", MENSAGEM_NOME);

            // then
            assert.equal(resultado, null);
        });

        it("given um texto vazio, when validar com a mensagem do campo, then devolve essa mensagem", () => {
            // given
            const validacao = criarValidacao();

            // when
            const resultado = validacao.validarTexto("", MENSAGEM_NOME);

            // then
            assert.equal(resultado, MENSAGEM_NOME);
        });

        it("given um texto só com espaços, tabulação e quebra de linha, when validar com a mensagem do campo, then devolve essa mensagem", () => {
            // given
            const validacao = criarValidacao();

            // when
            const resultado = validacao.validarTexto("   \t\n ", MENSAGEM_NOME);

            // then
            assert.equal(resultado, MENSAGEM_NOME);
        });
    });

    describe("validarData", () => {
        it("given uma data vazia, when validar, then devolve a mensagem de data vazia", () => {
            // given
            const validacao = criarValidacao();

            // when
            const resultado = validacao.validarData("");

            // then
            assert.equal(resultado, MENSAGEM_DATA_VAZIA);
        });

        it("given datas fora do formato aaaa-mm-ddThh:mm ou inexistentes no calendário, when validar, then devolve a mensagem de data inválida", () => {
            // given
            const validacao = criarValidacao();
            const datas = [
                "2030-13-10T18:00",
                "2030-01-32T18:00",
                "2030-01-10T24:00",
                "2030-01-10T18:60",
                "2030-04-31T10:00",
                "2029-02-29T10:00",
                "10/01/2030 18:00",
                "2030-01-10"
            ];

            // when
            const resultados = datas.map(data => validacao.validarData(data));

            // then
            resultados.forEach(resultado => assert.equal(resultado, MENSAGEM_DATA_INVALIDA));
        });

        it("given 29 de fevereiro de ano bissexto no futuro, when validar, then devolve null", () => {
            // given
            const validacao = criarValidacao();

            // when
            const resultado = validacao.validarData("2032-02-29T10:00");

            // then
            assert.equal(resultado, null);
        });

        it("given agora às 10:00 e vencimento às 09:59 do mesmo dia, when validar, then devolve a mensagem de data passada", () => {
            // given
            const validacao = criarValidacao();

            // when
            const resultado = validacao.validarData("2030-01-10T09:59");

            // then
            assert.equal(resultado, MENSAGEM_DATA_PASSADA);
        });

        it("given agora às 10:00 e vencimento às 10:00 ou 10:01 do mesmo dia, when validar, then devolve null", () => {
            // given
            const validacao = criarValidacao();

            // when
            const resultados = ["2030-01-10T10:00", "2030-01-10T10:01"].map(data => validacao.validarData(data));

            // then
            assert.deepEqual(resultados, [null, null]);
        });

        it("given agora às 10:00:45 e vencimento às 10:00 do mesmo dia, when validar, then devolve null porque a comparação é até o minuto", () => {
            // given
            const validacao = criarValidacao(new Date(2030, 0, 10, 10, 0, 45));

            // when
            const resultado = validacao.validarData("2030-01-10T10:00");

            // then
            assert.equal(resultado, null);
        });

        it("given uma data passada igual à data gravada, when validar, then devolve null", () => {
            // given
            const validacao = criarValidacao();

            // when
            const resultado = validacao.validarData("2026-08-18T09:00", "2026-08-18T09:00");

            // then
            assert.equal(resultado, null);
        });

        it("given uma data passada diferente da data gravada, when validar, then devolve a mensagem de data passada", () => {
            // given
            const validacao = criarValidacao();

            // when
            const resultado = validacao.validarData("2026-08-19T09:00", "2026-08-18T09:00");

            // then
            assert.equal(resultado, MENSAGEM_DATA_PASSADA);
        });

        it("given uma data fora do formato igual à data gravada, when validar, then devolve a mensagem de data inválida", () => {
            // given
            const validacao = criarValidacao();

            // when
            const resultado = validacao.validarData("2026-08-18", "2026-08-18");

            // then
            assert.equal(resultado, MENSAGEM_DATA_INVALIDA);
        });
    });

    describe("validar", () => {
        it("given todos os campos válidos, when validar, then devolve um objeto vazio", () => {
            // given
            const validacao = criarValidacao();

            // when
            const erros = validacao.validar(dadosValidos());

            // then
            assert.deepEqual(erros, {});
        });

        it("given todos os campos vazios, when validar, then devolve os cinco erros na ordem do formulário", () => {
            // given
            const validacao = criarValidacao();
            const dados = { name: "", description: "", date: "", priority: "", category: "", status: "BACKLOG" };

            // when
            const erros = validacao.validar(dados);

            // then
            assert.deepEqual(Object.entries(erros), [
                ["name", MENSAGEM_NOME],
                ["description", "Informe a descrição da tarefa."],
                ["date", MENSAGEM_DATA_VAZIA],
                ["priority", MENSAGEM_PRIORIDADE],
                ["category", "Informe a categoria da tarefa."]
            ]);
        });

        it("given só a prioridade e a categoria inválidas, when validar, then devolve só esses dois erros", () => {
            // given
            const validacao = criarValidacao();
            const dados = { ...dadosValidos(), priority: "7", category: "   " };

            // when
            const erros = validacao.validar(dados);

            // then
            assert.deepEqual(erros, {
                priority: MENSAGEM_PRIORIDADE,
                category: "Informe a categoria da tarefa."
            });
        });

        it("given uma data passada igual à data gravada, when validar, then não há erro de data", () => {
            // given
            const validacao = criarValidacao();
            const dados = { ...dadosValidos(), date: "2026-08-18T09:00" };

            // when
            const erros = validacao.validar(dados, "2026-08-18T09:00");

            // then
            assert.deepEqual(erros, {});
        });

        it("given uma data passada sem data gravada, when validar, then devolve o erro de data passada", () => {
            // given
            const validacao = criarValidacao();
            const dados = { ...dadosValidos(), date: "2026-08-18T09:00" };

            // when
            const erros = validacao.validar(dados);

            // then
            assert.deepEqual(erros, { date: MENSAGEM_DATA_PASSADA });
        });
    });
});
