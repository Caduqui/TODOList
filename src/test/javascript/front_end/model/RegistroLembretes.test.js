const { describe, it } = require("node:test");
const assert = require("node:assert/strict");

const { RegistroLembretes } = require("../../../../main/javascript/front_end/model/RegistroLembretes.js");

const CHAVE = "todolist.lembretesEnviados";
const TAREFA = { id: 1, name: "Entregar certificado", date: "2030-01-08T18:00", status: "TODO" };

function criarStorageFalso(dadosIniciais = {}) {
    const dados = { ...dadosIniciais };

    return {
        getItem(chave) {
            return chave in dados ? dados[chave] : null;
        },
        setItem(chave, valor) {
            dados[chave] = String(valor);
        }
    };
}

function criarStorageQueFalha() {
    return {
        getItem() {
            throw new Error("storage indisponível");
        },
        setItem() {
            throw new Error("storage indisponível");
        }
    };
}

describe("RegistroLembretes", () => {
    describe("foiEnviado", () => {
        it("given nenhum lembrete registrado, when consultar, then não consta como enviado", () => {
            // given
            const registro = new RegistroLembretes(criarStorageFalso());

            // when
            const enviado = registro.foiEnviado(TAREFA);

            // then
            assert.equal(enviado, false);
        });

        it("given um lembrete registrado, when consultar em outra instância com o mesmo storage, then consta como enviado", () => {
            // given
            const storage = criarStorageFalso();
            new RegistroLembretes(storage).registrar(TAREFA);

            // when
            const enviado = new RegistroLembretes(storage).foiEnviado(TAREFA);

            // then
            assert.equal(enviado, true);
        });

        it("given um lembrete registrado, when só o nome e o status mudam, then continua como enviado", () => {
            // given
            const registro = new RegistroLembretes(criarStorageFalso());
            registro.registrar(TAREFA);

            // when
            const enviado = registro.foiEnviado({ ...TAREFA, name: "Outro nome", status: "DOING" });

            // then
            assert.equal(enviado, true);
        });

        it("given um lembrete registrado, when consultar outra tarefa com o mesmo término, then não consta", () => {
            // given
            const registro = new RegistroLembretes(criarStorageFalso());
            registro.registrar(TAREFA);

            // when
            const enviado = registro.foiEnviado({ ...TAREFA, id: 2 });

            // then
            assert.equal(enviado, false);
        });

        it("given lembretes de dois términos da mesma tarefa, when consultar, then os dois constam e um terceiro não", () => {
            // given
            const registro = new RegistroLembretes(criarStorageFalso());
            const comTermino = date => ({ ...TAREFA, date });
            registro.registrar(TAREFA);
            registro.registrar(comTermino("2030-01-09T18:00"));

            // when
            const enviados = [TAREFA.date, "2030-01-09T18:00", "2030-01-10T18:00"]
                .map(date => registro.foiEnviado(comTermino(date)));

            // then
            assert.deepEqual(enviados, [true, true, false]);
        });

        ["{quebrado", "null", "{}", "42"].forEach(conteudo => {
            it(`given o conteúdo gravado ${conteudo}, when consultar e registrar, then o registro começa vazio e volta a funcionar`, () => {
                // given
                const registro = new RegistroLembretes(criarStorageFalso({ [CHAVE]: conteudo }));

                // when
                const antes = registro.foiEnviado(TAREFA);
                registro.registrar(TAREFA);

                // then
                assert.deepEqual([antes, registro.foiEnviado(TAREFA)], [false, true]);
            });
        });
    });

    describe("registrar", () => {
        it("given um storage que funciona, when registrar, then grava na chave dos lembretes e devolve true", () => {
            // given
            const storage = criarStorageFalso();

            // when
            const gravou = new RegistroLembretes(storage).registrar(TAREFA);

            // then
            assert.equal(gravou, true);
            assert.notEqual(storage.getItem(CHAVE), null);
        });

        [
            { situacao: "um storage que falha", storage: criarStorageQueFalha() },
            { situacao: "nenhum storage", storage: null }
        ].forEach(({ situacao, storage }) => {
            it(`given ${situacao}, when registrar, then devolve false e o registro vale em memória`, () => {
                // given
                const registro = new RegistroLembretes(storage);

                // when
                const gravou = registro.registrar(TAREFA);

                // then
                assert.deepEqual([gravou, registro.foiEnviado(TAREFA)], [false, true]);
            });
        });
    });
});
