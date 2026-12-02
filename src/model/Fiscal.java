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
public class Fiscal extends Pessoa{
    
    //private static int contadorMatricula = 0;
    
    private LocalDate contratacao;
    private String areaDeAtuacao;
    private Integer matricula_id;
    //private imagem?
    
    
    
    //Construtores
    
    //construtor de cadastro
    public Fiscal (String areaDeAtuacao, LocalDate contratacao, String cpf, String nome, LocalDate dataNascimento, String telefone, String email, Endereco endereco) {
        super(cpf, nome, dataNascimento, telefone, email, endereco);
        this.contratacao = contratacao;
        this.areaDeAtuacao = areaDeAtuacao;
         
        //this.matricula_id = contadorMatricula;
        //contadorMatricula++;
    }
    
    //objeto temporario para edicao
    public Fiscal(String areaDeAtuacao, String cpf, String nome, LocalDate dataNascimento, String telefone, String email, Endereco endereco) {
        super(cpf, nome, dataNascimento, telefone, email, endereco);
        this.areaDeAtuacao = areaDeAtuacao;
    }
    
    //objeto temporario para busca com equals
    public Fiscal(Integer matricula_id) {
        this.matricula_id = matricula_id;
    }
    
    //vazio
    public Fiscal() {
        
    }
    
    //Getters

    public LocalDate getContratacao() {
        return contratacao;
    }

    public String getAreaDeAtuacao() {
        return areaDeAtuacao;
    }

    public Integer getMatricula_id() {
        return matricula_id;
    }
    
    
    //Setters

    public void setContratacao(LocalDate contratacao) {
        this.contratacao = contratacao;
    }

    public void setAreaDeAtuacao(String areaDeAtuacao) {
        this.areaDeAtuacao = areaDeAtuacao;
    }

    public void setMatricula_id(int matricula_id) {
        this.matricula_id = matricula_id;
    }
    
    @Override
    public int hashCode() {
        int hash = super.hashCode();
        hash = 31 * hash + Objects.hashCode(this.contratacao);
        hash = 31 * hash + Objects.hashCode(this.areaDeAtuacao);
        hash = 31 * hash + Objects.hashCode(this.matricula_id);
        return hash;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Fiscal) {
            Fiscal other = (Fiscal) obj;
                return this.matricula_id == other.matricula_id;      
        }
        return false;  
    }

    @Override
    public String toString() {
        return super.toString() + " Fiscal{" + "contratacao=" + contratacao + ", areaDeAtuacao=" + areaDeAtuacao + '}';
    }
    
    
}
