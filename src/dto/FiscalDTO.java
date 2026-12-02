
package dto;

/**
 *
 * @author vitor
 */
public class FiscalDTO {
    
    private final Integer matricula;
    private final String nome;

    public FiscalDTO(Integer matricula, String nome) {
        this.matricula = matricula;
        this.nome = nome;
    }

    public Integer getMatricula() {
        return matricula;
    }

    public String getNome() {
        return nome;
    }
    
    
}
