package com.inventario;

import com.inventario.connection.ConnectionFactory;
import com.inventario.menu.MenuConsole;

public class Main {

    public static void main(String[] args) {
        System.out.println("Conectando ao banco de dados...");
        try {
            ConnectionFactory.getConnection();
            System.out.println("Conexão estabelecida com sucesso!");

            new MenuConsole().iniciar();

        } catch (Exception e) {
            System.err.println("Falha ao conectar: " + e.getMessage());
            System.err.println("Verifique usuário/senha em ConnectionFactory.java");
        } finally {
            ConnectionFactory.fecharConexao();
        }
    }
}
