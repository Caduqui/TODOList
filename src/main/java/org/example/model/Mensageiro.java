package org.example.model;

/**
 * @author Guilherme Lima Conte
 */

public interface Mensageiro {
    void enviar(String texto) throws FalhaEnvioException;
}
