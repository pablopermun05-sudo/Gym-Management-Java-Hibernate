package Vista;

import java.awt.Component;
import javax.swing.JOptionPane;

public class VistaMensajes {
    public void mensajeConsola(String texto) {
        System.out.println(texto);
    }
    
    public void mensajeError(String texto) {
        System.out.println("\n*************************************");
        System.out.println(texto);
        System.out.println("*************************************");
    }
    
    public void Mensaje(Component C, String tipoMensaje, String texto) {
        switch(tipoMensaje) {
            case "info":
                JOptionPane.showMessageDialog(C, texto, "Información", JOptionPane.INFORMATION_MESSAGE);
            break;
            
            case "error":
                JOptionPane.showMessageDialog(C, texto, "Error", JOptionPane.ERROR_MESSAGE);
            break;
            
            case "atencion":
                JOptionPane.showMessageDialog(C, texto, "Atención", JOptionPane.WARNING_MESSAGE);
            break;
        }
    }
}
