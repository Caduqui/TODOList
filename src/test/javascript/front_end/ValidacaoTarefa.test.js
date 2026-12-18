const { describe, it } = require("node:test");
const assert = require("node:assert/strict");
const { ValidacaoTarefa } = require("../../../main/javascript/front_end/ValidacaoTarefa.js");

const MENSAGEM_PRIORIDADE = "A prioridade deve ser um número inteiro de 1 a 5.";
const MENSAGEM_NOME = "Informe o nome da tarefa.";

function criarValidacao() {
    return new ValidacaoTarefa(() => new Date(2030, 0, 10, 10, 0));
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
});
