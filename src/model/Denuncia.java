/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Objects;
import model.enums.StatusDenuncia;

/**
 *
 * @author vitor
 */
public class Denuncia {
    
    private Pessoa denunciante;
    private Corretor corretorDenunciado;
    private CorretoraJuridica corretoraDenunciada;
    private String relatoOcorrido;
    private String[] caminhoProvas = new String[3];
    private Integer fiscalResponsavel;
    private StatusDenuncia statusDenuncia;
    private LocalDate dataDenuncia;
    private String respostaAoDenunciante;
    private LocalDate dataResposta;
    private Endereco enderecoDenuncia;
    private Integer id_denuncia;
    
    //Construtores
    public Denuncia(Pessoa denunciante, Corretor corretorDenunciado, String relatoOcorrido, LocalDate dataDenuncia, String caminhoProvas1, String caminhoProvas2, String caminhoProvas3, Endereco enderecoDenuncia) {
        this.denunciante = denunciante;
        this.corretorDenunciado = corretorDenunciado;
        this.relatoOcorrido = relatoOcorrido;
        this.dataDenuncia = dataDenuncia;
        this.caminhoProvas[0] = caminhoProvas1;
        this.caminhoProvas[1] = caminhoProvas2;
        this.caminhoProvas[2] = caminhoProvas3;
        this.statusDenuncia = StatusDenuncia.AGUARDANDO;
        this.enderecoDenuncia = enderecoDenuncia;
    }
    
    //Denuncia temporaria para busca
    public Denuncia(int id_denuncia) {
        this.id_denuncia = id_denuncia;
    }
    
    //Construtor Vazio
    public Denuncia() {
        
    }
    
    //Getters
    public Pessoa getDenunciante() {
        return denunciante;
    }

    public Corretor getCorretorDenunciado() {
        return corretorDenunciado;
    }

    public CorretoraJuridica getCorretoraDenunciada() {
        return corretoraDenunciada;
    }

    public String getRelatoOcorrido() {
        return relatoOcorrido;
    }

    public String[] getCaminhoProvas() {
        return caminhoProvas;
    }

    public Integer getFiscalResponsavel() {
        return fiscalResponsavel;
    }

    public StatusDenuncia getStatusDenuncia() {
        return statusDenuncia;
    }

    public LocalDate getDataDenuncia() {
        return dataDenuncia;
    }

    public String getRespostaAoDenunciante() {
        return respostaAoDenunciante;
    }

    public LocalDate getDataResposta() {
        return dataResposta;
    }

    public int getIdDenuncia() {
        return id_denuncia;
    }

    public Endereco getEndereco() {
        return enderecoDenuncia;
    }

    
    //Setters
    public void setDenunciante(Pessoa denunciante) {
        this.denunciante = denunciante;
    }

    public void setCorretorDenunciado(Corretor corretorDenunciado) {
        this.corretorDenunciado = corretorDenunciado;
    }

    public void setCorretoraDenunciada(CorretoraJuridica corretoraDenunciada) {
        this.corretoraDenunciada = corretoraDenunciada;
    }


    public void setCaminhoProvas(String[] caminhoProvas) {
        this.caminhoProvas = caminhoProvas;
    }

    public void setFiscalResponsavel(Integer fiscalResponsavel) {
        this.fiscalResponsavel = fiscalResponsavel;
    }

    public void setStatusDenuncia(StatusDenuncia statusDenuncia) {
        this.statusDenuncia = statusDenuncia;
    }

    public void setRespostaAoDenunciante(String respostaAoDenunciante) {
        this.respostaAoDenunciante = respostaAoDenunciante;
    }

    public void setDataResposta(LocalDate dataResposta) {
        this.dataResposta = dataResposta;
    }

    public void setId_denuncia(Integer id_denuncia) {
        this.id_denuncia = id_denuncia;
    }

    public void setRelatoOcorrido(String relatoOcorrido) {
        this.relatoOcorrido = relatoOcorrido;
    }

    public void setDataDenuncia(LocalDate dataDenuncia) {
        this.dataDenuncia = dataDenuncia;
    }

    public void setEnderecoDenuncia(Endereco enderecoDenuncia) {
        this.enderecoDenuncia = enderecoDenuncia;
    }
    
    

    @Override
    public int hashCode() {
        int hash = 7;
        hash = 29 * hash + Objects.hashCode(this.denunciante);
        hash = 29 * hash + Objects.hashCode(this.corretorDenunciado);
        hash = 29 * hash + Objects.hashCode(this.corretoraDenunciada);
        hash = 29 * hash + Objects.hashCode(this.relatoOcorrido);
        hash = 29 * hash + Arrays.deepHashCode(this.caminhoProvas);
        hash = 29 * hash + Objects.hashCode(this.fiscalResponsavel);
        hash = 29 * hash + Objects.hashCode(this.statusDenuncia);
        hash = 29 * hash + Objects.hashCode(this.dataDenuncia);
        hash = 29 * hash + Objects.hashCode(this.respostaAoDenunciante);
        hash = 29 * hash + Objects.hashCode(this.dataResposta);
        return hash;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Denuncia) {
            Denuncia other = (Denuncia) obj;
                return this.id_denuncia ==other.id_denuncia;      
        }
        return false; 
    }
 
}
