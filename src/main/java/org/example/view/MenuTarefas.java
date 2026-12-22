package org.example.view;

import org.example.controller.AlarmeController;
import org.example.controller.CategoriaController;
import org.example.controller.TarefaController;
import org.example.model.Categoria;
import org.example.model.Tarefa;

import java.io.PrintStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * @author Guilherme Lima Conte
 */

public class MenuTarefas {
    private static final String ROTULO_DATA = "Data de vencimento (dd/mm/aaaa HH:mm)";
    private static final String ROTULO_PRIORIDADE = "Prioridade (1 a 5)";
    private static final String TAREFA_NAO_ENCONTRADA = "Tarefa não encontrada";

    private final TarefaController tarefaController;
    private final AlarmeController alarmeController;
    private final CategoriaController categoriaController;
    private final EntradaConsole entrada;
    private final PrintStream saida;
    private final FormatadorTarefa formatador = new FormatadorTarefa();
    private final List<OpcaoMenu> opcoes;
    private boolean executando;

    public MenuTarefas(TarefaController tarefaController, AlarmeController alarmeController,
                       CategoriaController categoriaController, EntradaConsole entrada, PrintStream saida) {
        this.tarefaController = tarefaController;
        this.alarmeController = alarmeController;
        this.categoriaController = categoriaController;
        this.entrada = entrada;
        this.saida = saida;
        this.opcoes = List.of(
                new OpcaoMenu(1, "Adicionar tarefa", this::adicionarTarefa),
                new OpcaoMenu(2, "Listar tarefas", this::listarTarefas),
                new OpcaoMenu(3, "Remover tarefa", this::removerTarefa),
                new OpcaoMenu(4, "Filtrar por categoria", this::filtrarPorCategoria),
                new OpcaoMenu(5, "Filtrar por prioridade", this::filtrarPorPrioridade),
                new OpcaoMenu(6, "Filtrar por status", this::filtrarPorStatus),
                new OpcaoMenu(7, "Atualizar status de uma tarefa", this::atualizarStatus),
                new OpcaoMenu(8, "Adicionar alarme", this::adicionarAlarme),
                new OpcaoMenu(9, "Editar tarefa", this::editarTarefa),
                new OpcaoMenu(10, "Sair", this::sair)
        );
    }

    public void executar() {
        executando = true;

        while (executando) {
            mostrarOpcoes();
            executarOpcaoEscolhida();
        }
    }

    private void mostrarOpcoes() {
        saida.println("Escolha uma opção:");
        opcoes.forEach(opcao -> saida.println(opcao.numero() + "- " + opcao.rotulo()));
    }

    private void executarOpcaoEscolhida() {
        try {
            executarOpcao(Integer.parseInt(entrada.lerLinha()));
        } catch (NumberFormatException erro) {
            saida.println("Erro: Valor inválido: digite um número inteiro.");
        } catch (DateTimeParseException erro) {
            saida.println("Erro: Data inválida: use o formato dd/MM/aaaa HH:mm.");
        } catch (IllegalArgumentException erro) {
            saida.println("Erro: " + erro.getMessage());
        } catch (NoSuchElementException entradaEncerrada) {
            sair();
        }
    }

    private void executarOpcao(int numero) {
        opcoes.stream()
                .filter(opcao -> opcao.numero() == numero)
                .findFirst()
                .ifPresentOrElse(opcao -> opcao.acao().run(), () -> saida.println("Opção inválida"));
    }

    private void sair() {
        executando = false;
    }

    private void adicionarTarefa() {
        String name = entrada.lerTexto("Nome: ");
        String description = entrada.lerTexto("Descrição: ");
        LocalDateTime date = entrada.lerData(ROTULO_DATA + ": ");
        byte priority = entrada.lerPrioridade(ROTULO_PRIORIDADE + ": ");
        Categoria category = categoriaController.cadastrar(entrada.lerTexto("Categoria: "));

        tarefaController.adicionar(name, description, date, priority, category);
        saida.println("Tarefa adicionada!");
    }

    private void listarTarefas() {
        imprimirTarefas(tarefaController.listar());
    }

    private void removerTarefa() {
        boolean removeu = tarefaController.remover(entrada.lerInteiro("ID da tarefa a ser removida: "));
        informarResultado(removeu, "Tarefa removida!");
    }

    private void filtrarPorCategoria() {
        imprimirTarefas(tarefaController.filtrarPorCategoria(entrada.lerTexto("Digite a categoria: ")));
    }

    private void filtrarPorPrioridade() {
        imprimirTarefas(tarefaController.filtrarPorPrioridade(entrada.lerPrioridade("Digite a prioridade de 1 a 5: ")));
    }

    private void filtrarPorStatus() {
        imprimirTarefas(tarefaController.filtrarPorStatus(entrada.lerStatus("Digite o status")));
    }

    private void atualizarStatus() {
        int id = entrada.lerInteiro("ID da tarefa: ");
        Tarefa.TarefaStatus status = entrada.lerStatus("Novo status");
        informarResultado(tarefaController.atualizarStatus(id, status), "Status atualizado!");
    }

    private void adicionarAlarme() {
        lerTarefaPorId().ifPresent(tarefa -> {
            int prioridade = entrada.lerInteiro("Prioridade do alarme (1 a 5): ");
            informarResultado(alarmeController.adicionar(tarefa.getId(), prioridade), "Alarme adicionado");
        });
    }

    private void editarTarefa() {
        lerTarefaPorId().ifPresent(this::editarCampos);
    }

    private void editarCampos(Tarefa tarefa) {
        String name = entrada.lerTextoOuManter("Nome", tarefa.getName());
        String description = entrada.lerTextoOuManter("Descrição", tarefa.getDescription());
        LocalDateTime date = entrada.lerDataOuManter(ROTULO_DATA, tarefa.getDate());
        byte priority = entrada.lerPrioridadeOuManter(ROTULO_PRIORIDADE, tarefa.getPriority());
        Categoria category = categoriaController.cadastrar(
                entrada.lerTextoOuManter("Categoria", tarefa.getCategory().nome())
        );

        boolean editou = tarefaController.editar(tarefa.getId(), name, description, date, priority, category);
        informarResultado(editou, "Tarefa editada!");
    }

    private Optional<Tarefa> lerTarefaPorId() {
        Optional<Tarefa> tarefa = tarefaController.buscarPorId(entrada.lerInteiro("ID da tarefa: "));

        if (tarefa.isEmpty()) {
            saida.println(TAREFA_NAO_ENCONTRADA);
        }
        return tarefa;
    }

    private void informarResultado(boolean encontrou, String mensagemDeSucesso) {
        saida.println(encontrou ? mensagemDeSucesso : TAREFA_NAO_ENCONTRADA);
    }

    private void imprimirTarefas(List<Tarefa> tarefas) {
        if (tarefas.isEmpty()) {
            saida.println("Nenhuma tarefa encontrada");
            return;
        }

        saida.println("Lista de tarefas:");
        tarefas.forEach(tarefa -> saida.println(formatador.formatar(tarefa)));
    }
}
