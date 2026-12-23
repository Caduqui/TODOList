const { describe, it } = require("node:test");
const assert = require("node:assert/strict");

const { ConfiguracaoEmail } = require("../../../../main/javascript/front_end/model/ConfiguracaoEmail.js");

const CHAVE = "todolist.configuracaoEmail";
const DADOS_VALIDOS = {
    destinatario: "sandubinha@example.com",
    serviceId: "service_teste",
    templateId: "template_teste",
    chavePublica: "chave_teste"
};

function criarStorageFalso(dadosIniciais = {}) {
    const dados = { ...dadosIniciais };

    return {
        getItem(chave) {
            return chave in dados ? dados[chave] : null;
        },
        setItem(chave, valor) {
            dados[chave] = String(valor);
        },
        removeItem(chave) {
            delete dados[chave];
        }
    };
}

function criarStorageQueFalha() {
    const falhar = () => {
        throw new Error("storage indisponível");
    };

    return { getItem: falhar, setItem: falhar, removeItem: falhar };
}

describe("ConfiguracaoEmail", () => {
    describe("validar", () => {
        it("given os quatro campos válidos, when validar, then não há erros", () => {
            // given
            const configuracao = new ConfiguracaoEmail(criarStorageFalso());

            // when
            const erros = configuracao.validar(DADOS_VALIDOS);

            // then
            assert.deepEqual(erros, {});
        });

        it("given e-mail sem domínio e chave pública vazia, when validar, then devolve as duas mensagens", () => {
            // given
            const configuracao = new ConfiguracaoEmail(criarStorageFalso());

            // when
            const erros = configuracao.validar({ ...DADOS_VALIDOS, destinatario: "sandubinha", chavePublica: "" });

            // then
            assert.deepEqual(erros, {
                destinatario: "Informe um e-mail válido.",
                chavePublica: "Informe a chave pública."
            });
        });

        it("given todos os campos só com espaços, when validar, then devolve a mensagem de cada um", () => {
            // given
            const configuracao = new ConfiguracaoEmail(criarStorageFalso());

            // when
            const erros = configuracao.validar({ destinatario: " ", serviceId: " ", templateId: " ", chavePublica: " " });

            // then
            assert.deepEqual(erros, {
                destinatario: "Informe um e-mail válido.",
                serviceId: "Informe o Service ID.",
                templateId: "Informe o Template ID.",
                chavePublica: "Informe a chave pública."
            });
        });

        ["", "a@b", "@example.com", "a@@example.com", "a b@example.com", "a@example.com, b@example.com"].forEach(destinatario => {
            it(`given o e-mail "${destinatario}", when validar, then é recusado`, () => {
                // given
                const configuracao = new ConfiguracaoEmail(criarStorageFalso());

                // when
                const erros = configuracao.validar({ ...DADOS_VALIDOS, destinatario });

                // then
                assert.deepEqual(erros, { destinatario: "Informe um e-mail válido." });
            });
        });

        it("given um e-mail válido com espaços nas pontas, when validar, then é aceito", () => {
            // given
            const configuracao = new ConfiguracaoEmail(criarStorageFalso());

            // when
            const erros = configuracao.validar({ ...DADOS_VALIDOS, destinatario: " sandubinha@example.com " });

            // then
            assert.deepEqual(erros, {});
        });
    });

    describe("salvar", () => {
        it("given valores com espaços nas pontas, when salvar, then outra instância lê os valores sem eles", () => {
            // given
            const storage = criarStorageFalso();
            const comEspacos = Object.fromEntries(
                Object.entries(DADOS_VALIDOS).map(([campo, valor]) => [campo, "  " + valor + " "]));

            // when
            const gravou = new ConfiguracaoEmail(storage).salvar(comEspacos);

            // then
            assert.equal(gravou, true);
            assert.deepEqual(new ConfiguracaoEmail(storage).ler(), DADOS_VALIDOS);
        });

        it("given um campo além dos quatro, when salvar, then ele não é gravado", () => {
            // given
            const storage = criarStorageFalso();

            // when
            new ConfiguracaoEmail(storage).salvar({ ...DADOS_VALIDOS, chavePrivada: "segredo" });

            // then
            assert.deepEqual(JSON.parse(storage.getItem(CHAVE)), DADOS_VALIDOS);
        });

        [
            { situacao: "um storage que falha", storage: criarStorageQueFalha() },
            { situacao: "nenhum storage", storage: null }
        ].forEach(({ situacao, storage }) => {
            it(`given ${situacao}, when salvar, then devolve false e a configuração vale em memória`, () => {
                // given
                const configuracao = new ConfiguracaoEmail(storage);

                // when
                const gravou = configuracao.salvar(DADOS_VALIDOS);

                // then
                assert.equal(gravou, false);
                assert.deepEqual(configuracao.ler(), DADOS_VALIDOS);
            });
        });
    });

    describe("ler", () => {
        it("given nada gravado, when ler, then devolve null", () => {
            // given
            const configuracao = new ConfiguracaoEmail(criarStorageFalso());

            // when
            const dados = configuracao.ler();

            // then
            assert.equal(dados, null);
        });

        ["{quebrado", "null", "[]", "42", '{"destinatario":"sandubinha@example.com"}'].forEach(conteudo => {
            it(`given o conteúdo gravado ${conteudo}, when ler, then devolve null`, () => {
                // given
                const configuracao = new ConfiguracaoEmail(criarStorageFalso({ [CHAVE]: conteudo }));

                // when
                const dados = configuracao.ler();

                // then
                assert.equal(dados, null);
            });
        });
    });

    describe("apagar", () => {
        it("given uma configuração gravada, when apagar, then ela some da memória e do storage", () => {
            // given
            const storage = criarStorageFalso();
            const configuracao = new ConfiguracaoEmail(storage);
            configuracao.salvar(DADOS_VALIDOS);

            // when
            const apagou = configuracao.apagar();

            // then
            assert.equal(apagou, true);
            assert.equal(configuracao.ler(), null);
            assert.equal(storage.getItem(CHAVE), null);
        });

        it("given um storage que falha, when apagar, then devolve false e a configuração deixa de valer em memória", () => {
            // given
            const configuracao = new ConfiguracaoEmail(criarStorageQueFalha());
            configuracao.salvar(DADOS_VALIDOS);

            // when
            const apagou = configuracao.apagar();

            // then
            assert.deepEqual([apagou, configuracao.ler()], [false, null]);
        });
    });
});
