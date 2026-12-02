/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import database.ConexaoBD;
import exception.CampoVazioExcecao;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.Denuncia;
import model.enums.StatusDenuncia;
import java.sql.*;
import model.Corretor;
import model.Endereco;
import model.Pessoa;

/**
 *
 * @author vitor
 */
public class DenunciaDAO implements OperacoesDAO{
    
    
    @Override
    public boolean inserir(Object obj) {

        Connection conexao = null;

        try {
            if (obj == null) {
                throw new NullPointerException("O objeto denúncia não pode ser nulo.");
            }

            if (!(obj instanceof Denuncia)) {
                throw new IllegalArgumentException("O objeto fornecido não é uma Denúncia válida.");
            }

            Denuncia nDe = (Denuncia) obj;

            // Validações
            if (nDe.getRelatoOcorrido() == null || nDe.getRelatoOcorrido().trim().isEmpty()) {
                throw new CampoVazioExcecao("Relato do ocorrido inválido.");
            }

            if (nDe.getStatusDenuncia() == null) {
                throw new CampoVazioExcecao("Status da denúncia inválido.");
            }

            if (nDe.getDataDenuncia() == null) {
                throw new CampoVazioExcecao("Data da denúncia inválida.");
            }

            if (nDe.getCorretorDenunciado() == null && nDe.getCorretoraDenunciada() == null) {
                throw new CampoVazioExcecao("É necessário informar o denunciado.");
            }

            if (nDe.getDenunciante() == null) {
                throw new CampoVazioExcecao("Denunciante inválido.");
            }

            if (nDe.getEndereco() == null) {
                throw new CampoVazioExcecao("Endereço do imóvel não informado.");
            }

            String nomeDenunciado = null;

            if (nDe.getCorretorDenunciado() != null) {
                nomeDenunciado = nDe.getCorretorDenunciado().getNome();
            } 

            conexao = ConexaoBD.conectar();
            conexao.setAutoCommit(false);

            // 1. Inserir endereço do imóvel
            String sqlEndereco = "INSERT INTO Endereco (Logradouro, Bairro, Cidade, CEP) "
                    + "VALUES (?, ?, ?, ?)";

            int idEndereco;

            try ( PreparedStatement stmtEndereco = conexao.prepareStatement(
                    sqlEndereco, Statement.RETURN_GENERATED_KEYS)) {

                stmtEndereco.setString(1, nDe.getEndereco().getLogradouro());
                stmtEndereco.setString(2, nDe.getEndereco().getBairro());
                stmtEndereco.setString(3, nDe.getEndereco().getCidade());
                stmtEndereco.setString(4, nDe.getEndereco().getCep());

                stmtEndereco.executeUpdate();

                try ( ResultSet rs = stmtEndereco.getGeneratedKeys()) {
                    if (rs.next()) {
                        idEndereco = rs.getInt(1);
                    } else {
                        throw new SQLException("Não foi possível obter o ID do endereço.");
                    }
                }
            }

            // 2. Inserir denúncia
            String sqlDenuncia = "INSERT INTO Denuncia "
                    + "(NomeDenunciante, EmailDenunciante, TelefoneDenunciante, "
                    + "NomeDenunciado, CreciDenunciado, DenunciaRelato, "
                    + "StatusDenuncia, DataDenuncia, IdEnderecoImovel, IdFiscalResponsavel) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            try ( PreparedStatement stmtDenuncia = conexao.prepareStatement(sqlDenuncia)) {

                stmtDenuncia.setString(1, nDe.getDenunciante().getNome());
                stmtDenuncia.setString(2, nDe.getDenunciante().getEmail());
                stmtDenuncia.setString(3, nDe.getDenunciante().getTelefone());

                stmtDenuncia.setString(4, nomeDenunciado);

                stmtDenuncia.setString(5,
                        nDe.getCorretorDenunciado().getCreci() == null ? "" : nDe.getCorretorDenunciado().getCreci());

                stmtDenuncia.setString(6, nDe.getRelatoOcorrido());
                stmtDenuncia.setString(7, nDe.getStatusDenuncia().toString());
                stmtDenuncia.setString(8, nDe.getDataDenuncia().toString());

                stmtDenuncia.setInt(9, idEndereco);

                
                if (nDe.getFiscalResponsavel() == null) {
                    stmtDenuncia.setNull(10, Types.INTEGER);
                } else {
                    stmtDenuncia.setInt(10, nDe.getFiscalResponsavel());
                }

                if (stmtDenuncia.executeUpdate() != 1) {
                    throw new SQLException("Não foi possível inserir a denúncia.");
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

            System.err.println("Erro ao inserir denúncia: " + e.getMessage());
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

            if (!(obj instanceof Denuncia)) {
                throw new IllegalArgumentException("O objeto fornecido não é uma Denúncia válida.");
            }

            Denuncia deRem = (Denuncia) obj;

            conexao = ConexaoBD.conectar();
            conexao.setAutoCommit(false);

            // 1. Recuperar o endereço vinculado à denúncia
            int idEndereco;

            String sqlBusca = "SELECT IdEnderecoImovel FROM Denuncia WHERE Id = ?";

            try ( PreparedStatement stmtBusca = conexao.prepareStatement(sqlBusca)) {

                stmtBusca.setInt(1, deRem.getIdDenuncia());

                try ( ResultSet rs = stmtBusca.executeQuery()) {

                    if (!rs.next()) {
                        throw new SQLException("Denúncia não encontrada para exclusão.");
                    }

                    idEndereco = rs.getInt("IdEnderecoImovel");
                }
            }

            // 2. Excluir a denúncia
            String sqlDenuncia = "DELETE FROM Denuncia WHERE Id = ?";

            try ( PreparedStatement stmt = conexao.prepareStatement(sqlDenuncia)) {

                stmt.setInt(1, deRem.getIdDenuncia());

                if (stmt.executeUpdate() != 1) {
                    throw new SQLException("Não foi possível excluir a denúncia.");
                }
            }

            // 3. Excluir o endereço somente se não estiver sendo utilizado
            String sqlEndereco = "DELETE FROM Endereco WHERE Id = ? "
                    + "AND NOT EXISTS (SELECT 1 FROM Denuncia WHERE IdEnderecoImovel = ?) "
                    + "AND NOT EXISTS (SELECT 1 FROM Pessoa WHERE EnderecoId = ?)";

            try ( PreparedStatement stmt = conexao.prepareStatement(sqlEndereco)) {

                stmt.setInt(1, idEndereco);
                stmt.setInt(2, idEndereco);
                stmt.setInt(3, idEndereco);

                stmt.executeUpdate();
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

            System.err.println("Erro ao excluir denúncia: " + e.getMessage());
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
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public Object pesquisar(Object obj) {

        try {
            if (obj == null) {
                throw new NullPointerException("O critério de pesquisa não pode ser nulo.");
            }

            if (!(obj instanceof Denuncia)) {
                throw new IllegalArgumentException("O objeto fornecido não é uma Denúncia válida.");
            }

            Denuncia buscada = (Denuncia) obj;
            int id = buscada.getIdDenuncia();

            String sql = "SELECT d.Id, d.NomeDenunciante, d.EmailDenunciante, "
                    + "d.TelefoneDenunciante, d.NomeDenunciado, d.CreciDenunciado, "
                    + "d.DenunciaRelato, d.StatusDenuncia, d.Resposta, "
                    + "d.DataDenuncia, d.IdFiscalResponsavel, "
                    + "e.Logradouro, e.Bairro, e.Cidade, e.CEP "
                    + "FROM Denuncia d "
                    + "INNER JOIN Endereco e ON d.IdEnderecoImovel = e.Id "
                    + "WHERE d.Id = ?";

            try ( Connection conexao = ConexaoBD.conectar();  PreparedStatement stmt = conexao.prepareStatement(sql)) {

                stmt.setInt(1, id);

                try ( ResultSet rs = stmt.executeQuery()) {

                    if (rs.next()) {

                        // Recuperar endereço
                        Endereco endereco = new Endereco();
                        endereco.setLogradouro(rs.getString("Logradouro"));
                        endereco.setBairro(rs.getString("Bairro"));
                        endereco.setCidade(rs.getString("Cidade"));
                        endereco.setCep(rs.getString("CEP"));

                        // Recuperar denunciante
                        Pessoa denunciante = new Pessoa();
                        denunciante.setNome(rs.getString("NomeDenunciante"));
                        denunciante.setEmail(rs.getString("EmailDenunciante"));
                        denunciante.setTelefone(rs.getString("TelefoneDenunciante"));

                        // Recuperar denúncia
                        Denuncia denuncia = new Denuncia();
                        
                        Corretor corretor = new Corretor();

                        corretor.setNome(rs.getString("NomeDenunciado"));
                        corretor.setCreci(rs.getString("CreciDenunciado"));

                        denuncia.setCorretorDenunciado(corretor);
                        
                        denuncia.setId_denuncia(rs.getInt("Id"));
                        denuncia.setDenunciante(denunciante);
                        denuncia.setRelatoOcorrido(rs.getString("DenunciaRelato"));
                        denuncia.setRespostaAoDenunciante(rs.getString("Resposta"));
                        denuncia.setDataDenuncia(LocalDate.parse(rs.getString("DataDenuncia")));
                        denuncia.setEnderecoDenuncia(endereco);

                        denuncia.setFiscalResponsavel(
                                (Integer) rs.getObject("IdFiscalResponsavel"));

                        denuncia.setStatusDenuncia(StatusDenuncia.valueOf(rs.getString("StatusDenuncia")));

                        return denuncia;
                    }

                    throw new SQLException("Denúncia não encontrada.");
                }
            }

        } catch (Exception e) {
            System.err.println("Erro ao pesquisar denúncia: " + e.getMessage());
            return null;
        }
    }
    
    public List<Denuncia> pesquisarPorNomeDenunciado(String nomeBuscado) {

        List<Denuncia> res = new ArrayList<>();

        try {
            if (nomeBuscado == null || nomeBuscado.trim().isEmpty()) {
                throw new CampoVazioExcecao("Nome do denunciado para pesquisa.");
            }

            String sql = "SELECT d.Id, d.NomeDenunciante, d.EmailDenunciante, "
                    + "d.TelefoneDenunciante, d.NomeDenunciado, d.CreciDenunciado, "
                    + "d.DenunciaRelato, d.StatusDenuncia, d.Resposta, "
                    + "d.DataDenuncia, d.IdFiscalResponsavel, "
                    + "e.Logradouro, e.Bairro, e.Cidade, e.CEP "
                    + "FROM Denuncia d "
                    + "INNER JOIN Endereco e ON d.IdEnderecoImovel = e.Id "
                    + "WHERE d.NomeDenunciado LIKE ?";

            try ( Connection conexao = ConexaoBD.conectar();  PreparedStatement stmt = conexao.prepareStatement(sql)) {

                stmt.setString(1, "%" + nomeBuscado.trim() + "%");

                try ( ResultSet rs = stmt.executeQuery()) {

                    while (rs.next()) {

                        Endereco endereco = new Endereco();
                        endereco.setLogradouro(rs.getString("Logradouro"));
                        endereco.setBairro(rs.getString("Bairro"));
                        endereco.setCidade(rs.getString("Cidade"));
                        endereco.setCep(rs.getString("CEP"));

                        Pessoa denunciante = new Pessoa();
                        denunciante.setNome(rs.getString("NomeDenunciante"));
                        denunciante.setEmail(rs.getString("EmailDenunciante"));
                        denunciante.setTelefone(rs.getString("TelefoneDenunciante"));

                        Corretor corretor = new Corretor();
                        corretor.setNome(rs.getString("NomeDenunciado"));
                        corretor.setCreci(rs.getString("CreciDenunciado"));

                        Denuncia denuncia = new Denuncia();

                        denuncia.setId_denuncia(rs.getInt("Id"));
                        denuncia.setDenunciante(denunciante);
                        denuncia.setCorretorDenunciado(corretor);
                        denuncia.setRelatoOcorrido(rs.getString("DenunciaRelato"));
                        denuncia.setRespostaAoDenunciante(rs.getString("Resposta"));
                        denuncia.setDataDenuncia(LocalDate.parse(rs.getString("DataDenuncia")));
                        denuncia.setEnderecoDenuncia(endereco);

                        int idFiscal = rs.getInt("IdFiscalResponsavel");
                        denuncia.setFiscalResponsavel(rs.wasNull() ? null : idFiscal);

                        denuncia.setStatusDenuncia(StatusDenuncia.valueOf(rs.getString("StatusDenuncia")));

                        res.add(denuncia);
                    }
                }
            }

            return res;

        } catch (CampoVazioExcecao e) {
            System.err.println("Campo Vazio: " + e.getMessage());
            return res;

        } catch (Exception e) {
            System.err.println("Erro na pesquisa de denúncia por nome: " + e.getMessage());
            return res;
        }
    }
    
    public List<Denuncia> pesquisarPeloStatus(StatusDenuncia s) {

        List<Denuncia> res = new ArrayList<>();

        try {
            if (s == null) {
                throw new IllegalArgumentException("Status para pesquisa não pode ser nulo.");
            }

            String sql = "SELECT d.Id, d.NomeDenunciante, d.EmailDenunciante, "
                    + "d.TelefoneDenunciante, d.NomeDenunciado, d.CreciDenunciado, "
                    + "d.DenunciaRelato, d.StatusDenuncia, d.Resposta, "
                    + "d.DataDenuncia, d.IdFiscalResponsavel, "
                    + "e.Logradouro, e.Bairro, e.Cidade, e.CEP "
                    + "FROM Denuncia d "
                    + "INNER JOIN Endereco e ON d.IdEnderecoImovel = e.Id "
                    + "WHERE d.StatusDenuncia = ?";

            try ( Connection conexao = ConexaoBD.conectar();  PreparedStatement stmt = conexao.prepareStatement(sql)) {

                stmt.setString(1, s.toString());

                try ( ResultSet rs = stmt.executeQuery()) {

                    while (rs.next()) {

                        Endereco endereco = new Endereco();
                        endereco.setLogradouro(rs.getString("Logradouro"));
                        endereco.setBairro(rs.getString("Bairro"));
                        endereco.setCidade(rs.getString("Cidade"));
                        endereco.setCep(rs.getString("CEP"));

                        Pessoa denunciante = new Pessoa();
                        denunciante.setNome(rs.getString("NomeDenunciante"));
                        denunciante.setEmail(rs.getString("EmailDenunciante"));
                        denunciante.setTelefone(rs.getString("TelefoneDenunciante"));

                        Corretor corretor = new Corretor();
                        corretor.setNome(rs.getString("NomeDenunciado"));
                        corretor.setCreci(rs.getString("CreciDenunciado"));

                        Denuncia denuncia = new Denuncia();

                        denuncia.setId_denuncia(rs.getInt("Id"));
                        denuncia.setDenunciante(denunciante);
                        denuncia.setCorretorDenunciado(corretor);
                        denuncia.setRelatoOcorrido(rs.getString("DenunciaRelato"));
                        denuncia.setRespostaAoDenunciante(rs.getString("Resposta"));
                        denuncia.setDataDenuncia(LocalDate.parse(rs.getString("DataDenuncia")));
                        denuncia.setEnderecoDenuncia(endereco);

                        int idFiscal = rs.getInt("IdFiscalResponsavel");
                        denuncia.setFiscalResponsavel(
                                rs.wasNull() ? null : idFiscal);

                        denuncia.setStatusDenuncia(StatusDenuncia.valueOf(rs.getString("StatusDenuncia")));

                        res.add(denuncia);
                    }
                }
            }

            return res;

        } catch (Exception e) {
            System.err.println("Erro na pesquisa de denúncia por status: " + e.getMessage());
            return res;
        }
    }
    

    public List<Denuncia> listar() {

        List<Denuncia> res = new ArrayList<>();

        String sql = "SELECT d.Id, d.NomeDenunciante, d.EmailDenunciante, "
                + "d.TelefoneDenunciante, d.NomeDenunciado, d.CreciDenunciado, "
                + "d.DenunciaRelato, d.StatusDenuncia, d.Resposta, "
                + "d.DataDenuncia, d.IdFiscalResponsavel, "
                + "e.Logradouro, e.Bairro, e.Cidade, e.CEP "
                + "FROM Denuncia d "
                + "INNER JOIN Endereco e ON d.IdEnderecoImovel = e.Id";

        try ( Connection conexao = ConexaoBD.conectar();  PreparedStatement stmt = conexao.prepareStatement(sql);  ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                Endereco endereco = new Endereco();
                endereco.setLogradouro(rs.getString("Logradouro"));
                endereco.setBairro(rs.getString("Bairro"));
                endereco.setCidade(rs.getString("Cidade"));
                endereco.setCep(rs.getString("CEP"));

                Pessoa denunciante = new Pessoa();
                denunciante.setNome(rs.getString("NomeDenunciante"));
                denunciante.setEmail(rs.getString("EmailDenunciante"));
                denunciante.setTelefone(rs.getString("TelefoneDenunciante"));

                Corretor corretor = new Corretor();
                corretor.setNome(rs.getString("NomeDenunciado"));
                corretor.setCreci(rs.getString("CreciDenunciado"));

                Denuncia denuncia = new Denuncia();

                denuncia.setId_denuncia(rs.getInt("Id"));
                denuncia.setDenunciante(denunciante);
                denuncia.setCorretorDenunciado(corretor);
                denuncia.setRelatoOcorrido(rs.getString("DenunciaRelato"));
                denuncia.setRespostaAoDenunciante(rs.getString("Resposta"));
                denuncia.setDataDenuncia(LocalDate.parse(rs.getString("DataDenuncia")));
                denuncia.setEnderecoDenuncia(endereco);

                int idFiscal = rs.getInt("IdFiscalResponsavel");
                denuncia.setFiscalResponsavel(
                        rs.wasNull() ? null : idFiscal);

                denuncia.setStatusDenuncia(StatusDenuncia.valueOf(rs.getString("StatusDenuncia")));

                res.add(denuncia);
            }

            return res;

        } catch (Exception e) {
            System.err.println("Erro ao listar as denúncias: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    public boolean atribuirFiscal(int id_fiscal, int id_denuncia) {

        try {
            if (id_fiscal <= 0 || id_denuncia <= 0) {
                return false;
            }

            String sql = "UPDATE Denuncia "
                    + "SET IdFiscalResponsavel = ?, StatusDenuncia = ? "
                    + "WHERE Id = ?";

            try ( Connection conexao = ConexaoBD.conectar();  PreparedStatement stmt = conexao.prepareStatement(sql)) {

                stmt.setInt(1, id_fiscal);
                stmt.setString(2, StatusDenuncia.DILIGENCIA.name());
                stmt.setInt(3, id_denuncia);

                return stmt.executeUpdate() == 1;
            }

        } catch (Exception e) {
            System.err.println("Erro ao atribuir fiscal: " + e.getMessage());
            return false;
        }
    }
    
    public boolean responderDenuncia(String resposta, int id_denuncia, LocalDate data_res) {

        try {
            if (id_denuncia <= 0) {
                throw new CampoVazioExcecao("Identificador da denúncia inválido.");
            }

            if (resposta == null || resposta.trim().isEmpty()) {
                throw new CampoVazioExcecao("Resposta");
            }

            if (data_res == null) {
                throw new CampoVazioExcecao("Data da Resposta");
            }

            String sql = "UPDATE Denuncia SET Resposta = ?, "
                    + "StatusDenuncia = ?, DataResposta = ? "
                    + "WHERE Id = ?";

            try ( Connection conexao = ConexaoBD.conectar();  PreparedStatement stmt = conexao.prepareStatement(sql)) {

                stmt.setString(1, resposta);
                stmt.setString(2, StatusDenuncia.RESPONDIDA.name());
                stmt.setString(3, data_res.toString());
                stmt.setInt(4, id_denuncia);

                if (stmt.executeUpdate() != 1) {
                    throw new SQLException("Denúncia não encontrada.");
                }

                return true;
            }

        } catch (CampoVazioExcecao e) {
            System.err.println("Campo Vazio: " + e.getMessage());
            return false;

        } catch (Exception e) {
            System.err.println("Erro ao responder denúncia: " + e.getMessage());
            return false;
        }
    }
}
