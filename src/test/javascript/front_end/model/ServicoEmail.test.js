const { describe, it, mock } = require("node:test");
const assert = require("node:assert/strict");

const { ServicoEmail } = require("../../../../main/javascript/front_end/model/ServicoEmail.js");

const CONFIGURACAO = {
    destinatario: "sandubinha@example.com",
    serviceId: "service_teste",
    templateId: "template_teste",
    chavePublica: "chave_teste"
};
const TAREFA = {
    id: 1,
    name: "Entregar certificado",
    description: "Certificado do curso",
    date: "2030-01-08T18:05",
    priority: "4",
    category: "Trilhas",
    status: "TODO",
    alarmes: []
};

describe("ServicoEmail", () => {
    describe("enviarLembrete", () => {
        it("given uma tarefa e a configuração, when enviar, then faz um POST ao EmailJS com os dados da spec", async () => {
            // given
            const requisitar = mock.fn(async () => ({ ok: true }));

            // when
            await new ServicoEmail(requisitar).enviarLembrete(TAREFA, CONFIGURACAO);

            // then
            assert.equal(requisitar.mock.callCount(), 1);
            const [url, opcoes] = requisitar.mock.calls[0].arguments;
            assert.equal(url, "https://api.emailjs.com/api/v1.0/email/send");
            assert.equal(opcoes.method, "POST");
            assert.deepEqual(opcoes.headers, { "Content-Type": "application/json" });
            assert.deepEqual(JSON.parse(opcoes.body), {
                service_id: "service_teste",
                template_id: "template_teste",
                user_id: "chave_teste",
                template_params: {
                    destinatario: "sandubinha@example.com",
                    tarefa_nome: "Entregar certificado",
                    tarefa_descricao: "Certificado do curso",
                    tarefa_termino: "08/01/2030 18:05",
                    tarefa_prioridade: "4",
                    tarefa_categoria: "Trilhas",
                    tarefa_status: "TODO"
                }
            });
        });

        it("given término só com a data, when enviar, then o término sai sem hora", async () => {
            // given
            const requisitar = mock.fn(async () => ({ ok: true }));

            // when
            await new ServicoEmail(requisitar).enviarLembrete({ ...TAREFA, date: "2030-01-08" }, CONFIGURACAO);

            // then
            const corpo = JSON.parse(requisitar.mock.calls[0].arguments[1].body);
            assert.equal(corpo.template_params.tarefa_termino, "08/01/2030");
        });

        [
            { situacao: "uma resposta de sucesso", requisitar: async () => ({ ok: true }), esperado: true },
            { situacao: "uma resposta de erro", requisitar: async () => ({ ok: false, status: 422 }), esperado: false },
            {
                situacao: "uma falha de rede",
                requisitar: async () => {
                    throw new TypeError("Failed to fetch");
                },
                esperado: false
            }
        ].forEach(({ situacao, requisitar, esperado }) => {
            it(`given ${situacao}, when enviar, then devolve ${esperado}`, async () => {
                // given
                const servico = new ServicoEmail(requisitar);

                // when
                const enviou = await servico.enviarLembrete(TAREFA, CONFIGURACAO);

                // then
                assert.equal(enviou, esperado);
            });
        });
    });
});
