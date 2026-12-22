package org.example.model;

/**
 * @author Guilherme Lima Conte
 */

public record Categoria(String nome) {
    public boolean temNome(String outroNome) {
        return nome.equalsIgnoreCase(outroNome);
    }
}
