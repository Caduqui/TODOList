package org.example.model;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;

/**
 * @author Guilherme Lima Conte
 */

public class ServicoAvisos implements ObservadorTarefas {
    private static final Duration INTERVALO_VERIFICACAO = Duration.ofSeconds(60);
    private static final Duration ESPERA_APOS_FALHA = Duration.ofMinutes(15);

    private record Aviso(int idTarefa, LocalDateTime termino, TipoAviso tipo) {
    }

    private final RepositorioTarefas repositorioTarefas;
    private final Mensageiro mensageiro;
    private final Executor fila;
    private final Agendador agendador;
    private final NotificadorFalha notificadorFalha;
    private final Clock relogio;
    private final RegraAviso regra = new RegraAviso();
    private final MensagemTarefa mensagem = new MensagemTarefa();
    private final Map<Aviso, LocalDateTime> bloqueadosAte = new ConcurrentHashMap<>();

    public ServicoAvisos(RepositorioTarefas repositorioTarefas, Mensageiro mensageiro, Executor fila,
                         Agendador agendador, NotificadorFalha notificadorFalha, Clock relogio) {
        this.repositorioTarefas = repositorioTarefas;
        this.mensageiro = mensageiro;
        this.fila = fila;
        this.agendador = agendador;
        this.notificadorFalha = notificadorFalha;
        this.relogio = relogio;
    }

    public void iniciar() {
        try {
            verificar();
        } finally {
            agendador.agendar(this::iniciar, INTERVALO_VERIFICACAO);
        }
    }

    @Override
    public void tarefaAdicionada(Tarefa tarefa) {
        enfileirar(TipoAviso.CRIADA, tarefa);
    }

    @Override
    public void statusAlterado(Tarefa tarefa, Tarefa.TarefaStatus statusAnterior) {
        if (tarefa.getStatus() == Tarefa.TarefaStatus.DONE) {
            enfileirar(TipoAviso.CONCLUIDA, tarefa);
        }
    }

    void verificar() {
        for (Tarefa tarefa : repositorioTarefas.getTodasTarefas()) {
            avisoDevido(tarefa).filter(this::estaLiberado).ifPresent(this::enfileirar);
        }
    }

    private void enfileirar(TipoAviso tipo, Tarefa tarefa) {
        String texto = mensagem.montar(tipo, tarefa);
        fila.execute(() -> enviar(texto));
    }

    private void enfileirar(Aviso aviso) {
        bloqueadosAte.put(aviso, LocalDateTime.MAX);
        fila.execute(() -> enviarSeAindaDevido(aviso));
    }

    private void enviarSeAindaDevido(Aviso aviso) {
        Optional<Tarefa> tarefaAindaDevida = repositorioTarefas.buscarTarefaPorId(aviso.idTarefa())
                .filter(tarefa -> avisoDevido(tarefa).equals(Optional.of(aviso)));

        if (tarefaAindaDevida.isEmpty()) {
            bloqueadosAte.remove(aviso);
        } else if (!enviar(mensagem.montar(aviso.tipo(), tarefaAindaDevida.get()))) {
            bloqueadosAte.put(aviso, LocalDateTime.now(relogio).plus(ESPERA_APOS_FALHA));
        }
    }

    private boolean enviar(String texto) {
        try {
            mensageiro.enviar(texto);
            return true;
        } catch (FalhaEnvioException falha) {
            notificadorFalha.notificar(falha.getMessage());
            return false;
        }
    }

    private Optional<Aviso> avisoDevido(Tarefa tarefa) {
        return regra.avisoDevido(tarefa, LocalDateTime.now(relogio))
                .map(tipo -> new Aviso(tarefa.getId(), tarefa.getDate(), tipo));
    }

    private boolean estaLiberado(Aviso aviso) {
        LocalDateTime bloqueadoAte = bloqueadosAte.getOrDefault(aviso, LocalDateTime.MIN);
        return !LocalDateTime.now(relogio).isBefore(bloqueadoAte);
    }
}
