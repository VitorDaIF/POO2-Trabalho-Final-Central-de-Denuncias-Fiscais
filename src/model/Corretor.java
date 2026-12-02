/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import java.time.LocalDate;
import java.util.Objects;

/**
 *
 * @author vitor
 */
public class Corretor extends Pessoa {
    
    private String creci;

    public Corretor(String creci, String cpf, String nome, LocalDate dataNascimento, String telefone, String email, Endereco endereco) {
        super(cpf, nome, dataNascimento, telefone, email, endereco);
        this.creci = creci;
    }

    public Corretor(String nome, Endereco endereco) {
        super(nome, endereco);
    }
    
    public Corretor (String creci, String cpf) {
        super(cpf);
        this.creci = creci;
    }
    
    public Corretor(String nome){
        
    }
    
    public Corretor () {
    }

    public String getCreci() {
        return creci;
    }

    public void setCreci(String creci) {
        this.creci = creci;
    }

    @Override
    public int hashCode() {
        int hash = super.hashCode();
        hash = 47 * hash + Objects.hashCode(this.creci);
        return hash;
    }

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
        final Corretor other = (Corretor) obj;
        return Objects.equals(this.creci, other.creci);
    }

    
}
