/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.util.Objects;

/**
 *
 * @author vitor
 */
public class CorretoraJuridica {
    
    //atributos
    private String razaoSocial;
    private String cnpj;
    private String creci;
    private String telefone;
    private String email;
    private Endereco enderecoSede;
    private Corretor socioResponsavel;
    
    //Construtores
    public CorretoraJuridica(String razaoSocial, String cnpj, String creci, String telefone, String email, Endereco enderecoSede, Corretor socioResponsavel) {
        this.razaoSocial = razaoSocial;
        this.cnpj = cnpj;
        this.creci = creci;
        this.telefone = telefone;
        this.email = email;
        this.enderecoSede = enderecoSede;
        this.socioResponsavel = socioResponsavel;
    }

    public CorretoraJuridica(String razaoSocial, Endereco enderecoSede) {
        this.razaoSocial = razaoSocial;
        this.enderecoSede = enderecoSede;
    }

    public CorretoraJuridica() {
    }
    
    //Getters
    public String getRazaoSocial() {
        return razaoSocial;
    }

    public String getCnpj() {
        return cnpj;
    }

    public String getCreci() {
        return creci;
    }

    public String getTelefone() {
        return telefone;
    }

    public String getEmail() {
        return email;
    }

    public Endereco getEnderecoSede() {
        return enderecoSede;
    }

    public Corretor getSocioResponsavel() {
        return socioResponsavel;
    }
    
    //Setters
    public void setRazaoSocial(String razaoSocial) {
        this.razaoSocial = razaoSocial;
    }

    public void setCnpj(String cnpj) {
        this.cnpj = cnpj;
    }

    public void setCreci(String creci) {
        this.creci = creci;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setEnderecoSede(Endereco enderecoSede) {
        this.enderecoSede = enderecoSede;
    }

    public void setSocioResponsavel(Corretor socioResponsavel) {
        this.socioResponsavel = socioResponsavel;
    }

    //hashcode
    @Override
    public int hashCode() {
        int hash = 5;
        hash = 97 * hash + Objects.hashCode(this.razaoSocial);
        hash = 97 * hash + Objects.hashCode(this.cnpj);
        hash = 97 * hash + Objects.hashCode(this.creci);
        hash = 97 * hash + Objects.hashCode(this.telefone);
        hash = 97 * hash + Objects.hashCode(this.email);
        hash = 97 * hash + Objects.hashCode(this.enderecoSede);
        hash = 97 * hash + Objects.hashCode(this.socioResponsavel);
        return hash;
    }
    
    //equals
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        final CorretoraJuridica other = (CorretoraJuridica) obj;
        if (!Objects.equals(this.razaoSocial, other.razaoSocial)) {
            return false;
        }
        if (!Objects.equals(this.cnpj, other.cnpj)) {
            return false;
        }
        if (!Objects.equals(this.creci, other.creci)) {
            return false;
        }
        if (!Objects.equals(this.telefone, other.telefone)) {
            return false;
        }
        if (!Objects.equals(this.email, other.email)) {
            return false;
        }
        if (!Objects.equals(this.enderecoSede, other.enderecoSede)) {
            return false;
        }
        return Objects.equals(this.socioResponsavel, other.socioResponsavel);
    }
    
    //toString

    @Override
    public String toString() {
        return "CorretoraJuridica{" + "razaoSocial=" + razaoSocial + ", cnpj=" + cnpj + ", creci=" + creci + ", telefone=" + telefone + ", email=" + email + ", enderecoSede=" + enderecoSede + ", socioResponsavel=" + socioResponsavel + '}';
    }
    
}
