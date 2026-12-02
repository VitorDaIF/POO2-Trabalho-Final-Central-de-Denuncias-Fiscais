/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import database.ConexaoBD;
import exception.CampoVazioExcecao;
import java.sql.*;
import java.time.LocalDate;
import model.Fiscal;
import java.util.ArrayList;
import java.util.List;
import model.Endereco;

/**
 *
 * @author vitor
 */
public class FiscalDAO implements OperacoesDAO   {
    

    
    @Override
    public boolean inserir(Object obj) {
        
        if (obj == null) {
                throw new NullPointerException("O objeto fiscal não pode ser nulo.");
            }
        
        Connection conexao = null;
        
        try {
            conexao = ConexaoBD.conectar();
            conexao.setAutoCommit(false);
            
            
            if (!(obj instanceof Fiscal)) {
                throw new IllegalArgumentException("O objeto fornecido não é um Fiscal válido.");
            }
            
            Fiscal nFi = (Fiscal) obj;
            
            if (nFi.getNome() == null || nFi.getNome().trim().isEmpty()) {
                throw new CampoVazioExcecao("Nome  invalido");
            }
            if (nFi.getCpf() == null || nFi.getCpf().trim().isEmpty()) {
                throw new CampoVazioExcecao("CPF  invalido");
            }
            
            if (nFi.getDataNascimento() == null){
                throw new CampoVazioExcecao("Data de Nascimento  invalido");
            }
            
            if (nFi.getEmail() == null || nFi.getEmail().trim().isEmpty()){
                throw new CampoVazioExcecao("Email  invalido");
            }
            
            if (nFi.getTelefone() == null || nFi.getTelefone().trim().isEmpty()){
                throw new CampoVazioExcecao("Telefone  invalido");
            }
            
            if(nFi.getContratacao() == null) {
                throw new CampoVazioExcecao("Erro ao tentar extrair a Data de Contratação do sistema");
            }
            
            if (nFi.getEndereco() == null) {
                throw new CampoVazioExcecao("Endereço não informado.");
            }
     
            
           
            String sqlEndereco = "INSERT INTO Endereco (Logradouro, Bairro, Cidade, CEP) "
                    + "VALUES (?, ?, ?, ?)";
            
            String sqlPessoa = "INSERT INTO Pessoa (CPF, Nome, Nascimento, Telefone, Email, EnderecoId) "
                 + "VALUES (?, ?, ?, ?, ?, ?)";


            String sqlFiscal = "INSERT INTO Fiscal (AreaDeAtuacao, DataContratacao, FiscalCPF) "
                 + "VALUES (?, ?, ?)";
            
            int idTemp;

            try ( PreparedStatement stmtEndereco = conexao.prepareStatement(
                    sqlEndereco, Statement.RETURN_GENERATED_KEYS)) {

            stmtEndereco.setString(1, nFi.getEndereco().getLogradouro());
            stmtEndereco.setString(2, nFi.getEndereco().getBairro());
            stmtEndereco.setString(3, nFi.getEndereco().getCidade());
            stmtEndereco.setString(4, nFi.getEndereco().getCep());

            stmtEndereco.executeUpdate();
            
            try ( ResultSet rsE = stmtEndereco.getGeneratedKeys()) {
            

                if (rsE.next()) {
                    idTemp = rsE.getInt(1);
                } else {
                    throw new SQLException("Não foi possível obter o ID do endereço.");
                }
            
            }
        }
            
            try ( PreparedStatement stmtPessoa = conexao.prepareStatement(sqlPessoa)) {

                stmtPessoa.setString(1, nFi.getCpf());
                stmtPessoa.setString(2, nFi.getNome());
                stmtPessoa.setString(3, nFi.getDataNascimento().toString());
                stmtPessoa.setString(4, nFi.getTelefone());
                stmtPessoa.setString(5, nFi.getEmail());
                stmtPessoa.setInt(6, idTemp);

                stmtPessoa.executeUpdate();
            }
            
            try (PreparedStatement stmtFiscal = conexao.prepareStatement(sqlFiscal)) {
            
                stmtFiscal.setString(1, nFi.getAreaDeAtuacao());
                stmtFiscal.setString(2, nFi.getContratacao().toString());
                stmtFiscal.setString(3, nFi.getCpf());
            
                stmtFiscal.executeUpdate();
            }
            conexao.commit();
            return true;
            
        } catch (CampoVazioExcecao e) {
            if (conexao != null) {
                try {
                    conexao.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }

            System.err.println("Campo Vazio: " + e.getMessage());
            return false;
        }catch (Exception e) {
            if (conexao != null) {
                try {
                    conexao.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }

            System.err.println("Erro crítico: " + e.getMessage());
            return false;

        } finally {
            if (conexao != null) {
                try {
                    conexao.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }


    @Override
    public boolean excluir(Object obj) {
        Connection conexao = null;
        
        try {
            if (obj == null) {
                throw new NullPointerException("O objeto para exclusão não pode ser nulo.");
            }
            
            if (!(obj instanceof Fiscal)) {
                throw new IllegalArgumentException("O objeto fornecido não é um Fiscal válido.");
            }
            
            Fiscal fRem = (Fiscal) obj;
            
            conexao = ConexaoBD.conectar();
            conexao.setAutoCommit(false);


            int idTemp;

            String sqlBusca = "SELECT EnderecoId FROM Pessoa WHERE CPF = ?";

            try ( PreparedStatement stmtBusca = conexao.prepareStatement(sqlBusca)) {
                stmtBusca.setString(1, fRem.getCpf());

                try ( ResultSet rs = stmtBusca.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Fiscal não encontrado.");
                    }

                    idTemp = rs.getInt("EnderecoId");
                }
            }


            String sqlFiscal = "DELETE FROM Fiscal WHERE FiscalCPF = ?";

            try ( PreparedStatement stmt = conexao.prepareStatement(sqlFiscal)) {
                stmt.setString(1, fRem.getCpf());

                if (stmt.executeUpdate() != 1) {
                    throw new SQLException("Não foi possível excluir o fiscal.");
                }
            }


            String sqlPessoa = "DELETE FROM Pessoa WHERE CPF = ?";

            try ( PreparedStatement stmt = conexao.prepareStatement(sqlPessoa)) {
                stmt.setString(1, fRem.getCpf());

                if (stmt.executeUpdate() != 1) {
                    throw new SQLException("Não foi possível excluir a pessoa.");
                }
            }
            
            
            String sqlEndereco = "DELETE FROM Endereco WHERE Id = ?";

            try ( PreparedStatement stmt = conexao.prepareStatement(sqlEndereco)) {
                stmt.setInt(1, idTemp);

                if (stmt.executeUpdate() != 1) {
                    throw new SQLException("Não foi possível excluir o endereço.");
                }
            }
            
            conexao.commit();
            return true;
        } catch (Exception e) {
            if (conexao != null) {
                try {
                    conexao.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }

            System.err.println("Erro ao excluir fiscal: " + e.getMessage());
            return false;

        } finally {
            if (conexao != null) {
                try {
                    conexao.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }


    @Override
    public boolean editar(Object obj) {

        Connection conexao = null;

        try {
            if (obj == null) {
                throw new NullPointerException("O objeto para edição não pode ser nulo.");
            }

            if (!(obj instanceof Fiscal)) {
                throw new IllegalArgumentException("O objeto fornecido não é um Fiscal válido.");
            }

            Fiscal fiEdit = (Fiscal) obj;

            // Validações
            if (fiEdit.getCpf() == null || fiEdit.getCpf().trim().isEmpty()) {
                throw new CampoVazioExcecao("CPF inválido.");
            }

            if (fiEdit.getNome() == null || fiEdit.getNome().trim().isEmpty()) {
                throw new CampoVazioExcecao("Nome inválido para edição.");
            }

            if (fiEdit.getEmail() == null || fiEdit.getEmail().trim().isEmpty()) {
                throw new CampoVazioExcecao("Email inválido para edição.");
            }

            if (fiEdit.getTelefone() == null || fiEdit.getTelefone().trim().isEmpty()) {
                throw new CampoVazioExcecao("Telefone inválido para edição.");
            }

            if (fiEdit.getDataNascimento() == null) {
                throw new CampoVazioExcecao("Data de nascimento inválida.");
            }

            if (fiEdit.getAreaDeAtuacao() == null || fiEdit.getAreaDeAtuacao().trim().isEmpty()) {
                throw new CampoVazioExcecao("Área de atuação inválida.");
            }

            if (fiEdit.getContratacao() == null) {
                throw new CampoVazioExcecao("Data de contratação inválida.");
            }

            if (fiEdit.getEndereco() == null) {
                throw new CampoVazioExcecao("Endereço não informado.");
            }

            conexao = ConexaoBD.conectar();
            conexao.setAutoCommit(false);


            String sqlPessoa = "UPDATE Pessoa SET Nome = ?, Nascimento = ?, "
                    + "Telefone = ?, Email = ? WHERE CPF = ?";

            try ( PreparedStatement stmt = conexao.prepareStatement(sqlPessoa)) {

                stmt.setString(1, fiEdit.getNome());
                stmt.setString(2, fiEdit.getDataNascimento().toString());
                stmt.setString(3, fiEdit.getTelefone());
                stmt.setString(4, fiEdit.getEmail());
                stmt.setString(5, fiEdit.getCpf());

                if (stmt.executeUpdate() != 1) {
                    throw new SQLException("Pessoa não encontrada para edição.");
                }
            }

            
            String sqlFiscal = "UPDATE Fiscal SET AreaDeAtuacao = ?, "
                    + "DataContratacao = ? WHERE FiscalCPF = ?";

            try ( PreparedStatement stmt = conexao.prepareStatement(sqlFiscal)) {

                stmt.setString(1, fiEdit.getAreaDeAtuacao());
                stmt.setString(2, fiEdit.getContratacao().toString());
                stmt.setString(3, fiEdit.getCpf());

                if (stmt.executeUpdate() != 1) {
                    throw new SQLException("Fiscal não encontrado para edição.");
                }
            }

            
            String sqlEndereco = "UPDATE Endereco SET Logradouro = ?, "
                    + "Bairro = ?, Cidade = ?, CEP = ? "
                    + "WHERE Id = (SELECT EnderecoId FROM Pessoa WHERE CPF = ?)";

            try ( PreparedStatement stmt = conexao.prepareStatement(sqlEndereco)) {

                stmt.setString(1, fiEdit.getEndereco().getLogradouro());
                stmt.setString(2, fiEdit.getEndereco().getBairro());
                stmt.setString(3, fiEdit.getEndereco().getCidade());
                stmt.setString(4, fiEdit.getEndereco().getCep());
                stmt.setString(5, fiEdit.getCpf());

                if (stmt.executeUpdate() != 1) {
                    throw new SQLException("Endereço não encontrado para edição.");
                }
            }

            conexao.commit();
            return true;

        } catch (CampoVazioExcecao e) {

            if (conexao != null) {
                try {
                    conexao.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }

            System.err.println("Campo Vazio: " + e.getMessage());
            return false;

        } catch (Exception e) {

            if (conexao != null) {
                try {
                    conexao.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }

            System.err.println("Erro ao editar fiscal: " + e.getMessage());
            return false;

        } finally {

            if (conexao != null) {
                try {
                    conexao.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    @Override
    public Object pesquisar(Object obj) {
        
        
        try {
            if (obj == null) {
                throw new NullPointerException("A matrícula não pode ser nula.");
            }
            
            int matricula;

            if (obj instanceof Integer) {
                matricula = (Integer) obj;

            } else if (obj instanceof Fiscal) {
                Fiscal buscado = (Fiscal) obj;
                matricula = buscado.getMatricula_id();

            } else {
                throw new IllegalArgumentException(
                        "O critério deve ser uma matrícula ou um objeto Fiscal.");
            }

            String sql = "SELECT f.MatriculaId, f.AreaDeAtuacao, f.DataContratacao, "
                    + "p.CPF, p.Nome, p.Nascimento, p.Telefone, p.Email, "
                    + "e.Logradouro, e.Bairro, e.Cidade, e.CEP "
                    + "FROM Fiscal f "
                    + "INNER JOIN Pessoa p ON f.FiscalCPF = p.CPF "
                    + "INNER JOIN Endereco e ON p.EnderecoId = e.Id "
                    + "WHERE f.MatriculaId = ?";

            try ( Connection conexao = ConexaoBD.conectar();PreparedStatement stmt = conexao.prepareStatement(sql)) {

                stmt.setInt(1, matricula);

                try ( ResultSet rs = stmt.executeQuery()) {

                    if (rs.next()) {

                        // Recuperar Endereço
                        Endereco endereco = new Endereco();
                        endereco.setLogradouro(rs.getString("Logradouro"));
                        endereco.setBairro(rs.getString("Bairro"));
                        endereco.setCidade(rs.getString("Cidade"));
                        endereco.setCep(rs.getString("CEP"));

                        // Recuperar Fiscal e seus dados herdados de Pessoa
                        Fiscal fiscal = new Fiscal();

                        fiscal.setMatricula_id(rs.getInt("MatriculaId"));
                        fiscal.setNome(rs.getString("Nome"));
                        fiscal.setCpf(rs.getString("CPF"));
                        fiscal.setDataNascimento(LocalDate.parse(rs.getString("Nascimento")));
                        fiscal.setTelefone(rs.getString("Telefone"));
                        fiscal.setEmail(rs.getString("Email"));
                        fiscal.setEndereco(endereco);

                        // Dados específicos de Fiscal
                        fiscal.setAreaDeAtuacao(rs.getString("AreaDeAtuacao"));
                        fiscal.setContratacao(
                                LocalDate.parse(rs.getString("DataContratacao")));

                        return fiscal;
                    }

                    throw new SQLException("Fiscal com a matrícula informada não foi encontrado.");
                }
            }

        } catch (Exception e) {
            System.err.println("Erro ao pesquisar fiscal: " + e.getMessage());
            return null;
        } 
    }
    
    private Fiscal montarFiscal(ResultSet rs) throws SQLException {

        Endereco endereco = new Endereco();
        endereco.setLogradouro(rs.getString("Logradouro"));
        endereco.setBairro(rs.getString("Bairro"));
        endereco.setCidade(rs.getString("Cidade"));
        endereco.setCep(rs.getString("CEP"));

        Fiscal fiscal = new Fiscal();

        fiscal.setMatricula_id(rs.getInt("MatriculaId"));
        fiscal.setNome(rs.getString("Nome"));
        fiscal.setCpf(rs.getString("CPF"));
        fiscal.setDataNascimento(LocalDate.parse(rs.getString("Nascimento")));
        fiscal.setTelefone(rs.getString("Telefone"));
        fiscal.setEmail(rs.getString("Email"));
        fiscal.setEndereco(endereco);

        fiscal.setAreaDeAtuacao(rs.getString("AreaDeAtuacao"));
        fiscal.setContratacao(LocalDate.parse(rs.getString("DataContratacao")));

        return fiscal;
    }
    
    public List<Fiscal> pesquisarNome(String nome) {

        List<Fiscal> res = new ArrayList<>();

        try {
            if (nome == null || nome.trim().isEmpty()) {
                throw new CampoVazioExcecao("Nome para pesquisa");
            }

            String sql = "SELECT f.MatriculaId, f.AreaDeAtuacao, f.DataContratacao, "
                    + "p.CPF, p.Nome, p.Nascimento, p.Telefone, p.Email, "
                    + "e.Logradouro, e.Bairro, e.Cidade, e.CEP "
                    + "FROM Fiscal f "
                    + "INNER JOIN Pessoa p ON f.FiscalCPF = p.CPF "
                    + "INNER JOIN Endereco e ON p.EnderecoId = e.Id "
                    + "WHERE p.Nome LIKE ?";

            try ( Connection conexao = ConexaoBD.conectar();  PreparedStatement stmt = conexao.prepareStatement(sql)) {

                stmt.setString(1, "%" + nome.trim() + "%");

                try ( ResultSet rs = stmt.executeQuery()) {

                    while (rs.next()) {
                        res.add(montarFiscal(rs));
                    }
                }
            }

            return res;

        } catch (CampoVazioExcecao e) {
            System.err.println("Campo Vazio: " + e.getMessage());
            return new ArrayList<>();

        } catch (Exception e) {
            System.err.println("Erro na pesquisa por nome: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    public List<Fiscal> listar() {
        List<Fiscal> res = new ArrayList<>();

        String sql = "SELECT f.MatriculaId, f.AreaDeAtuacao, f.DataContratacao, "
                + "p.CPF, p.Nome, p.Nascimento, p.Telefone, p.Email, "
                + "e.Logradouro, e.Bairro, e.Cidade, e.CEP "
                + "FROM Fiscal f "
                + "INNER JOIN Pessoa p ON f.FiscalCPF = p.CPF "
                + "INNER JOIN Endereco e ON p.EnderecoId = e.Id";

        try ( Connection conexao = ConexaoBD.conectar();  PreparedStatement stmt = conexao.prepareStatement(sql);  ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                res.add(montarFiscal(rs));
            }

            return res;

        } catch (Exception e) {
            System.err.println("Erro ao listar os fiscais: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}
