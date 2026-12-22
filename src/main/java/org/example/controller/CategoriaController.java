package org.example.controller;

import org.example.model.Categoria;
import org.example.model.RepositorioCategorias;

import java.util.List;

/**
 * @author Guilherme Lima Conte
 */

public class CategoriaController {
    private final RepositorioCategorias repositorioCategorias;

    public CategoriaController(RepositorioCategorias repositorioCategorias) {
        this.repositorioCategorias = repositorioCategorias;
    }

    public Categoria cadastrar(String nome) {
        Categoria categoria = new Categoria(nome);
        repositorioCategorias.adicionarSeNova(categoria);
        return categoria;
    }

    public List<Categoria> listar() {
        return repositorioCategorias.getTodasCategorias();
    }
}
