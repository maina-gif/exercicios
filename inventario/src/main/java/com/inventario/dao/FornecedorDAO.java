package com.inventario.dao;

import com.inventario.connection.ConnectionFactory;
import com.inventario.model.Fornecedor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FornecedorDAO {

    // ── CREATE ────────────────────────────────────────────────────
    public void inserir(Fornecedor f) throws SQLException {
        String sql = "INSERT INTO Fornecedores (nome, contato, telefone) VALUES (?, ?, ?)";

        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, f.getNome());
            ps.setString(2, f.getContato());
            ps.setString(3, f.getTelefone());
            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) f.setId(rs.getInt(1));
        }
    }

    // ── READ (todos) ──────────────────────────────────────────────
    public List<Fornecedor> listarTodos() throws SQLException {
        String sql = "SELECT * FROM Fornecedores ORDER BY nome";
        List<Fornecedor> lista = new ArrayList<>();

        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    // ── READ (por id) ─────────────────────────────────────────────
    public Fornecedor buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM Fornecedores WHERE id = ?";

        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        }
        return null;
    }

    // ── UPDATE ────────────────────────────────────────────────────
    public void atualizar(Fornecedor f) throws SQLException {
        String sql = "UPDATE Fornecedores SET nome=?, contato=?, telefone=? WHERE id=?";

        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, f.getNome());
            ps.setString(2, f.getContato());
            ps.setString(3, f.getTelefone());
            ps.setInt(4, f.getId());
            ps.executeUpdate();
        }
    }

    // ── DELETE ────────────────────────────────────────────────────
    public void deletar(int id) throws SQLException {
        String sql = "DELETE FROM Fornecedores WHERE id = ?";

        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // ── Mapeamento ResultSet → Objeto ─────────────────────────────
    private Fornecedor mapear(ResultSet rs) throws SQLException {
        Fornecedor f = new Fornecedor();
        f.setId(rs.getInt("id"));
        f.setNome(rs.getString("nome"));
        f.setContato(rs.getString("contato"));
        f.setTelefone(rs.getString("telefone"));
        return f;
    }
}
