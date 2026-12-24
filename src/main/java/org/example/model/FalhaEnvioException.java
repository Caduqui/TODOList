package org.example.model;

/**
 * @author Guilherme Lima Conte
 */

public class FalhaEnvioException extends Exception {
    public FalhaEnvioException(String motivo) {
        super(motivo);
    }
}
