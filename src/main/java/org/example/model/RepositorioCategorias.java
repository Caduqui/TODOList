package org.example.model;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Guilherme Lima Conte
 */

public class RepositorioCategorias {
    private final List<Categoria> categorias = new ArrayList<>();

    public void adicionarSeNova(Categoria categoria) {
        boolean jaCadastrada = categorias.stream().anyMatch(cadastrada -> cadastrada.temNome(categoria.nome()));

        if (!jaCadastrada) {
            categorias.add(categoria);
        }
    }

    public List<Categoria> getTodasCategorias() {
        return new ArrayList<>(categorias);
    }
}
