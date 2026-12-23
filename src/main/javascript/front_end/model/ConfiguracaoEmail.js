class ConfiguracaoEmail {
    static REGRAS = {
        destinatario: { formato: /^[^\s@]+@[^\s@]+\.[^\s@]+$/, mensagem: "Informe um e-mail válido." },
        serviceId: { formato: /\S/, mensagem: "Informe o Service ID." },
        templateId: { formato: /\S/, mensagem: "Informe o Template ID." },
        chavePublica: { formato: /\S/, mensagem: "Informe a chave pública." }
    };

    constructor(storage, chave = "todolist.configuracaoEmail") {
        this.storage = storage;
        this.chave = chave;
        this.dados = this.carregar();
    }

    validar(dados) {
        const normalizados = this.normalizar(dados);
        const erros = {};

        Object.entries(ConfiguracaoEmail.REGRAS).forEach(([campo, { formato, mensagem }]) => {
            if (!formato.test(normalizados[campo])) {
                erros[campo] = mensagem;
            }
        });

        return erros;
    }

    ler() {
        return this.dados;
    }

    salvar(dados) {
        this.dados = this.normalizar(dados);

        try {
            this.storage.setItem(this.chave, JSON.stringify(this.dados));
            return true;
        } catch (erro) {
            return false;
        }
    }

    apagar() {
        this.dados = null;

        try {
            this.storage.removeItem(this.chave);
            return true;
        } catch (erro) {
            return false;
        }
    }

    normalizar(dados) {
        const normalizados = {};

        Object.keys(ConfiguracaoEmail.REGRAS).forEach(campo => {
            normalizados[campo] = String(dados[campo] ?? "").trim();
        });

        return normalizados;
    }

    carregar() {
        try {
            const dados = JSON.parse(this.storage.getItem(this.chave));

            if (dados === null || Object.keys(this.validar(dados)).length > 0) {
                return null;
            }

            return this.normalizar(dados);
        } catch (erro) {
            console.error("Erro ao ler configuração de e-mail do local storage: ", erro);
            return null;
        }
    }
}

if (typeof module !== "undefined") {
    module.exports = { ConfiguracaoEmail };
}
