package org.example.model;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * @author Guilherme Lima Conte
 */

public class RegraAviso {
    public Optional<TipoAviso> avisoDevido(Tarefa tarefa, LocalDateTime agora) {
        if (tarefa.getStatus() == Tarefa.TarefaStatus.DONE) {
            return Optional.empty();
        }

        LocalDateTime termino = tarefa.getDate();
        if (!agora.isBefore(termino)) {
            return Optional.of(TipoAviso.ATRASO);
        }

        LocalDateTime inicioDoDiaAnterior = termino.toLocalDate().minusDays(1).atStartOfDay();
        return agora.isBefore(inicioDoDiaAnterior) ? Optional.empty() : Optional.of(TipoAviso.PRAZO);
    }
}
