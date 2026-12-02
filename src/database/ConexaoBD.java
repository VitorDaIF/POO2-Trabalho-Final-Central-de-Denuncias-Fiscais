package database;


import java.sql.*;

public class ConexaoBD {

    private static final String URL = "jdbc:sqlite:banco/banco.db";

    public static Connection conectar() throws SQLException {

        Connection conexao = DriverManager.getConnection(URL);
        
        try ( Statement stmt = conexao.createStatement()) {

            stmt.execute("PRAGMA foreign_keys = ON");

            return conexao;

        } catch (SQLException e) {

            conexao.close();
            throw e;
        }
    }

}