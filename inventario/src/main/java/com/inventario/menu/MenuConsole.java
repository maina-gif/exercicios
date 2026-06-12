package com.inventario.menu;

import com.inventario.dao.*;
import com.inventario.model.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class MenuConsole {

    private final Scanner              sc                  = new Scanner(System.in);
    private final FornecedorDAO        fornecedorDAO       = new FornecedorDAO();
    private final ProdutoDAO           produtoDAO          = new ProdutoDAO();
    private final TransacaoEstoqueDAO  transacaoDAO        = new TransacaoEstoqueDAO();

    public void iniciar() {
        int opcao;
        do {
            exibirMenuPrincipal();
            opcao = lerInt("Opção");
            try {
                switch (opcao) {
                    case 1 -> menuFornecedores();
                    case 2 -> menuProdutos();
                    case 3 -> menuTransacoes();
                    case 4 -> transacaoDAO.exibirEstoqueAtual();
                    case 0 -> System.out.println("\nEncerrando... Até logo!");
                    default -> System.out.println("Opção inválida.");
                }
            } catch (SQLException e) {
                System.err.println("Erro no banco de dados: " + e.getMessage());
            }
        } while (opcao != 0);
    }

    // ══════════════════════════════════════════════════════════════
    //  MENU PRINCIPAL
    // ══════════════════════════════════════════════════════════════
    private void exibirMenuPrincipal() {
        System.out.println("\n╔══════════════════════════════╗");
        System.out.println("║    SISTEMA DE INVENTÁRIO     ║");
        System.out.println("╠══════════════════════════════╣");
        System.out.println("║  1. Fornecedores             ║");
        System.out.println("║  2. Produtos                 ║");
        System.out.println("║  3. Movimentações de Estoque ║");
        System.out.println("║  4. Ver Estoque Atual        ║");
        System.out.println("║  0. Sair                     ║");
        System.out.println("╚══════════════════════════════╝");
    }

    // ══════════════════════════════════════════════════════════════
    //  SUBMENU FORNECEDORES
    // ══════════════════════════════════════════════════════════════
    private void menuFornecedores() throws SQLException {
        System.out.println("\n--- FORNECEDORES ---");
        System.out.println("1. Listar todos");
        System.out.println("2. Cadastrar novo");
        System.out.println("3. Atualizar");
        System.out.println("4. Excluir");
        System.out.println("0. Voltar");

        switch (lerInt("Opção")) {
            case 1 -> listarFornecedores();
            case 2 -> cadastrarFornecedor();
            case 3 -> atualizarFornecedor();
            case 4 -> excluirFornecedor();
        }
    }

    private void listarFornecedores() throws SQLException {
        List<Fornecedor> lista = fornecedorDAO.listarTodos();
        if (lista.isEmpty()) { System.out.println("Nenhum fornecedor cadastrado."); return; }
        System.out.println();
        lista.forEach(System.out::println);
    }

    private void cadastrarFornecedor() throws SQLException {
        System.out.println("\n-- Novo Fornecedor --");
        Fornecedor f = new Fornecedor(
                lerTexto("Nome"),
                lerTexto("Contato"),
                lerTexto("Telefone")
        );
        fornecedorDAO.inserir(f);
        System.out.println("Fornecedor cadastrado com ID " + f.getId());
    }

    private void atualizarFornecedor() throws SQLException {
        int id = lerInt("ID do fornecedor");
        Fornecedor f = fornecedorDAO.buscarPorId(id);
        if (f == null) { System.out.println("Fornecedor não encontrado."); return; }
        System.out.println("Dados atuais: " + f);
        f.setNome(lerTexto("Novo nome"));
        f.setContato(lerTexto("Novo contato"));
        f.setTelefone(lerTexto("Novo telefone"));
        fornecedorDAO.atualizar(f);
        System.out.println("Atualizado com sucesso.");
    }

    private void excluirFornecedor() throws SQLException {
        int id = lerInt("ID do fornecedor a excluir");
        fornecedorDAO.deletar(id);
        System.out.println("Fornecedor excluído.");
    }

    // ══════════════════════════════════════════════════════════════
    //  SUBMENU PRODUTOS
    // ══════════════════════════════════════════════════════════════
    private void menuProdutos() throws SQLException {
        System.out.println("\n--- PRODUTOS ---");
        System.out.println("1. Listar todos");
        System.out.println("2. Cadastrar novo");
        System.out.println("3. Atualizar");
        System.out.println("4. Excluir");
        System.out.println("0. Voltar");

        switch (lerInt("Opção")) {
            case 1 -> produtoDAO.listarTodos().forEach(System.out::println);
            case 2 -> cadastrarProduto();
            case 3 -> atualizarProduto();
            case 4 -> excluirProduto();
        }
    }

    private void cadastrarProduto() throws SQLException {
        System.out.println("\n-- Novo Produto --");
        listarFornecedores();
        Produto p = new Produto(
                lerTexto("Nome"),
                lerTexto("Descrição"),
                lerDecimal("Preço de compra"),
                lerDecimal("Preço de venda"),
                lerInt("ID do fornecedor")
        );
        produtoDAO.inserir(p);
        System.out.println("Produto cadastrado com ID " + p.getId());
    }

    private void atualizarProduto() throws SQLException {
        int id = lerInt("ID do produto");
        Produto p = produtoDAO.buscarPorId(id);
        if (p == null) { System.out.println("Produto não encontrado."); return; }
        System.out.println("Dados atuais: " + p);
        p.setNome(lerTexto("Novo nome"));
        p.setDescricao(lerTexto("Nova descrição"));
        p.setPrecoCompra(lerDecimal("Novo preço de compra"));
        p.setPrecoVenda(lerDecimal("Novo preço de venda"));
        produtoDAO.atualizar(p);
        System.out.println("Produto atualizado.");
    }

    private void excluirProduto() throws SQLException {
        int id = lerInt("ID do produto a excluir");
        produtoDAO.deletar(id);
        System.out.println("Produto excluído.");
    }

    // ══════════════════════════════════════════════════════════════
    //  SUBMENU TRANSAÇÕES
    // ══════════════════════════════════════════════════════════════
    private void menuTransacoes() throws SQLException {
        System.out.println("\n--- MOVIMENTAÇÕES ---");
        System.out.println("1. Ver histórico completo");
        System.out.println("2. Ver histórico de um produto");
        System.out.println("3. Registrar entrada");
        System.out.println("4. Registrar saída");
        System.out.println("0. Voltar");

        switch (lerInt("Opção")) {
            case 1 -> transacaoDAO.listarTodas().forEach(System.out::println);
            case 2 -> historicoPorProduto();
            case 3 -> registrarMovimentacao(TransacaoEstoque.Tipo.entrada);
            case 4 -> registrarMovimentacao(TransacaoEstoque.Tipo.saida);
        }
    }

    private void historicoPorProduto() throws SQLException {
        int id = lerInt("ID do produto");
        List<TransacaoEstoque> lista = transacaoDAO.listarPorProduto(id);
        if (lista.isEmpty()) System.out.println("Nenhuma movimentação encontrada.");
        else lista.forEach(System.out::println);
    }

    private void registrarMovimentacao(TransacaoEstoque.Tipo tipo) throws SQLException {
        System.out.println("\n-- Registrar " + tipo.name() + " --");
        produtoDAO.listarTodos().forEach(System.out::println);

        TransacaoEstoque t = new TransacaoEstoque(
                lerInt("ID do produto"),
                tipo,
                lerInt("Quantidade"),
                LocalDate.now()
        );
        transacaoDAO.inserir(t);
        System.out.println(tipo.name() + " registrada com ID " + t.getId());
    }

    // ══════════════════════════════════════════════════════════════
    //  HELPERS DE LEITURA
    // ══════════════════════════════════════════════════════════════
    private String lerTexto(String label) {
        System.out.print(label + ": ");
        return sc.nextLine().trim();
    }

    private int lerInt(String label) {
        System.out.print(label + ": ");
        int v = sc.nextInt();
        sc.nextLine(); // consumir quebra de linha
        return v;
    }

    private BigDecimal lerDecimal(String label) {
        System.out.print(label + ": ");
        BigDecimal v = sc.nextBigDecimal();
        sc.nextLine();
        return v;
    }
}
