package database;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.SQLException;

public class InicializadorBD {

    public static void inicializar() throws SQLException {

        String sqlEndereco = "CREATE TABLE IF NOT EXISTS Endereco ("
                + "Id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "Logradouro TEXT,"
                + "Bairro TEXT,"
                + "Cidade TEXT,"
                + "CEP TEXT "
                + ")";
        String sqlPessoa = "CREATE TABLE IF NOT EXISTS Pessoa ("
                + "CPF TEXT PRIMARY KEY,"
                + "Nome TEXT NOT NULL,"
                + "Nascimento TEXT,"
                + "Telefone TEXT,"
                + "Email TEXT,"
                + "EnderecoId INTEGER,"
                + "CONSTRAINT fkPessoaEndereco "
                + "FOREIGN KEY (EnderecoId) REFERENCES Endereco(Id)"
                + ")";
        String sqlFiscal = "CREATE TABLE IF NOT EXISTS Fiscal ("
                + "MatriculaId INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "AreaDeAtuacao TEXT,"
                + "DataContratacao TEXT,"
                + "FiscalCPF TEXT UNIQUE NOT NULL,"
                + "CONSTRAINT fkFiscalPessoa "
                + "FOREIGN KEY (FiscalCPF) REFERENCES Pessoa(CPF)"
                + ")";
        String sqlCorretor = "CREATE TABLE IF NOT EXISTS Corretor ("
                + "Creci TEXT PRIMARY KEY,"
                + "CorretorCPF TEXT,"
                + "CONSTRAINT fkCorretorPessoa "
                + "FOREIGN KEY (CorretorCPF) REFERENCES Pessoa(CPF)"
                + ")";
        String sqlDenuncia = "CREATE TABLE IF NOT EXISTS Denuncia ("
                + "Id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "NomeDenunciante TEXT,"
                + "EmailDenunciante TEXT,"
                + "TelefoneDenunciante TEXT,"
                + "NomeDenunciado TEXT,"
                + "CreciDenunciado TEXT,"
                + "DenunciaRelato TEXT,"
                + "StatusDenuncia TEXT,"
                + "Resposta TEXT,"
                + "DataDenuncia TEXT,"
                + "DataResposta TEXT,"
                + "IdEnderecoImovel Integer NOT NULL,"
                + "IdFiscalResponsavel Integer,"
                + "CONSTRAINT fkDenunciaEndereco "
                + "FOREIGN KEY (IdEnderecoImovel) REFERENCES Endereco(Id),"
                + "CONSTRAINT fkDenunciaFiscal "
                + "FOREIGN KEY (IdFiscalResponsavel) REFERENCES Fiscal(MatriculaId), "
                + "CONSTRAINT fkDenunciado "
                + "FOREIGN KEY (CreciDenunciado) REFERENCES Corretor(Creci)"
                + ")";

        try (Connection conexao = ConexaoBD.conectar();
             Statement stmt = conexao.createStatement()) {

            stmt.executeUpdate(sqlEndereco);
            stmt.executeUpdate(sqlPessoa);
            stmt.executeUpdate(sqlFiscal);
            stmt.executeUpdate(sqlCorretor);
            stmt.executeUpdate(sqlDenuncia);

        }
    }
}