/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package control;

import dao.DenunciaDAO;
import dao.FiscalDAO;
import java.time.LocalDate;
import model.Denuncia;
import model.Fiscal;
import java.util.List;
import model.Corretor;
import model.Endereco;
import model.Pessoa;
import model.enums.StatusDenuncia;
import dto.DenunciaDTO;
import dto.FiscalDTO;
import java.util.ArrayList;

/**
 *
 * @author vitor
 */
public class Processador {
    private DenunciaDAO denunciaDao;
    private FiscalDAO fiscalDao;

    public Processador() {
        this.denunciaDao = new DenunciaDAO();
        this.fiscalDao = new FiscalDAO();
    }

    public boolean realizarLogin(String usuario, String senha) {
        return "admin".equals(usuario) && "admin123".equals(senha);
    }

    public boolean cadastrarDenuncia(String nomeDenunciante, String telefoneDenunciante, 
            String emailDenunciante, String nomeDenunciado, String cidadeD, String bairroD,
            String logradouroD, String cep, String relatoOcorrido, 
            String caminhoProvas1, String caminhoProvas2, String caminhoProvas3) {
        
        Pessoa p = new Pessoa(nomeDenunciante, telefoneDenunciante, emailDenunciante);
        Endereco e = new Endereco(logradouroD, bairroD, cidadeD, cep);
        Corretor c = new Corretor(nomeDenunciado);
        Denuncia d = new Denuncia(p, c,relatoOcorrido, LocalDate.now(), caminhoProvas1, caminhoProvas2, caminhoProvas3, e);
        
        return denunciaDao.inserir(d);
    }
    
    public boolean cadastrarFiscal(String nome, String cpf, LocalDate nascimento, 
            String telefone, String email, String cidade, String bairro, String logradouro,
            String cep, String areaAtuacao) {
            
        Endereco endereco = new Endereco(logradouro, bairro, cidade, cep);
        Fiscal f = new Fiscal (areaAtuacao, LocalDate.now(), cpf, nome, nascimento, telefone, email, endereco);
            
        return fiscalDao.inserir(f);
    }
    
    public Fiscal buscarFiscalId(int id) {
        Fiscal f = new Fiscal (id);
        return (Fiscal) fiscalDao.pesquisar(f);
    }
    
    
    public boolean vincularFiscalADenuncia(int idFiscal, int idDenuncia) {
        return denunciaDao.atribuirFiscal(idFiscal, idDenuncia);
    }

    public List<Denuncia> listarTodasDenuncias() {
        return denunciaDao.listar();
    }
    
    public Denuncia busarDenunciaId(int id) {
        Denuncia d = new Denuncia(id);
        return (Denuncia) denunciaDao.pesquisar(d);
    }
    
    public List<Denuncia>buscarDenunciasPorStatus(StatusDenuncia s) {
        return denunciaDao.pesquisarPeloStatus(s);
    }
    
    public List<Fiscal> listarTodosFiscais() {
        return fiscalDao.listar();
    }
    
    public List<Fiscal> buscarFiscaisPorNome(String Filtro) {
        return fiscalDao.pesquisarNome(Filtro);
    }
    
    //DTOs
    private List<DenunciaDTO> converterDenuncias(List<Denuncia> denuncias) {

        List<DenunciaDTO> resultado = new ArrayList<>();

        for (Denuncia d : denuncias) {

            String nomeDenunciante = d.getDenunciante() != null
                    ? d.getDenunciante().getNome() : "";

            String nomeDenunciado = d.getCorretorDenunciado() != null
                    ? d.getCorretorDenunciado().getNome() : "";

            DenunciaDTO dto = new DenunciaDTO(
                    d.getIdDenuncia(),
                    d.getStatusDenuncia(),
                    nomeDenunciante,
                    nomeDenunciado
            );

            resultado.add(dto);
        }

        return resultado;
    }
    
    public List<DenunciaDTO> listarTodasDenunciasDTO() {
        return converterDenuncias(denunciaDao.listar());
    }

    public List<DenunciaDTO> buscarDenunciasPorStatusDTO(StatusDenuncia s) {
        return converterDenuncias(denunciaDao.pesquisarPeloStatus(s));
    }
    
    private List<FiscalDTO> converterFiscais(List<Fiscal> fiscais) {

        List<FiscalDTO> resultado = new ArrayList<>();

        for (Fiscal f : fiscais) {

            FiscalDTO dto = new FiscalDTO(
                    f.getMatricula_id(),
                    f.getNome()
            );

            resultado.add(dto);
        }

        return resultado;
    }
    
    public List<FiscalDTO> listarTodosFiscaisDTO() {
        return converterFiscais(fiscalDao.listar());
    }

    public List<FiscalDTO> buscarFiscaisPorNomeDTO(String filtro) {
        return converterFiscais(fiscalDao.pesquisarNome(filtro));
    }
    
}
