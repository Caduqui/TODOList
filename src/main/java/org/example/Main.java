package org.example;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.Collectors;

/**
 * @author Guilherme Lima Conte
 */

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final ConfigTarefas configTarefas = new ConfigTarefas();
    private static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static final int OPCAO_SAIR = 10;
    private static final String MENU = """
            Escolha uma opção:
            1- Adicionar tarefa
            2- Listar tarefas
            3- Remover tarefa
            4- Filtrar por categoria
            5- Filtrar por prioridade
            6- Filtrar por status
            7- Atualizar status de uma tarefa
            8- Adicionar alarme
            9- Editar tarefa
            10- Sair""";

    private static final String STATUS_DISPONIVEIS = Arrays.stream(Tarefa.TarefaStatus.values())
            .map(Enum::name)
            .collect(Collectors.joining(", "));
    private static final String ROTULO_DATA = "Data de vencimento (dd/mm/aaaa HH:mm)";
    private static final String ROTULO_PRIORIDADE = "Prioridade (1 a 5)";
    private static final String TAREFA_NAO_ENCONTRADA = "Tarefa não encontrada";

    public static void main(String[] args) {
        boolean executando = true;

        while (executando) {
            System.out.println(MENU);
            executando = executarOpcaoEscolhida();
        }

        configTarefas.encerrar();
    }

    private static boolean executarOpcaoEscolhida() {
        try {
            return executarOpcao(Integer.parseInt(scanner.nextLine()));
        } catch (NumberFormatException erro) {
            System.out.println("Erro: Valor inválido: digite um número inteiro.");
        } catch (DateTimeParseException erro) {
            System.out.println("Erro: Data inválida: use o formato dd/MM/aaaa HH:mm.");
        } catch (IllegalArgumentException erro) {
            System.out.println("Erro: " + erro.getMessage());
        } catch (NoSuchElementException entradaEncerrada) {
            return false;
        }
        return true;
    }

    private static boolean executarOpcao(int opcao) {
        switch (opcao) {
            case 1 -> adicionarTarefa();
            case 2 -> listarTarefas();
            case 3 -> removerTarefa();
            case 4 -> filtrarPorCategoria();
            case 5 -> filtrarPorPrioridade();
            case 6 -> filtrarPorStatus();
            case 7 -> atualizarStatus();
            case 8 -> adicionarAlarme();
            case 9 -> editarTarefa();
            case OPCAO_SAIR -> {
                return false;
            }
            default -> System.out.println("Opção inválida");
        }
        return true;
    }

    private static void adicionarTarefa() {
        String name = lerTexto("Nome: ");
        String description = lerTexto("Descrição: ");
        LocalDateTime date = lerData(ROTULO_DATA + ": ");
        byte priority = lerPrioridade(ROTULO_PRIORIDADE + ": ");
        String category = lerTexto("Categoria: ");

        configTarefas.adicionarTarefa(new Tarefa(name, description, date, priority, category));
        System.out.println("Tarefa adicionada!");
    }

    private static void listarTarefas() {
        imprimirTarefas(configTarefas.getTodasTarefas());
    }

    private static void removerTarefa() {
        boolean removeu = configTarefas.removerTarefa(lerInteiro("ID da tarefa a ser removida: "));
        informarResultado(removeu, "Tarefa removida!");
    }

    private static void filtrarPorCategoria() {
        imprimirTarefas(configTarefas.filtrarPorCategoria(lerTexto("Digite a categoria: ")));
    }

    private static void filtrarPorPrioridade() {
        imprimirTarefas(configTarefas.filtrarPorPrioridade(lerPrioridade("Digite a prioridade de 1 a 5: ")));
    }

    private static void filtrarPorStatus() {
        imprimirTarefas(configTarefas.filtrarPorStatus(lerStatus("Digite o status")));
    }

    private static void atualizarStatus() {
        int id = lerInteiro("ID da tarefa: ");
        Tarefa.TarefaStatus status = lerStatus("Novo status");
        informarResultado(configTarefas.atualizarStatus(id, status), "Status atualizado!");
    }

    private static void adicionarAlarme() {
        lerTarefaPorId().ifPresent(tarefa -> {
            Alarme alarme = new Alarme(lerInteiro("Prioridade do alarme (1 a 5): "));
            configTarefas.adicionarAlarme(tarefa, alarme);
            System.out.println("Alarme adicionado");
        });
    }

    private static void editarTarefa() {
        lerTarefaPorId().ifPresent(Main::editarCampos);
    }

    private static void editarCampos(Tarefa tarefa) {
        String name = lerOuManter("Nome", tarefa.getName());
        String description = lerOuManter("Descrição", tarefa.getDescription());
        LocalDateTime date = converterData(lerOuManter(ROTULO_DATA, tarefa.getDate().format(FORMATO_DATA_HORA)));
        byte priority = converterPrioridade(lerOuManter(ROTULO_PRIORIDADE, String.valueOf(tarefa.getPriority())));
        String category = lerOuManter("Categoria", tarefa.getCategory());

        boolean editou = configTarefas.editarTarefa(tarefa.getId(), name, description, date, priority, category);
        informarResultado(editou, "Tarefa editada!");
    }

    private static Optional<Tarefa> lerTarefaPorId() {
        Optional<Tarefa> tarefa = configTarefas.buscarTarefaPorId(lerInteiro("ID da tarefa: "));

        if (tarefa.isEmpty()) {
            System.out.println(TAREFA_NAO_ENCONTRADA);
        }
        return tarefa;
    }

    private static void informarResultado(boolean encontrou, String mensagemDeSucesso) {
        System.out.println(encontrou ? mensagemDeSucesso : TAREFA_NAO_ENCONTRADA);
    }

    private static void imprimirTarefas(List<Tarefa> tarefas) {
        if (tarefas.isEmpty()) {
            System.out.println("Nenhuma tarefa encontrada");
            return;
        }

        System.out.println("Lista de tarefas:");
        tarefas.forEach(System.out::println);
    }

    private static String lerTexto(String rotulo) {
        System.out.print(rotulo);
        return scanner.nextLine();
    }

    private static int lerInteiro(String rotulo) {
        return Integer.parseInt(lerTexto(rotulo));
    }

    private static LocalDateTime lerData(String rotulo) {
        return converterData(lerTexto(rotulo));
    }

    private static byte lerPrioridade(String rotulo) {
        return converterPrioridade(lerTexto(rotulo));
    }

    private static Tarefa.TarefaStatus lerStatus(String rotulo) {
        String status = lerTexto(rotulo + " (" + STATUS_DISPONIVEIS + "): ").toUpperCase();

        try {
            return Tarefa.TarefaStatus.valueOf(status);
        } catch (IllegalArgumentException erro) {
            throw new IllegalArgumentException("Status inválido: use " + STATUS_DISPONIVEIS + ".");
        }
    }

    private static String lerOuManter(String rotulo, String valorAtual) {
        String entrada = lerTexto(rotulo + " [" + valorAtual + "]: ");
        return entrada.isBlank() ? valorAtual : entrada;
    }

    private static LocalDateTime converterData(String texto) {
        return LocalDateTime.parse(texto, FORMATO_DATA_HORA);
    }

    private static byte converterPrioridade(String texto) {
        int prioridade = Integer.parseInt(texto);
        Tarefa.validarPrioridade(prioridade);
        return (byte) prioridade;
    }
}
