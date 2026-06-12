package com.inventario.dao;

import com.inventario.connection.ConnectionFactory;
import com.inventario.model.Produto;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProdutoDAO {

    // ── CREATE ────────────────────────────────────────────────────
    public void inserir(Produto p) throws SQLException {
        String sql = """
            INSERT INTO Produtos (nome, descricao, preco_compra, preco_venda, fornecedor_id)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, p.getNome());
            ps.setString(2, p.getDescricao());
            ps.setBigDecimal(3, p.getPrecoCompra());
            ps.setBigDecimal(4, p.getPrecoVenda());
            ps.setInt(5, p.getFornecedorId());
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) p.setId(rs.getInt(1));
        }
    }

    // ── READ (todos, com JOIN no fornecedor) ──────────────────────
    public List<Produto> listarTodos() throws SQLException {
        String sql = """
            SELECT p.*, f.nome AS fornecedor_nome
            FROM Produtos p
            LEFT JOIN Fornecedores f ON f.id = p.fornecedor_id
            ORDER BY p.nome
            """;
        List<Produto> lista = new ArrayList<>();

        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    // ── READ (por id) ─────────────────────────────────────────────
    public Produto buscarPorId(int id) throws SQLException {
        String sql = """
            SELECT p.*, f.nome AS fornecedor_nome
            FROM Produtos p
            LEFT JOIN Fornecedores f ON f.id = p.fornecedor_id
            WHERE p.id = ?
            """;

        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        }
        return null;
    }

    // ── UPDATE ────────────────────────────────────────────────────
    public void atualizar(Produto p) throws SQLException {
        String sql = """
            UPDATE Produtos
            SET nome=?, descricao=?, preco_compra=?, preco_venda=?, fornecedor_id=?
            WHERE id=?
            """;

        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getNome());
            ps.setString(2, p.getDescricao());
            ps.setBigDecimal(3, p.getPrecoCompra());
            ps.setBigDecimal(4, p.getPrecoVenda());
            ps.setInt(5, p.getFornecedorId());
            ps.setInt(6, p.getId());
            ps.executeUpdate();
        }
    }

    // ── DELETE ────────────────────────────────────────────────────
    public void deletar(int id) throws SQLException {
        String sql = "DELETE FROM Produtos WHERE id = ?";

        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // ── Mapeamento ResultSet → Objeto ─────────────────────────────
    private Produto mapear(ResultSet rs) throws SQLException {
        Produto p = new Produto();
        p.setId(rs.getInt("id"));
        p.setNome(rs.getString("nome"));
        p.setDescricao(rs.getString("descricao"));
        p.setPrecoCompra(rs.getBigDecimal("preco_compra"));
        p.setPrecoVenda(rs.getBigDecimal("preco_venda"));
        p.setFornecedorId(rs.getInt("fornecedor_id"));
        p.setFornecedorNome(rs.getString("fornecedor_nome"));
        return p;
    }
}
