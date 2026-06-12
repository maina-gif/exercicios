package com.inventario.dao;

import com.inventario.connection.ConnectionFactory;
import com.inventario.model.TransacaoEstoque;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransacaoEstoqueDAO {

    // ── CREATE ────────────────────────────────────────────────────
    public void inserir(TransacaoEstoque t) throws SQLException {
        String sql = """
            INSERT INTO TransacoesEstoque (produto_id, tipo_transacao, quantidade, data_transacao)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, t.getProdutoId());
            ps.setString(2, t.getTipoTransacao().name());
            ps.setInt(3, t.getQuantidade());
            ps.setDate(4, Date.valueOf(t.getDataTransacao()));
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) t.setId(rs.getInt(1));
        }
    }

    // ── READ (histórico de um produto) ────────────────────────────
    public List<TransacaoEstoque> listarPorProduto(int produtoId) throws SQLException {
        String sql = """
            SELECT t.*, p.nome AS produto_nome
            FROM TransacoesEstoque t
            JOIN Produtos p ON p.id = t.produto_id
            WHERE t.produto_id = ?
            ORDER BY t.data_transacao DESC
            """;
        List<TransacaoEstoque> lista = new ArrayList<>();

        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, produtoId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    // ── READ (todas as transações) ────────────────────────────────
    public List<TransacaoEstoque> listarTodas() throws SQLException {
        String sql = """
            SELECT t.*, p.nome AS produto_nome
            FROM TransacoesEstoque t
            JOIN Produtos p ON p.id = t.produto_id
            ORDER BY t.data_transacao DESC, t.id DESC
            """;
        List<TransacaoEstoque> lista = new ArrayList<>();

        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    // ── ESTOQUE ATUAL (consulta principal do exercício) ───────────
    // Retorna uma lista de linhas com: id, produto, fornecedor,
    // preco_venda, total_entradas, total_saidas, estoque_atual
    public void exibirEstoqueAtual() throws SQLException {
        String sql = """
            SELECT
                p.id,
                p.nome                                              AS produto,
                f.nome                                              AS fornecedor,
                p.preco_venda,
                SUM(CASE WHEN t.tipo_transacao = 'entrada'
                         THEN t.quantidade ELSE 0 END)             AS total_entradas,
                SUM(CASE WHEN t.tipo_transacao = 'saida'
                         THEN t.quantidade ELSE 0 END)             AS total_saidas,
                SUM(CASE WHEN t.tipo_transacao = 'entrada'
                         THEN  t.quantidade
                         ELSE -t.quantidade END)                   AS estoque_atual
            FROM Produtos p
            LEFT JOIN Fornecedores f       ON f.id = p.fornecedor_id
            LEFT JOIN TransacoesEstoque t  ON t.produto_id = p.id
            GROUP BY p.id, p.nome, f.nome, p.preco_venda
            ORDER BY p.id
            """;

        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n" + "=".repeat(80));
            System.out.printf("%-4s %-22s %-20s %10s %8s %8s %8s%n",
                    "ID", "Produto", "Fornecedor", "Preço", "Entradas", "Saídas", "Estoque");
            System.out.println("=".repeat(80));

            while (rs.next()) {
                System.out.printf("%-4d %-22s %-20s R$%8.2f %8d %8d %8d%n",
                        rs.getInt("id"),
                        rs.getString("produto"),
                        rs.getString("fornecedor"),
                        rs.getBigDecimal("preco_venda"),
                        rs.getInt("total_entradas"),
                        rs.getInt("total_saidas"),
                        rs.getInt("estoque_atual"));
            }
            System.out.println("=".repeat(80));
        }
    }

    // ── Mapeamento ResultSet → Objeto ─────────────────────────────
    private TransacaoEstoque mapear(ResultSet rs) throws SQLException {
        TransacaoEstoque t = new TransacaoEstoque();
        t.setId(rs.getInt("id"));
        t.setProdutoId(rs.getInt("produto_id"));
        t.setProdutoNome(rs.getString("produto_nome"));
        t.setTipoTransacao(TransacaoEstoque.Tipo.valueOf(rs.getString("tipo_transacao")));
        t.setQuantidade(rs.getInt("quantidade"));
        t.setDataTransacao(rs.getDate("data_transacao").toLocalDate());
        return t;
    }
}
