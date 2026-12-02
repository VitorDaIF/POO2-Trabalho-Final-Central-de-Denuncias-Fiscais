
import database.InicializadorBD;
import java.sql.SQLException;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */

/**
 *
 * @author vitor
 */
public class Main {

    public static void main(String[] args) {
        
        try {
            InicializadorBD.inicializar();
        } catch (SQLException e){
            e.printStackTrace();
            return;
        }

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                view.Principal tela = new view.Principal();
                tela.setLocationRelativeTo(null); 
                tela.setVisible(true); 
            }
        });
    }
    
}
