/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dto;

import model.enums.StatusDenuncia;

/**
 *
 * @author vitor
 */
public class DenunciaDTO {
    
    private final Integer idDenuncia;
    private final StatusDenuncia status;
    private final String nomeDenunciante;
    private final String nomeDenunciado;

    public DenunciaDTO(int idDenuncia, StatusDenuncia status,
            String nomeDenunciante, String nomeDenunciado) {

        this.idDenuncia = idDenuncia;
        this.status = status;
        this.nomeDenunciante = nomeDenunciante;
        this.nomeDenunciado = nomeDenunciado;
    }

    public Integer getIdDenuncia() {
        return idDenuncia;
    }

    public StatusDenuncia getStatusDenuncia() {
        return status;
    }

    public String getNomeDenunciante() {
        return nomeDenunciante;
    }

    public String getNomeDenunciado() {
        return nomeDenunciado;
    }
}
