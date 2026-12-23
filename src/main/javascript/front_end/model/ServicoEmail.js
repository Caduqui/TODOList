class ServicoEmail {
    static URL_ENVIO = "https://api.emailjs.com/api/v1.0/email/send";

    constructor(requisitar) {
        this.requisitar = requisitar;
    }

    async enviarLembrete(tarefa, configuracao) {
        try {
            const resposta = await this.requisitar(ServicoEmail.URL_ENVIO, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({
                    service_id: configuracao.serviceId,
                    template_id: configuracao.templateId,
                    user_id: configuracao.chavePublica,
                    template_params: this.montarParametros(tarefa, configuracao.destinatario)
                })
            });

            return resposta.ok;
        } catch (erro) {
            console.error("Erro ao enviar lembrete por e-mail: ", erro);
            return false;
        }
    }

    montarParametros(tarefa, destinatario) {
        return {
            destinatario,
            tarefa_nome: tarefa.name,
            tarefa_descricao: tarefa.description,
            tarefa_termino: this.formatarTermino(tarefa.date),
            tarefa_prioridade: tarefa.priority,
            tarefa_categoria: tarefa.category,
            tarefa_status: tarefa.status
        };
    }

    formatarTermino(data) {
        const [dia, hora] = data.split("T");
        const diaFormatado = dia.split("-").reverse().join("/");

        return hora ? diaFormatado + " " + hora : diaFormatado;
    }
}

if (typeof module !== "undefined") {
    module.exports = { ServicoEmail };
}
